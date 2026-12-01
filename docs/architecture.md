# 架构与设计说明

本文只讲三件事：**数据长什么样、业务链在哪个环节被服务端拦住、系统怎么自证没坏**。所有结论都能在同版本的代码与 SQL 里指认到位置。

---

## 1. 分层

```
frontend/  Vue3 + TS（plus-ui 骨架）
   src/views/business/**      60 个业务页（六域 + 四角色工作台 + 分析页）
   src/api/business/**        20 个接口模块
   src/utils/presenterTour    任务动线（界面内导览，非强制流程）
        │ /dev-api 代理（同源，避开跨域与接口加密开关的双侧配置）
        ▼
backend/   Spring Boot 3.5.16（RuoYi-Vue-Plus 骨架）
   ruoyi-modules/ruoyi-business/…/business/
     controller/  26 个领域 Controller（主播/合同/商单/素材/排期/违规/整改…）
     review/      core 五算法 + engine 编排 + controller 引擎开关
     diagnostics/ 体检 / 一致性 / 流程合规不变量（只读）
     stats/       驾驶舱聚合
     ai/          DeepSeek 辅助（可开关，不参与判定）
     service/ mapper/ domain/
   其余 ruoyi-* 模块 = 脚手架（认证、多租户、字典、日志、代码生成器、工作流、任务调度）
        ▼
   MySQL 8（live_agency，38 张业务表）+ Redis
```

多租户、Sa-Token 鉴权、数据字典、操作日志由脚手架提供；业务域的一切判定逻辑都在 `ruoyi-business`。

---

## 2. 数据模型（38 张业务表，按域分组）

| 域 | 表 | 关键点 |
| --- | --- | --- |
| 主播 | `t_anchor` `t_anchor_cert` `t_anchor_training` `t_course` | 证照带到期日，是"到期预警"的唯一来源；培训挂课程目录 |
| 合同与商单 | `t_contract` `t_contract_renewal` `t_client` `t_order` `t_order_goods` `t_product` `t_goods_precheck` `t_settlement` | 续约记录**登记即回写**合同到期日与佣金率；商品有独立合规预检，不通过则不能进排期 |
| 内容与排期 | `t_material` `t_schedule` `t_schedule_material` `t_studio` `t_session` `t_selection_plan` `t_live_metric` | `t_schedule_material` 是上播链的落点，写入时强制素材已归档；`t_live_metric` 存分钟级指标与事件 |
| 审查与整改 | `t_review_task` `t_review_round` `t_review_action` `t_review_trace` `t_violation` `t_rectify` `t_recheck_mark` | 任务带轮次快照与动作流水；`t_review_trace` 是追加型留痕，一步算法一行 |
| 规则与依据 | `t_rule` `t_rule_pack` `t_law_clause` `t_law_case` `t_variant_map` | 规则版本化；变体映射记录谐音/拼音/拆字/emoji 四类还原关系 |
| 画像（派生） | `t_profile` `t_score_detail` | `t_profile` 是 `t_score_detail` 的汇总派生表，1:1 挂主播，**禁止人工写分** |
| 治理与协作 | `t_workflow_request` `t_workflow_action` `t_alert_triage` `t_notice` `t_notice_read` | 流程单三类（PUBLISH / RULE_CHANGE / EXCEPTION）× 六种状态；预警是分派生 + 处置覆盖 |

**派生值口径**（这是最容易失真的一类数据，所以单独列）：

- 预警不是表里的静态行，而是由「证照 60 天内到期 / 合同 60 天内到期 / 整改逾期」实时算出，再被 `t_alert_triage.status`（new/triaged/assigned/closed）覆盖处置状态；
- 合规画像两个维度只由视图 `v_profile_dims` 定义：整改时效 = 100·按时闭环数 / 闭环数 − 10·逾期数；复核推翻 = 100 − 10·被推翻次数。任何写完整改/判定的动作都必须刷新它，否则体检第 7 条不变量报红。

---

## 3. 四条任务链：状态机 + 服务端守卫

链不是画在文档里的流程图，而是"哪个动作必须写哪张表、不写就报错"。

**上播链** 商单 → 商品预检 → 排期 → 冲突裁决 → 批准 → 绑定已归档素材 → 场次 → 分钟级指标 → 复盘
- 预检不通过的商品所在商单不得进排期（`t_goods_precheck.result`）；
- 同主播档期重叠必须被裁决（`t_schedule.conflict_flag`），未裁决不能开播；
- 经理批准动作里当场可定档期，批准成功必须落 `t_schedule_material`，只推进流程单状态视为未完成。

**审查链** 素材 → 引擎审查 → 人工复核 → 驳回 → 整改 → 复审 → 归档
- 驳回必须生成整改任务（`t_rectify`，带期限与责任人）；
- 归档的来源必须是复核结论，不允许绕过审查直接改状态；
- 只有已归档素材能被排期绑定。

**规则链** 规则/规则包变更 → 管理员审批 → 版本生效 → 后续审查使用新版本
- 规则库为空时引擎拒绝审查（体检第 8 条），避免"空词库永远通过"的假成功。

