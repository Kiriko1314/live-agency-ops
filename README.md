# Live Agency Ops · 直播机构运营管理系统

面向 MCN / 直播机构的**运营 + 合规一体化后台**。机构里每天真实发生的是一串互相甩锅的动作：内容操作员写文案、合规复核员审文案、运营经理排主播和档期、管理员定规则——这四步在大多数机构里是靠微信群和 Excel 串起来的。本系统把它落成一条**可追责、可校验、可回滚**的数据链。

四个角色（系统管理员 / 合规复核员 / 内容操作员 / 运营经理）共用一套 RBAC 与数据域模型，各自看到的是不同的工作台，而不是同一张表格换皮。

![直播作战室](docs/screenshots/manager-liveroom.png)

---

## 一、技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | Spring Boot 3.5.16 · Java 17 · MyBatis-Plus 3.5.16 · Sa-Token · Redis(Redisson) · Hutool · MySQL 8 |
| 前端 | Vue 3.5.30 · TypeScript 5.9 · Vite 7 · Element Plus 2.13 · ECharts 6 · Pinia 3 · UnoCSS |
| 脚手架 | [RuoYi-Vue-Plus](https://gitee.com/dromara/RuoYi-Vue-Plus) 5.6.2 + [plus-ui](https://gitee.com/JavaLionLi/plus-ui)（多租户、权限、字典、日志、代码生成器由脚手架提供） |
| AI | DeepSeek（可开关的辅助能力：文案润色、画像摘要、整改建议措辞；不参与合规判定） |

**规模**（口径：只统计我自己写的部分，`find + wc` 可复算，不是整仓行数）

| 范围 | 文件 | 行数 |
| --- | --- | --- |
| `backend/ruoyi-modules/ruoyi-business` | 225 个 `.java` | 约 22,000 |
| 其中 Controller / Service / Mapper / Domain | 42 / 51 / 39 / 85 | Controller 里 26 个在领域目录，其余在 review、diagnostics、stats、ai |
| `frontend/src/views/business` | 60 个 `.vue` | 19,956 |
| `frontend/src` 全量（含系统/监控/工作流页） | 163 `.vue` + 168 `.ts` | 56,009 |
| 数据库 | 38 张业务表（另有 56 张脚手架表，合计 94） | `database/schema.sql` 只含业务表 DDL |
| 迁移脚本 | 55 个 | 含 10 个配套 `*_rollback.sql` |
| 接口 | 227 个方法 | 含代码生成器产出的标准 CRUD |
| 种子数据 | 27 主播 / 46 商单 / 159 素材 / 141 审查任务 / 249 违规项 / 1,778 条算法留痕 / 128 条启用规则 | `database/seed.sql`，导入后即可复现下面截图 |

---

## 二、三个我愿意被追问的设计

### 1. 内容合规审查引擎：五路算法 + 全程留痕

入口 `backend/.../business/review/engine/ReviewEngine.java`，五个算法各自独立、结果互相印证（`review/core/`）：

| 算法 | 作用 | 为什么需要 |
| --- | --- | --- |
| AC 自动机 | 一次扫描命中全部敏感词/极限词 | 规则上百条，逐条正则会把审查拖成 O(n·m) |
| 变体还原 | `薇信 / ⅴ ⓵ / v-x` → 归一化后再匹配 | 主播规避审查靠的就是字形与同音替换 |
| SimHash 64 | 与历史素材比近重复（海明距离 ≤ 18 判洗稿） | 换词不改结构的搬运，关键词法看不见 |
| BM25 | 召回最相关的法条 / 处罚案例作为判定依据 | 违规必须能指到条款，否则复核员无法反驳 |
| 加权评分 | 按规则权重、严重度、命中密度合成风险分与等级 | 让"该不该拦"变成一个可解释的数字 |

产出四张表：`t_violation`（违规项）、`t_score_detail`（画像评分明细）、`t_review_trace`（每一步算法留痕，追加型）、`t_review_task`（风险分与状态）。前端「审查结果」面板读的是引擎返回的 `explain` 证据包：命中位置、定级拆解、条款依据、洗稿对照。

![审查工作台：五路算法与复核任务链](docs/screenshots/review-workbench.png)

留痕不是日志文本，而是一条能按素材回放的时间轴——管理员视角下，同一条文案在操作员、复核员、经理之间走过的每一步（含五个算法步骤的指纹）都对得齐：

![跨角色主线监督：一条素材的全链路留痕](docs/screenshots/admin-mainline.png)

> 词库规模是课程数据集（百级规则、25 条变体映射），不是全网词库——这是它最真实的短板，见第五节。

### 2. 四条业务链是状态机，不是流程图画

上播链、审查链、规则链、异常链都有服务端守卫，而不是"前端按钮藏起来"：

- 素材：草稿 → 送审 → 驳回 → 整改（带截止日）→ 复审 → 归档，**只有已归档文案能被排期绑定**，服务端在批准动作里校验并写 `t_schedule_material`；
- 排期：同主播重叠档期必须被经理裁决后才能进直播，裁决动作写回排期表；预检不通过的商品所在商单进不了排期；
- 异常：处置单确认闭环时**回写来源预警**为 closed（按 `related_id` 反查），否则预警中心与处置单会各说各话；
- 续约：登记即回写合同到期日与佣金率，那条"合同即将到期"预警当场消失——不是点了个按钮弹个成功提示。

越权的裸 CRUD 由控制器直接拒绝（例如合规画像只能由 `t_score_detail` 算出，人工喂分被拒）。

![素材作业台：边写边扫 + 送审闭环](docs/screenshots/operator-material-studio.png)

### 3. 系统自检：把"我觉得没问题"变成一条 SQL

`GET /business/diagnostics/selfCheck`（只读，管理员工作台一键触发）分三段：

- **健康** 6 项：数据库、审查引擎、规则依据、AI 引擎、流程中心、业务数据；
- **一致性** 5 项：孤儿素材、无来源的审查任务、无任务的违规项、逾期未闭环整改、无动作记录的流程单；
- **流程合规** 9 条不变量，每条是一句能反驳我的话，例如：
  - 冲突未裁决不得开播
  - 预检不通过禁止进排期
  - 批准的上播单必须已绑定素材，且绑进排期的素材必须已归档
  - 驳回任务必须生成整改
  - 画像维度必须与实算口径一致（防止"改完整改但画像没刷新"这类派生值失真）
  - 闭环的处置单对应预警必须已闭环

每条不变量都带跳转路径，报红直接跳到出问题的那一页。配合脚本层：headless Edge + CDP 跑四角色全量页面巡检（当前 123 页，逐页抓控制台报错与接口非 2xx），写操作再回库对账——**按钮点了不等于数据变了**，这两步分开才算验证。

![管理员治理中枢：规则矩阵与跨角色终审收件箱](docs/screenshots/admin-governance.png)

---

## 三、目录结构

```
live-agency-ops/
├── backend/                  Spring Boot 后端（RuoYi-Vue-Plus 骨架 + ruoyi-business 业务模块）
│   └── ruoyi-modules/ruoyi-business/src/main/java/org/dromara/business/
│       ├── review/           审查引擎（core 五算法 + engine 编排）
│       ├── diagnostics/      系统体检与流程合规不变量
│       ├── stats/            驾驶舱聚合接口
│       ├── ai/               AI 辅助（可开关）
│       └── controller/service/mapper/domain
├── frontend/                 Vue3 + TS 前端（plus-ui 骨架 + src/views/business 业务域）
├── database/
│   ├── schema.sql            38 张业务表 DDL（不含脚手架表，避免重建时覆盖基线）
│   ├── seed.sql              合成种子数据 + 菜单/角色/字典配置（0.9 MB）
│   └── migrations/           stageD → stageAJ 增量演进脚本，含 10 个回滚
└── docs/architecture.md      模块划分、数据模型分组、四条链守卫、体检口径
```

---

## 四、跑起来

前置：JDK 17、Maven 3.8+、Node ≥ 20.19、MySQL 8、Redis。

```bash
# 1. 建库并导入（口令自己定，仓库里不留明文）
mysql -uroot -p -e "CREATE DATABASE live_agency DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p live_agency < backend/script/sql/ry_vue_5.X.sql   # 脚手架基线：sys_* 表 + 初始账号
mysql -uroot -p live_agency < database/schema.sql                 # 38 张业务表
mysql -uroot -p live_agency < database/seed.sql                   # 业务数据 + 菜单/角色/字典

# 2. 后端：口令走环境变量（application-dev.yml 里读 ${MYSQL_PASSWORD}）
cd backend && mvn -pl ruoyi-admin -am package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar                      # 8080

# 3. 前端
cd frontend && npm install && npm run dev                         # 8081，接口经 /dev-api 代理到 8080
```

`database/migrations/` 是**演进记录**（含回滚脚本，有审计价值），不是重放清单：早期建表脚本已被后续整合，从零重建请直接用上面的 `schema.sql + seed.sql`。

登录：`admin` / `operator` / `manager` / `rechecker` 四个账号，口令沿用脚手架默认（登录页有角色快切）。**任何公网部署前第一件事就是改掉这四个账号的口令。** AI 辅助不配密钥也能跑：管理员工作台里有开关，未启用时体检该项显示"未启用"而不是假绿。

---

## 五、已知不足（这些是我还没解决的）

1. 单库单实例，没有分库分表与读写分离，压测数据缺失——并发上限我没有实测依据；
2. 审查词库与法条是课程规模（128 条启用规则、24 条法条、10 个案例），真上线需要接外部法规数据源与规则运营流程；
3. SimHash 阈值 18 是经验值，没有标注集；复核标注（`t_recheck_mark`）已经落库，但还没回流成误报率统计口径；
4. 前端有若干由代码生成器产出的标准 CRUD 页，交互密度明显低于自研工作台，属于"能用但不算设计"；
5. 权限矩阵靠人工维护 + 脚本比对（菜单表 × 路由 × 按钮指令三处对账），还没有做成 CI 门禁；
6. 画像视图 `v_profile_dims` 依赖显式刷新，写动作漏刷会被体检抓住，但根治方案应该是事件驱动而不是补刷。

---

## 六、许可与致谢

基于 [RuoYi-Vue-Plus](https://gitee.com/dromara/RuoYi-Vue-Plus)（MIT）与 [plus-ui](https://gitee.com/JavaLionLi/plus-ui) 构建，脚手架部分版权归 dromara 原作者；`ruoyi-business` 模块、前端 `views/business`、`database/` 为本项目独立实现。本项目是本科毕业设计课题，但按真实机构运营流程设计，数据全部为合成种子数据，不含任何真实机构、主播或用户信息。

**关于许可**：本仓库公开托管，仅用于个人作品集展示，**未授予任何开源许可**。除 `backend/LICENSE` 与 `frontend/LICENSE` 所覆盖的上游脚手架部分（MIT）外，本项目自研代码的著作权归作者所有，未经许可不得再分发、转让或用于商业用途。This repository is public for portfolio purposes only; no open-source license is granted for the code written in this project.
## 安全与密钥说明

- `frontend/.env.*` 中的 RSA 公私钥对为 **RuoYi-Vue-Plus 脚手架自带演示值**（与上游公开仓库相同），仅用于演示接口加解密链路；生产环境应重新生成密钥对且私钥仅存服务端。
- `application.yml` 的 `sa-token jwt-secret-key` 默认兜底值仅服务本地演示零配置启动；生产必须经 `JWT_SECRET_KEY` 注入高熵密钥。
- 数据库与 SnailJob 凭据一律环境变量注入（`MYSQL_USERNAME` / `MYSQL_PASSWORD` / `SNAILJOB_TOKEN`）；第三方登录（justauth）段的 `client-secret` 为脱敏占位符，本项目未启用第三方登录。
- `backend/ruoyi-admin/src/main/resources/ip2region_v4.xdb` 为脚手架自带 IP 离线库（约 10MB），入库仅为演示开箱即用，非业务数据。
- 仓库内 `seed.sql` / 迁移脚本中的主播、客户、证照等数据均为合成演示数据，不含真实个人信息。