**异常链** 预警 → 分诊 → 处置单 → 确认闭环 → 回写预警 closed
- 闭环的处置单若对应预警仍未闭环，体检第 9 条报红（两边各说各话是最常见的假闭环）。

**权限侧的硬拒绝**：合规画像、整改、违规等表的关键写入口在 Controller 层直接拒绝裸 CRUD（只能由业务动作生成），前端按钮隐藏不算防护。

---

## 4. 审查引擎：五步链路与留痕

`ReviewEngine.review()` 的编排顺序，每一步都往 `t_review_trace` 追加一行（步骤名：规则预检 / 变体还原 / 相似检测 / 依据检索 / 加权定级）：

| 步骤 | 实现 | 输入 → 输出 |
| --- | --- | --- |
| AC 自动机 | `review/core/AcAutomaton.java` | 启用规则关键词 → 命中位置与规则 ID |
| 变体还原 | `VariantNormalizer.java` + `t_variant_map` | 谐音/拼音/拆字/emoji 写法 → 标准形式后再匹配 |
| SimHash 64 | `SimHash64.java` | 素材指纹 vs 历史指纹，海明距离 ≤ 18 判近重复 |
| BM25 | `Bm25Scorer.java` | 违规片段 → 最相关的法条 / 处罚案例（判定依据） |
| 加权评分 | `RiskGrader.java` | 规则权重 × 严重度 × 命中密度 → 风险分与等级 |

产出四张表：`t_violation`（违规项）、`t_score_detail`（评分明细）、`t_review_trace`（留痕）、`t_review_task`（风险分/等级/状态）。前端「审查结果」面板读的是引擎返回的 `explain` 证据包（命中位置、定级拆解、条款依据、洗稿对照），不是二次拼的文案。

AI（DeepSeek）只做辅助：文案润色、画像摘要、整改建议措辞。合规判定不依赖它，且工作台上有开关——未配置密钥时体检项显示"未启用"，不会假装绿灯。

---

## 5. 系统自检：`GET /business/diagnostics/selfCheck`

只读，管理员工作台一键触发，三段输出：

- **健康 6 项**：数据库、审查引擎（启用规则/变体映射数）、规则依据（规则/法条数）、AI 引擎、流程中心（流程单数）、业务数据（商单/素材数）；
- **一致性 5 项**：孤儿素材、无对应素材的审查任务、无对应任务的违规项、逾期未闭环整改、无动作记录的流程单；
- **流程合规 9 条不变量**：上播链 4 条（冲突已裁决、预检均通过、批准单已绑素材、绑定素材均已归档）、审查链 3 条（归档有任务、驳回有整改、画像与实算一致）、规则链 1 条（规则库非空）、异常链 1 条（处置单闭环则预警闭环）。

每条不变量都带 `path`，前端可以直接跳到出问题的那一页——**报红的目的是让人去修，不是凑一个好看的分数**。

脚本层的配套验证（不在本仓库，属于开发过程工具）：headless Edge + CDP 逐页巡检四角色全部路由，抓控制台报错与接口非 2xx；写操作再用只读 SQL 回库对账。

---

## 6. 权限模型

四角色 × 业务域的授权由三处共同决定，任何一处不一致就会出现"菜单看得见但路由 404"或"接口能调但按钮没有"：

1. `sys_menu` / `sys_role_menu`（菜单与权限标识，随迁移脚本演进）；
2. 前端路由表（登录后由 `getRouters` 现查，不硬编码）；
3. 页面内按钮指令与 Controller 上的 `@SaCheckPermission`。

维护方式：用脚本把三处导出做全外连接比对，差异逐条判读（叶子菜单挂错父级、权限标识缺授权、按钮守卫漏写都在此列）。这也是 README「已知不足」第 5 条没做成 CI 门禁的原因——目前是人工 + 脚本，不是自动门禁。

---

## 7. 数据库演进纪律

`database/migrations/` 里是 `stageD … stageZ`、`stageAA … stageAJ` 的增量脚本，55 个文件中有 10 个 `*_rollback.sql` 与正向脚本一一对应。纪律有三条：

1. 正向脚本改动已有行时，必须同时记录这些行的原值（回滚脚本才有东西可还原）；
2. 上线前先跑「备份 → 变更 → 回滚 → 与基线逐表比对」的演练，差异为 0 才算通过；
3. 迁移脚本里不写死口令、不依赖执行顺序之外的隐式状态。

结构快照 `database/schema.sql` 只含 38 张 `t_*` 业务表：脚手架的 `sys_/flow_/sj_/gen_` 表由上游脚本负责，避免重建时把基线数据 DROP 掉。

---

## 8. 前端取向

- **反"表格翻版"**：每个角色工作台是一页一签名的主视图（经理是直播作战室 + 作业条，操作员是素材作业台边写边扫，复核员是审查工作台 + 处置台，管理员是治理中枢 + 跨角色主线），而不是把同一张列表换个标题；
- 数据可视化用 ECharts 6 真图表 + 自研轻量组件（子弹图、甘特时间线、词云、马赛克图），主题通过 CSS 变量切换，支持多套配色；
- 交互一致性优先于单页打磨：同类交互（切换器、筛选器、抽屉）抽公共方法后逐页验证。
