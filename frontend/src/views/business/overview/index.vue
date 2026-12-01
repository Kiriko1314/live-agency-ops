<template>
  <div class="cp-page" v-loading="loading">
    <!-- 研判 Hero -->
    <section class="cp-hero">
      <span class="hero-ring"></span>
      <span class="hero-ring r2"></span>
      <div class="hero-grid">
        <div class="hero-main">
          <div class="hero-ttl">
            <span class="spark">✦</span>
            <span>{{ heroTitle }}</span>
            <span class="badge">数据实时 · {{ generatedAt }}</span>
          </div>
          <p class="hero-sum" v-html="heroSummary"></p>
          <div class="hero-foot">
            <i class="live-dot"></i>
            <span>数据已同步</span>
            <span class="sep"></span>
            <span>{{ roleLabel }}视角</span>
            <button class="hero-data" v-if="variant === 'operator'" @click="goStudio">素材作业台 →</button>
            <button class="hero-data" v-if="variant === 'manager'" @click="goMgr">经营作业台 →</button>
            <button class="hero-data" @click="goData">数据视图 →</button>
          </div>
        </div>
        <div class="hero-side">
          <div class="side-h">经营建议 <span>按优先级排序</span></div>
          <div v-for="(a, i) in advice" :key="i" class="adv-row">
            <span class="p" :class="a.level">{{ levelText[a.level] }}</span>
            <span class="tx">{{ a.text }}</span>
          </div>
          <p v-if="!advice.length" class="adv-empty">当前无待办建议，各项指标运行平稳。</p>
        </div>
      </div>
    </section>

    <!-- KPI（四张全显示） -->
    <div class="kpi-grid">
      <div v-for="k in kpis" :key="k.label" class="kpi-card" :class="k.tone" @click="openKpi(k)">
        <span class="deco"></span>
        <div class="kpi-top">
          <span class="lbl">{{ k.label }}</span>
          <span class="ic">{{ k.icon }}</span>
        </div>
        <div class="kpi-num">
          <span class="v">{{ k.value }}<small>{{ k.unit }}</small></span>
          <span class="delta">{{ k.delta }}</span>
        </div>
        <div class="kpi-foot"><i class="gdot"></i>{{ k.foot }}</div>
      </div>
    </div>

    <!-- ============ 运营经理 ============ -->
    <template v-if="variant === 'manager'">
      <div class="cp-charts mgr">
        <div class="cp-panel chart-card wide">
          <div class="ph"><div><div class="t">近 6 场战绩曲线 <span>ECharts</span></div><div class="sub">GMV 面积 × 观看人次双线，点数据点把全页切到那天口径，再点退回</div></div>
            <div v-if="dayFilter" class="f-tag" @click.stop="clearDayFilter">时间窗：{{ dayFilter }} · {{ dayAgg.count }} 场 ✕</div>
          </div>
          <div ref="mgrTrendRef" class="chart-box h240"></div>
        </div>
        <div class="cp-panel chart-card">
          <div class="ph"><div><div class="t">客户贡献玫瑰</div><div class="sub">按商单金额，点扇区看客户底细</div></div></div>
          <div ref="mgrRoseRef" class="chart-box h240"></div>
        </div>
        <div class="cp-panel chart-card full">
          <div class="ph"><div><div class="t">开播热力 · 星期 × 时段</div><div class="sub">越亮场次越密，点格子看该时段场次清单</div></div><span class="more" @click="go('/liveOps/schedule')">排期 →</span></div>
          <div ref="mgrHeatRef" class="chart-box h200"></div>
        </div>
      </div>

      <div class="cp-panel">
        <div class="ph">
          <div>
            <div class="t">今日作战时间线 <span>实时</span></div>
            <div class="sub">档期冲突优先处置，点节点看详情</div>
          </div>
          <span class="more" @click="go('/liveOps/schedule')">完整排期 →</span>
        </div>
        <div v-if="mgrSchedule.length" class="cp-timeline">
          <div v-for="s in mgrSchedule.slice(0, 6)" :key="s.scheduleId" class="tl-row">
            <div class="tl-time">{{ s.time || s.slotStart }}<small>{{ (s.date || '').slice(5) }}</small></div>
            <div class="tl-rail"><i class="tl-dot" :class="{ warn: s.conflict }"></i></div>
            <div class="tl-body">
              <div class="tl-title">
                <span>{{ s.anchorName }}</span>
                <span v-if="s.conflict" class="tg rose">档期冲突</span>
              </div>
              <div class="tl-meta">{{ s.studioName || '直播间' }} · 商单 {{ s.orderNo || '—' }}</div>
            </div>
            <div class="tl-act"><button class="cp-btn" @click="go('/liveOps/schedule')">{{ s.conflict ? '去裁决' : '看排期' }}</button></div>
          </div>
        </div>
        <p v-else class="panel-empty">暂无待开播场次。</p>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph">
            <div><div class="t">待我决策 <span>按影响排序</span></div><div class="sub">需要你今天拍板</div></div>
          </div>
          <div v-if="mgrDecisions.length" class="itm-list">
            <div v-for="d in mgrDecisions" :key="d.key" class="itm" @click="go(d.path)">
              <div class="tags"><span class="tg" :class="d.level === 'high' ? 'rose' : 'gold'">{{ d.type }}</span></div>
              <div class="itm-ttl">{{ d.title }}</div>
              <div class="itm-desc">{{ d.desc }}</div>
            </div>
          </div>
          <p v-else class="panel-empty">今天没有待决策事项。</p>
        </div>
        <div class="cp-panel">
          <div class="ph">
            <div><div class="t">经营风险 <span>需跟进</span></div><div class="sub">证照合同与预检</div></div>
            <span class="more" @click="go('/talent/anchors')">主播档案 →</span>
          </div>
          <div class="itm-list">
            <div v-for="r in mgrRisk" :key="r.key" class="itm" @click="go(r.path)">
              <div class="tags"><span class="tg" :class="r.bad ? 'rose' : 'acc'">{{ r.label }}</span></div>
              <div class="itm-ttl">{{ r.title }}</div>
              <div class="itm-desc">{{ r.desc }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="cp-cov">
        <div class="cov-l">
          <span class="cov-ic">◎</span>
          <div>
            <div class="cov-t1">合规覆盖概览</div>
            <div class="cov-t2">
              <span class="chain">
                <span v-for="(c, i) in chain" :key="c.name" class="chain-step">{{ c.name }}<b>{{ c.count }}</b><i v-if="i < chain.length - 1">→</i></span>
              </span>
            </div>
          </div>
        </div>
        <span class="live"><i class="live-dot"></i>实时同步中</span>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph"><div><div class="t">快捷入口</div></div></div>
          <div class="quick-grid">
            <button v-for="a in mgrQuick" :key="a.path" class="cp-btn ghost" @click="go(a.path)">{{ a.label }}</button>
          </div>
        </div>
        <div class="cp-panel">
          <div class="ph"><div><div class="t">最近动态 <span>操作审计</span></div></div><span class="more" @click="go('/govern/audit')">审计 →</span></div>
          <div v-if="auditItems.length" class="itm-list">
            <div v-for="a in auditItems" :key="a.operId" class="itm">
              <div class="tags"><span class="tg acc">{{ (a.operTime || '').slice(11, 16) }}</span><span class="tg">{{ a.operName || '系统' }}</span></div>
              <div class="itm-ttl">{{ a.title || '业务操作' }}</div>
              <div class="itm-desc">{{ a.status === 1 ? '执行失败' : '已完成' }} · {{ a.costTime || 0 }}ms</div>
            </div>
          </div>
          <p v-else class="panel-empty">暂无最近操作记录。</p>
        </div>
      </div>
    </template>

    <!-- ============ 系统管理员 ============ -->
    <template v-else-if="variant === 'admin'">
      <div class="cp-charts adm">
        <div class="cp-panel chart-card" @click="!selfChecking && runSelfCheck()">
          <div class="ph"><div><div class="t">平台健康仪表 <span>点击跑体检</span></div><div class="sub">六节点 ok 率综合分</div></div></div>
          <div ref="adGaugeRef" class="chart-box h250"></div>
        </div>
        <div class="cp-panel chart-card">
          <div class="ph"><div><div class="t">违规类型玫瑰</div><div class="sub">按算法来源命中量，点扇区下钻</div></div></div>
          <div ref="adRoseRef" class="chart-box h250"></div>
        </div>
        <div class="cp-panel chart-card wide2">
          <div class="ph"><div><div class="t">平台活跃热力 · 星期 × 时段</div><div class="sub">业务操作留痕密度，点格子看操作清单</div></div><span class="more" @click="go('/govern/audit')">审计 →</span></div>
          <div ref="adHeatRef" class="chart-box h250"></div>
        </div>
      </div>

      <div class="cp-panel">
        <div class="ph">
          <div><div class="t">平台健康矩阵 <span>运行状态</span></div><div class="sub">点 AI 卡启用/探测，点一键自检跑全量体检</div></div>
          <span class="more" @click="runSelfCheck">{{ selfChecking ? '自检中…' : '一键自检' }}</span>
        </div>
        <div class="hgrid">
          <div v-for="h in healthNodes" :key="h.key" class="hnode" :class="h.status" @click="h.key === 'ai' ? probeAi() : null">
            <div class="n-k"><i></i>{{ h.name }}<span v-if="h.key === 'ai'" class="n-act">{{ aiProbing ? '探测中' : '点击探测' }}</span></div>
            <div class="n-v">{{ h.value }}</div>
            <div class="n-f">{{ h.foot }}</div>
          </div>
        </div>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph"><div><div class="t">待治理任务 <span>按风险优先</span></div><div class="sub">需要平台侧介入</div></div></div>
          <div v-if="govTasks.length" class="itm-list">
            <div v-for="t in govTasks" :key="t.key" class="itm" @click="go(t.path)">
              <div class="tags"><span class="tg" :class="t.level === 'high' ? 'rose' : 'gold'">{{ t.type }}</span></div>
              <div class="itm-ttl">{{ t.title }}</div>
              <div class="itm-desc">{{ t.desc }}</div>
            </div>
          </div>
          <p v-else class="panel-empty">暂无待治理事项。</p>
        </div>
        <div class="cp-panel">
          <div class="ph"><div><div class="t">角色与权限 <span>{{ roles.length }} 个</span></div></div><span class="more" @click="go('/system/role')">角色管理 →</span></div>
          <div v-if="roles.length" class="itm-list">
            <div v-for="r in roles" :key="r.roleId" class="itm">
              <div class="tags"><span class="tg" :class="r.status === '0' ? 'green' : 'rose'">{{ r.status === '0' ? '正常' : '停用' }}</span><span class="tg acc">{{ r.roleKey }}</span></div>
              <div class="itm-ttl">{{ r.roleName }}</div>
            </div>
          </div>
          <p v-else class="panel-empty">角色数据暂不可用。</p>
        </div>
      </div>

      <div class="platform-strip">
        <span class="ps-title">平台底账</span>
        <div class="ps-item"><b>{{ stats.ruleTotal || 0 }}</b><span>审核规则</span></div>
        <div class="ps-item"><b>{{ stats.clauseTotal || 0 }}</b><span>法规条文</span></div>
        <div class="ps-item"><b>{{ stats.caseTotal || 0 }}</b><span>处罚判例</span></div>
        <div class="ps-item"><b>{{ stats.studioTotal || 0 }}</b><span>直播间</span></div>
        <div class="ps-item"><b>{{ stats.archived || 0 }}</b><span>已归档任务</span></div>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph"><div><div class="t">治理快捷入口</div></div></div>
          <div class="quick-grid">
            <button v-for="a in adminQuick" :key="a.path" class="cp-btn ghost" @click="go(a.path)">{{ a.label }}</button>
          </div>
        </div>
        <div class="cp-panel">
          <div class="ph"><div><div class="t">最近操作 <span>审计</span></div></div><span class="more" @click="go('/govern/audit')">审计 →</span></div>
          <div v-if="auditItems.length" class="itm-list">
            <div v-for="a in auditItems" :key="a.operId" class="itm">
              <div class="tags"><span class="tg acc">{{ (a.operTime || '').slice(11, 16) }}</span><span class="tg">{{ a.operName || '系统' }}</span></div>
              <div class="itm-ttl">{{ a.title || '业务操作' }}</div>
              <div class="itm-desc">{{ a.status === 1 ? '执行失败' : '已完成' }} · {{ a.costTime || 0 }}ms</div>
            </div>
          </div>
          <p v-else class="panel-empty">暂无最近操作记录。</p>
        </div>
      </div>
    </template>

    <!-- ============ 内容操作员 ============ -->
    <template v-else-if="variant === 'operator'">
      <div class="cp-charts op">
        <div class="cp-panel chart-card">
          <div class="ph"><div><div class="t">素材流水线漏斗</div><div class="sub">点阶段筛选该状态素材</div></div></div>
          <div ref="opFunnelRef" class="chart-box h250"></div>
        </div>
        <div class="cp-panel chart-card wide">
          <div class="ph"><div><div class="t">近 14 天生产节奏 <span>ECharts</span></div><div class="sub">新建柱 × 送审线 × 驳回线，点柱子看当日明细</div></div><span class="more" @click="go('/liveOps/contentAnalysis')">内容分析 →</span></div>
          <div ref="opTrendRef" class="chart-box h250"></div>
        </div>
        <div class="cp-panel chart-card full">
          <div class="ph"><div><div class="t">主播产出排行</div><div class="sub">在库素材数 TOP，点扇条看该主播素材清单</div></div><span class="more" @click="go('/liveOps/opsStudio')">去作业台 →</span></div>
          <div ref="opRankRef" class="chart-box h220"></div>
        </div>
      </div>

      <div class="cp-panel">
        <div class="ph">
          <div><div class="t">内容流水线 <span>五阶段</span></div><div class="sub">点阶段查看该状态素材</div></div>
          <span class="more" @click="go('/liveOps/opsStudio')">去作业台开工 →</span>
        </div>
        <div class="cp-pipe">
          <div v-for="st in opStages" :key="st.key" class="pipe-stage" :style="{ '--c': st.color }" @click="go(`/liveOps/materials?status=${encodeURIComponent(st.key)}`)">
            <div class="ps-head"><span>{{ st.label }}</span><b>{{ st.count }}</b></div>
            <div class="ps-track"><i :style="{ width: st.pct + '%' }"></i></div>
            <div class="ps-items">
              <div v-for="it in st.items" :key="it.materialId" class="ps-item">{{ it.snippet || '（无内容）' }}</div>
              <div v-if="!st.items.length" class="ps-item">暂无素材</div>
            </div>
          </div>
        </div>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph"><div><div class="t">今天要推进的素材 <span>驳回优先</span></div><div class="sub">被驳回先改稿重提，其次待自检送审</div></div><span class="more" @click="go('/liveOps/materials')">素材页 →</span></div>
          <div v-if="opWorkItems.length" class="itm-list">
            <div v-for="it in opWorkItems" :key="it.materialId" class="itm" @click="go(`/liveOps/materials?status=${encodeURIComponent(it.status)}`)">
              <div class="tags"><span class="tg" :class="it.status === '已驳回' ? 'rose' : 'gold'">{{ it.status }}</span><span class="tg acc">{{ it.ownerName || '未归属' }}</span></div>
              <div class="itm-ttl">{{ it.snippet || '（无内容）' }}</div>
              <div class="itm-desc">停留 {{ it.ageDays || 0 }} 天</div>
            </div>
          </div>
          <p v-else class="panel-empty">当前没有待推进素材。</p>
        </div>
        <div class="cp-panel">
          <div class="ph"><div><div class="t">复核反馈 <span>最近意见</span></div><div class="sub">送审后复核员的修改建议</div></div><span class="more" @click="go('/liveOps/contentAnalysis')">内容分析 →</span></div>
          <div v-if="opFeedback.length" class="itm-list">
            <div v-for="f in opFeedback" :key="f.taskId" class="itm">
              <div class="tags"><span class="tg acc">{{ f.ownerName }} · {{ f.status }}</span><span class="tg gold">{{ f.updatedAt }}</span></div>
              <div class="itm-ttl">{{ f.reviewComment }}</div>
              <div class="itm-desc">{{ f.snippet }}</div>
            </div>
          </div>
          <p v-else class="panel-empty">暂无复核意见。</p>
        </div>
      </div>

      <div class="cp-cov">
        <div class="cov-l">
          <span class="cov-ic">◎</span>
          <div>
            <div class="cov-t1">内容生产链路</div>
            <div class="cov-t2">
              <span class="chain">
                <span class="chain-step">素材入库<b>{{ stats.materialTotal || 0 }}</b><i>→</i></span>
                <span class="chain-step">规则预检<b>{{ stats.taskTotal || 0 }}</b><i>→</i></span>
                <span class="chain-step">审查定级<b>{{ stats.violationTotal || 0 }}</b><i>→</i></span>
                <span class="chain-step">整改销项<b>{{ stats.rectifyDone || 0 }}</b><i>→</i></span>
                <span class="chain-step">归档<b>{{ stats.archived || 0 }}</b></span>
              </span>
            </div>
          </div>
        </div>
        <span class="live"><i class="live-dot"></i>实时同步中</span>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph"><div><div class="t">下一场直播需求</div></div><span class="more" @click="go('/liveOps/schedule')">排期 →</span></div>
          <div v-if="opUpcoming.length" class="itm-list">
            <div v-for="s in opUpcoming" :key="s.scheduleId" class="itm" @click="go('/liveOps/schedule')">
              <div class="tags"><span class="tg acc">{{ (s.date || '').slice(5) }} {{ s.time || s.slotStart }}</span><span class="tg gold">{{ s.studioName || '直播间' }}</span></div>
              <div class="itm-ttl">{{ s.anchorName }}</div>
              <div class="itm-desc">在库素材 {{ materialCount(s.anchorName) }} 条</div>
            </div>
          </div>
          <p v-else class="panel-empty">暂无待开播场次。</p>
        </div>
        <div class="cp-panel">
          <div class="ph"><div><div class="t">素材风险 <span>需关注</span></div></div></div>
          <div class="itm-list">
            <div v-for="r in opRisk" :key="r.key" class="itm">
              <div class="tags"><span class="tg" :class="r.bad ? 'rose' : 'acc'">{{ r.label }}</span></div>
              <div class="itm-ttl">{{ r.title }}</div>
              <div class="itm-desc">{{ r.desc }}</div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- ============ 合规复核员（保持原样） ============ -->
    <template v-else>
      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph">
            <div><div class="t">待复核任务 <span>按风险分排序</span></div><div class="sub">高风险素材优先复核</div></div>
            <span class="more" @click="go('/complianceCenter/reviewTask')">审查中心 →</span>
          </div>
          <div v-if="taskRows.length" class="itm-list">
            <div v-for="t in taskRows" :key="t.taskId" class="itm" @click="go('/complianceCenter/reviewTask')">
              <div class="tags"><span class="tg orange">{{ t.status }}</span><span class="tg rose">{{ t.riskScore }} 分</span><span class="tg acc">#{{ t.taskId }}</span></div>
              <div class="itm-ttl">{{ t.materialTitle }}</div>
              <div class="itm-desc">{{ t.createdAt }} 创建 · 待定级</div>
            </div>
          </div>
          <p v-else class="panel-empty">暂无待复核任务。</p>
        </div>
        <div class="cp-panel">
          <div class="ph">
            <div><div class="t">违规类型分布 <span>按算法来源</span></div><div class="sub">累计 {{ stats.violationTotal || 0 }} 项命中</div></div>
            <span class="more" @click="go('/complianceCenter/violation')">违规项 →</span>
          </div>
          <div v-if="typeRows.length" class="bars">
            <div v-for="t in typeRows" :key="t.name" class="bar-row">
              <span class="b-label">{{ t.name }}</span>
              <div class="b-track"><div class="b-fill" :style="{ width: t.pct + '%', background: t.color }"></div></div>
              <span class="b-val">{{ t.count }}</span>
            </div>
          </div>
          <p v-else class="panel-empty">暂无违规数据。</p>
        </div>
      </div>

      <div class="cp-lists">
        <div class="cp-panel">
          <div class="ph">
            <div><div class="t">高频违规词 <span>TOP 5</span></div><div class="sub">按命中次数排序</div></div>
            <span class="more" @click="go('/complianceCenter/dashboard')">报告看板 →</span>
          </div>
          <div v-if="wordRows.length" class="bars">
            <div v-for="w in wordRows" :key="w.word" class="bar-row">
              <span class="b-label word">{{ w.word }}</span>
              <div class="b-track"><div class="b-fill grad" :style="{ width: w.pct + '%' }"></div></div>
              <span class="b-val">{{ w.count }}</span>
            </div>
          </div>
          <p v-else class="panel-empty">暂无违规词数据。</p>
        </div>
        <div class="cp-panel">
          <div class="ph">
            <div><div class="t">整改与覆盖 <span>五级链路</span></div><div class="sub">整改及时率 {{ stats.rectifyRate || 0 }}%</div></div>
            <span class="more" @click="go('/complianceCenter/rectify')">整改跟踪 →</span>
          </div>
          <div class="rectify-box">
            <div class="rectify-num">{{ stats.rectifyRate || 0 }}<small>%</small></div>
            <div class="rectify-meta">
              <div><b>{{ stats.rectifyDone || 0 }}</b><span>已完成</span></div>
              <div><b>{{ (stats.rectifyTotal || 0) - (stats.rectifyDone || 0) }}</b><span>整改中</span></div>
              <div><b class="rose">{{ stats.rectifyOverdue || 0 }}</b><span>已逾期</span></div>
            </div>
          </div>
          <div class="rectify-track"><div class="rectify-fill" :style="{ width: (stats.rectifyRate || 0) + '%' }"></div></div>
        </div>
      </div>

      <div class="cp-cov">
        <div class="cov-l">
          <span class="cov-ic">◎</span>
          <div>
            <div class="cov-t1">合规覆盖概览</div>
            <div class="cov-t2">
              五级审查链路
              <span class="chain">
                <span v-for="(c, i) in chain" :key="c.name" class="chain-step">{{ c.name }}<b>{{ c.count }}</b><i v-if="i < chain.length - 1">→</i></span>
              </span>
              <span class="cov-sep"></span>
              累计审查 <b>{{ stats.taskTotal || 0 }}</b> 项 · 覆盖主播 <b>{{ stats.anchorTotal || 0 }}</b> 人
            </div>
          </div>
        </div>
        <span class="live"><i class="live-dot"></i>实时同步中</span>
      </div>
    </template>

    <!-- 图表下钻抽屉 -->
    <el-drawer v-model="drill.visible" :with-header="false" size="400px" append-to-body class="cp-drawer">
      <div class="cp-dw" v-if="drill.title">
        <div class="dw-eyebrow">{{ drill.eyebrow }}</div>
        <h3>{{ drill.title }}</h3>
        <div v-if="drill.big" class="dw-value">{{ drill.big }}<small v-if="drill.bigUnit">{{ drill.bigUnit }}</small></div>
        <div v-for="r in drill.rows" :key="r[0] + String(r[1])" class="dw-row"><span>{{ r[0] }}</span><b>{{ r[1] }}</b></div>
        <p v-if="!drill.rows.length && !drill.big" class="panel-empty">该维度暂无明细数据。</p>
        <button v-if="drill.path && canOpen(router, drill.path)" class="dw-go" @click="drill.visible = false; go(drill.path)">{{ drill.pathLabel || '进入详情 →' }}</button>
      </div>
    </el-drawer>

    <!-- 指标详情抽屉 -->
    <el-drawer v-model="detail.visible" :with-header="false" size="380px" append-to-body class="cp-drawer">
      <div v-if="detail.k" class="cp-dw">
        <div class="dw-eyebrow">指标详情 · {{ roleLabel }}视角</div>
        <h3>{{ detail.k.label }}</h3>
        <div class="dw-value">{{ detail.k.value }}<small>{{ detail.k.unit }}</small></div>
        <div class="dw-delta">{{ detail.k.delta }}</div>
        <p class="dw-foot">{{ detail.k.foot }}</p>
        <button v-if="canGoKpi(detail.k.label)" class="dw-go" @click="detail.visible = false; goKpi(detail.k.label)">进入详情页 →</button>
      </div>
    </el-drawer>

    <!-- 系统自检结果抽屉（管理员） -->
    <el-drawer v-model="sc.visible" :with-header="false" size="520px" append-to-body class="cp-drawer">
      <div class="cp-dw" v-if="sc.data">
        <div class="dw-eyebrow">系统自检 · {{ sc.data.generatedAt }}</div>
        <h3>体检 {{ sc.data.health?.ok }}/{{ sc.data.health?.total }} · 合规 {{ sc.data.compliance?.pass }}/{{ sc.data.compliance?.total }}</h3>
        <div class="sc-sec">
          <div class="sc-h">系统体检</div>
          <div v-for="h in sc.data.health?.items || []" :key="h.key" class="sc-row" :class="h.status">
            <span class="sc-dot"></span><b>{{ h.name }}</b><span class="sc-v">{{ h.value }}</span><em>{{ h.foot }}</em>
          </div>
        </div>
        <div class="sc-sec">
          <div class="sc-h">数据一致性 <span class="sc-badge" :class="{ bad: sc.data.consistency?.bad > 0 }">{{ sc.data.consistency?.bad || 0 }} 项异常</span></div>
          <div v-for="c in sc.data.consistency?.items || []" :key="c.key" class="sc-row" :class="c.status" @click="go(c.path)">
            <span class="sc-dot"></span><b>{{ c.name }}</b><span class="sc-v">{{ c.count }}</span><em>点击直达 →</em>
          </div>
        </div>
        <div class="sc-sec">
          <div class="sc-h">流程合规自检</div>
          <div v-for="(r, i) in sc.data.compliance?.items || []" :key="i" class="sc-row" :class="r.pass ? 'ok' : 'bad'" @click="go(r.path)">
            <span class="sc-dot"></span><b>{{ r.chain }} · {{ r.name }}</b><span class="sc-v">{{ r.pass ? '通过' : r.count + ' 处' }}</span><em>{{ r.detail }}</em>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus/es';
import request from '@/utils/request';
import { safePush, canOpen } from '@/utils/navigation';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { vizPalette, vizAxis, vizTooltip, roseOption, polarBarOption } from '@/views/business/components/viz/chartKit';

const router = useRouter();
const loading = ref(false);
const data = ref<any>({});
const ops = ref<any>({});
const content = ref<any>({});
const settle = ref<any>({});
const ai = ref<any>({});
const roles = ref<any[]>([]);
const audit = ref<any[]>([]);
const vio = ref<any>({});

const detail = reactive({ visible: false, k: null as any });
const sc = reactive({ visible: false, data: null as any });
useOverlayDismiss(detail);
useOverlayDismiss(sc);
const selfChecking = ref(false);
const aiProbing = ref(false);

const stats = computed(() => data.value.stats || {});
const variant = computed(() => data.value.variant || 'manager');
const roleLabel = computed(() => ({ admin: '平台管理', manager: '运营管理', operator: '内容运营', rechecker: '合规审查' })[variant.value] || '运营管理');
const heroTitle = computed(() => ({ admin: '今日平台研判', manager: '今日运营研判', operator: '今日内容研判', rechecker: '今日合规研判' })[variant.value] || '今日运营研判');
const generatedAt = computed(() => data.value.generatedAt || '--:--');
const levelText: Record<string, string> = { hi: '高', mid: '中', lo: '低' };
const advice = computed<any[]>(() => data.value.advice || []);
const n = (v: any) => Number(v || 0);

async function load() {
  loading.value = true;
  // 1) 所有角色都可访问的聚合接口，先拿到角色 variant
  try {
    const res: any = await request({ url: '/business/stats/cockpit', method: 'get' });
    data.value = res?.data ?? res ?? {};
  } catch {
    data.value = {};
  }
  const v = data.value.variant || 'manager';
  // 2) 只请求当前角色有权限的接口，避免越权 403 弹「操作没有权限」
  const grab = (url: string, params: any, assign: (d: any) => void) =>
    request({ url, method: 'get', params }).then((r: any) => assign(r?.data ?? r ?? {})).catch(() => {});
  const extra: Promise<any>[] = [];
  if (v === 'manager') {
    extra.push(grab('/business/cockpit/manager', undefined, (d) => (ops.value = d)));
    extra.push(grab('/business/settlement/summary', undefined, (d) => (settle.value = d)));
    extra.push(grab('/business/stats/auditLogs', undefined, (d) => (audit.value = d.items || [])));
  } else if (v === 'admin') {
    extra.push(grab('/business/ai/status', { probe: 1 }, (d) => (ai.value = d)));
    extra.push(grab('/business/stats/auditLogs', undefined, (d) => (audit.value = d.items || [])));
    extra.push(grab('/business/stats/violationAnalysis', undefined, (d) => (vio.value = d)));
    extra.push(
      request({ url: '/system/role/list', method: 'get', params: { pageNum: 1, pageSize: 20 } })
        .then((r: any) => (roles.value = r?.rows || []))
        .catch(() => {})
    );
  } else if (v === 'operator') {
    extra.push(grab('/business/stats/contentAnalysis', undefined, (d) => (content.value = d)));
  }
  await Promise.all(extra);
  loading.value = false;
  await nextTick();
  renderCharts();
}
onMounted(load);

function goData() { safePush(router, '/cockpit', { view: 'data' }); }
function goStudio() { safePush(router, '/liveOps/opsStudio'); }
function goMgr() { safePush(router, '/mine/mgrStudio'); }
function go(path: string) { if (path) safePush(router, path); }

/* ===== 一键自检 / AI 探测 ===== */
async function runSelfCheck() {
  selfChecking.value = true;
  try {
    const res: any = await request({ url: '/business/diagnostics/selfCheck', method: 'get' });
    sc.data = res.data || res;
    sc.visible = true;
  } catch (e: any) {
    sc.data = null;
    sc.visible = false;
    // 自检接口不可用时静默失败，不阻塞驾驶舱
  } finally {
    selfChecking.value = false;
  }
}
async function probeAi() {
  aiProbing.value = true;
  try {
    const res: any = await request({ url: '/business/ai/status', method: 'get', params: { probe: 1 }, timeout: 12000 });
    ai.value = res.data || {};
  } catch { /* ignore */ } finally { aiProbing.value = false; }
}

/* ===== 经理 ===== */
const mgrSchedule = computed<any[]>(() => data.value.scheduleList || []);
const mgrDecisions = computed<any[]>(() => {
  const out: any[] = [];
  (data.value.scheduleList || []).filter((s: any) => s.conflict).forEach((s: any) =>
    out.push({ key: `cf-${s.scheduleId}`, type: '档期冲突', level: 'high', title: `${s.anchorName} · ${s.date} ${s.time || s.slotStart}`, desc: `${s.studioName || '直播间'} · 需调整时段或直播间`, path: '/liveOps/schedule' }));
  (data.value.precheckList || []).filter((p: any) => p.result === '不通过').forEach((p: any) =>
    out.push({ key: `pc-${p.precheckId}`, type: '预检不通过', level: 'high', title: `商单 ${p.orderNo} 预检不通过`, desc: `${p.clientName} · ${p.blocker || '需先处理商品风险'}`, path: '/operationManage/order' }));
  if (n(settle.value.pendingCnt) > 0) out.push({ key: 'settle', type: '结算待处理', level: 'mid', title: `${n(settle.value.pendingCnt)} 笔结算待处理`, desc: `逾期 ${n(settle.value.overdueCnt)} 笔`, path: '/supply/settlement' });
  if (n(stats.value.pendingRecheck) > 0) out.push({ key: 'recheck', type: '审查待复核', level: 'mid', title: `${n(stats.value.pendingRecheck)} 项待复核`, desc: `累计命中违规 ${n(stats.value.violationTotal)} 项`, path: '/complianceCenter/workbench' });
  return out.slice(0, 6);
});
const mgrRisk = computed(() => {
  const rows: any[] = [];
  (data.value.certList || []).filter((c: any) => c.daysLeft <= 60).slice(0, 2).forEach((c: any) =>
    rows.push({ key: `cert-${c.certId}`, label: c.daysLeft < 0 ? '证照已过期' : '证照临期', bad: c.daysLeft < 0, title: `${c.anchorName} · ${c.certType}`, desc: `剩余 ${c.daysLeft} 天`, path: '/talent/anchors' }));
  (data.value.contractList || []).filter((c: any) => c.daysLeft <= 60).slice(0, 2).forEach((c: any) =>
    rows.push({ key: `ct-${c.contractId}`, label: c.daysLeft < 0 ? '合同已到期' : '合同临期', bad: c.daysLeft < 0, title: `${c.anchorName} · ${c.contractNo}`, desc: `剩余 ${c.daysLeft} 天`, path: '/talent/anchors' }));
  if (n(stats.value.precheckFail) > 0) rows.push({ key: 'pc', label: '预检不通过', bad: true, title: `${n(stats.value.precheckFail)} 单预检不通过`, desc: '禁止进入排期', path: '/operationManage/order' });
  return rows.slice(0, 5);
});
const mgrQuick = computed(() => [
  { label: '排期裁决', path: '/liveOps/schedule' },
  { label: '预警分诊', path: '/liveOps/alerts' },
  { label: '结算审批', path: '/supply/settlement' },
  { label: '商单预检', path: '/operationManage/order' },
  { label: '整改跟进', path: '/complianceCenter/rectify' },
  { label: '流程中心', path: '/mine/workflow' }
].filter((a) => canOpen(router, a.path)));

/* ===== 管理员 ===== */
const healthNodes = computed<any[]>(() => {
  const aiReachable = !!ai.value.reachable;
  return [
    { key: 'data', name: '业务数据', status: n(stats.value.orderTotal) + n(stats.value.materialTotal) > 0 ? 'ok' : 'warn', value: `${stats.value.orderTotal || 0} / ${stats.value.materialTotal || 0}`, foot: '商单 / 素材在库' },
    { key: 'review', name: '审查引擎', status: n(stats.value.taskTotal) > 0 ? 'ok' : 'warn', value: `${stats.value.taskTotal || 0} 任务`, foot: `违规 ${stats.value.violationTotal || 0} 项` },
    { key: 'rule', name: '规则依据', status: n(stats.value.ruleTotal) + n(stats.value.clauseTotal) > 0 ? 'ok' : 'warn', value: `${stats.value.ruleTotal || 0} / ${stats.value.clauseTotal || 0}`, foot: `判例 ${stats.value.caseTotal || 0} 例` },
    { key: 'ai', name: 'AI 引擎', status: aiReachable ? 'ok' : ai.value.enabled ? 'bad' : 'unknown', value: aiReachable ? '已连接' : ai.value.enabled ? '不可达' : '未启用', foot: ai.value.model || 'DeepSeek · 辅助' },
    { key: 'audit', name: '操作审计', status: 'ok', value: `${audit.value.length} 条`, foot: '业务模块留痕' },
    { key: 'role', name: '角色权限', status: roles.value.length ? 'ok' : 'warn', value: `${roles.value.length} 个`, foot: '账号 / 角色 / 菜单' }
  ];
});
const govTasks = computed<any[]>(() => {
  const out: any[] = [];
  if (n(stats.value.pendingRecheck) > 0) out.push({ key: 'recheck', type: '审查积压', level: 'high', title: `${n(stats.value.pendingRecheck)} 项待复核`, desc: '复核队列积压，影响归档节奏', path: '/complianceCenter/workbench' });
  if (n(stats.value.rectifyOverdue) > 0) out.push({ key: 'rectify', type: '整改逾期', level: 'high', title: `${n(stats.value.rectifyOverdue)} 项整改逾期`, desc: `闭环率 ${n(stats.value.rectifyRate)}%`, path: '/complianceCenter/rectify' });
  if (n(stats.value.highViolation) > 0) out.push({ key: 'vio', type: '高风险违规', level: 'mid', title: `${n(stats.value.highViolation)} 项高风险违规`, desc: '检查定级与规则命中', path: '/complianceCenter/violationAnalysis' });
  return out.slice(0, 6);
});
const adminQuick = computed(() => [
  { label: '用户管理', path: '/system/user' },
  { label: '角色管理', path: '/system/role' },
  { label: '菜单管理', path: '/system/menu' },
  { label: '规则库', path: '/complianceCenter/rule' },
  { label: '主线监督', path: '/govern/mainline' },
  { label: '操作审计', path: '/govern/audit' }
].filter((a) => canOpen(router, a.path)));

/* ===== 运营 ===== */
const opRows = computed<any[]>(() => content.value.rows || []);
const opFeedback = computed<any[]>(() => content.value.feedback || []);
const opStages = computed(() => {
  const defs = [
    { key: '未提交', label: '待自检', color: 'var(--accent)' },
    { key: '审查中', label: '审查中', color: 'var(--blue)' },
    { key: '待复核', label: '待复核', color: 'var(--gold)' },
    { key: '已驳回', label: '已驳回', color: 'var(--rose)' },
    { key: '已归档', label: '已归档', color: 'var(--emerald)' }
  ];
  const max = Math.max(1, ...defs.map((d) => opRows.value.filter((r: any) => r.status === d.key).length));
  return defs.map((d) => {
    const list = opRows.value.filter((r: any) => r.status === d.key);
    return { ...d, count: list.length, pct: Math.round((list.length * 100) / max), items: list.slice(0, 2) };
  });
});
const opWorkItems = computed(() => opRows.value.filter((r: any) => r.status === '已驳回' || r.status === '未提交').slice(0, 6));
const opUpcoming = computed<any[]>(() => (data.value.scheduleList || []).slice(0, 3));
const opRisk = computed(() => {
  const k = content.value.kpis || {};
  return [
    { key: 'rej', label: '被驳回', bad: n(k.rejected) > 0, title: `${n(k.rejected)} 条被驳回`, desc: '需修改后重新送审' },
    { key: 'uns', label: '待自检', bad: n(k.unsubmitted) > 0, title: `${n(k.unsubmitted)} 条待自检`, desc: '未完成合规自检' },
    { key: 'age', label: '停留', bad: n(k.avgPendingDays) > 2, title: `平均停留 ${n(k.avgPendingDays)} 天`, desc: '待处理素材' }
  ];
});
function materialCount(name: string) { return opRows.value.filter((r: any) => r.ownerName === name).length; }

/* ===== 复核员 / 共用 ===== */
const taskRows = computed(() => (data.value.taskList || []).slice(0, 5));
const chain = computed(() => data.value.chain || []);
const typeRows = computed(() => {
  const byType = data.value.byType || {};
  const total = Math.max(1, Object.values(byType).reduce((s: number, c: any) => s + Number(c), 0));
  const colors = ['var(--rose)', 'var(--accent)', 'var(--gold)', 'var(--blue)', 'var(--emerald)'];
  return Object.entries(byType).map(([name, count], i) => ({ name, count: Number(count), pct: Math.round((Number(count) / total) * 100), color: colors[i % colors.length] }));
});
const wordRows = computed(() => {
  const list = data.value.topWords || [];
  const max = Math.max(1, ...list.map((w: any) => Number(w.count)));
  return list.map((w: any) => ({ ...w, count: Number(w.count), pct: Math.round((Number(w.count) / max) * 100) }));
});
const auditItems = computed(() => audit.value.slice(0, 4));

const heroSummary = computed(() => {
  const s = stats.value;
  if (variant.value === 'operator') return `在约主播 <b class="acc">${n(s.anchorActive)}</b> 名 · 素材库 <b class="acc">${n(s.materialTotal)}</b> 条（<b class="gold">${n(s.materialPending)}</b> 条待提交/归档）；证照临期 <b class="rose">${n(s.certDue)}</b> 份、合同临期 <b class="rose">${n(s.contractDue)}</b> 份。`;
  if (variant.value === 'rechecker') return `待复核 <b class="rose">${n(s.pendingRecheck)}</b> 项 · 累计审查 <b class="acc">${n(s.taskTotal)}</b> 项 · 命中违规 <b class="rose">${n(s.violationTotal)}</b> 项；整改及时率 <b class="gold">${n(s.rectifyRate)}%</b>，<b class="rose">${n(s.rectifyOverdue)}</b> 项整改已逾期。`;
  const platform = variant.value === 'admin' ? `平台底账：规则 <b>${n(s.ruleTotal)}</b> 条 · 法条 <b>${n(s.clauseTotal)}</b> 条 · 判例 <b>${n(s.caseTotal)}</b> 例。` : '';
  return `在约主播 <b class="acc">${n(s.anchorActive)}</b> 名 · 商单总量 <b class="acc">${n(s.orderTotal)}</b> 单；证照与合同临期 <b class="rose">${n(s.certDue) + n(s.contractDue)}</b> 份，预检不通过 <b class="rose">${n(s.precheckFail)}</b> 单；命中违规 <b class="rose">${n(s.violationTotal)}</b> 项，整改及时率 <b class="gold">${n(s.rectifyRate)}%</b>。${platform}`;
});

const kpis = computed(() => {
  const s = stats.value;
  if (variant.value === 'manager') {
    const k = ops.value.kpis || {};
    if (dayFilter.value) {
      const per = dayAgg.value.count > 0 ? Math.round(dayAgg.value.gmv / dayAgg.value.count) : 0;
      return [
        { label: '窗口 GMV', value: Math.round(dayAgg.value.gmv).toLocaleString(), unit: '', icon: '窗', tone: 'acc', delta: `${dayFilter.value} · ${dayAgg.value.count} 场`, foot: `场均 ${per.toLocaleString()}` },
        { label: '窗口观看', value: dayAgg.value.viewers.toLocaleString(), unit: '', icon: '看', tone: 'green', delta: `场均 ${dayAgg.value.count ? Math.round(dayAgg.value.viewers / dayAgg.value.count).toLocaleString() : 0}`, foot: '点同一数据点退回全局' },
        { label: '商单总量', value: n(s.orderTotal), unit: '单', icon: '单', tone: 'blue', delta: `预检通过 ${n(s.precheckPass)}`, foot: `不通过 ${n(s.precheckFail)}` },
        { label: '命中违规', value: n(s.violationTotal), unit: '项', icon: '规', tone: 'rose', delta: `高风险 ${n(s.highViolation)}`, foot: '合规审查累计命中' }
      ];
    }
    return [
      { label: '本月合同额', value: n(k.gmv) > 0 ? `${Math.round(n(k.gmv))}` : n(s.orderTotal), unit: '', icon: '账', tone: 'acc', delta: `目标 ${Math.round(n(k.target))}`, foot: `毛利 ${Math.round(n(k.gross))}` },
      { label: '目标达成', value: k.achievement || 0, unit: '%', icon: '成', tone: 'green', delta: `本周排期 ${n(s.weekSchedule)}`, foot: `冲突 ${n(s.conflictCount)} 项` },
      { label: '商单总量', value: n(s.orderTotal), unit: '单', icon: '单', tone: 'blue', delta: `预检通过 ${n(s.precheckPass)}`, foot: `不通过 ${n(s.precheckFail)}` },
      { label: '命中违规', value: n(s.violationTotal), unit: '项', icon: '规', tone: 'rose', delta: `高风险 ${n(s.highViolation)}`, foot: '合规审查累计命中' }
    ];
  }
  if (variant.value === 'admin') {
    return [
      { label: '商单总量', value: n(s.orderTotal), unit: '单', icon: '单', tone: 'acc', delta: `预检通过 ${n(s.precheckPass)}`, foot: `不通过 ${n(s.precheckFail)}` },
      { label: '素材总量', value: n(s.materialTotal), unit: '条', icon: '档', tone: 'blue', delta: `待处理 ${n(s.materialPending)}`, foot: '内容生产在库' },
      { label: '审查任务', value: n(s.taskTotal), unit: '项', icon: '审', tone: 'gold', delta: `待复核 ${n(s.pendingRecheck)}`, foot: '复核队列' },
      { label: '规则依据', value: n(s.ruleTotal) + n(s.clauseTotal), unit: '条', icon: '规', tone: 'green', delta: `判例 ${n(s.caseTotal)}`, foot: '规则 / 法条' }
    ];
  }
  if (variant.value === 'operator') {
    return [
      { label: '在约主播', value: n(s.anchorActive), unit: '名', icon: '人', tone: 'acc', delta: `合同在约 ${n(s.contractActive)}`, foot: `证照临期 ${n(s.certDue)}` },
      { label: '素材总量', value: n(s.materialTotal), unit: '条', icon: '档', tone: 'blue', delta: `待提交 ${n(s.materialPending)}`, foot: '内容生产入口' },
      { label: '待提交素材', value: n(s.materialPending), unit: '条', icon: '送', tone: 'gold', delta: `素材总量 ${n(s.materialTotal)}`, foot: '自检/送审在素材页' },
      { label: '证照合同临期', value: n(s.certDue) + n(s.contractDue), unit: '份', icon: '证', tone: 'rose', delta: `证照 ${n(s.certDue)}`, foot: `合同 ${n(s.contractDue)}` }
    ];
  }
  const sev = data.value.bySeverity || {};
  return [
    { label: '待复核任务', value: n(s.pendingRecheck), unit: '项', icon: '审', tone: 'rose', delta: `待处理 ${n(s.taskPending)}`, foot: `已归档 ${n(s.archived)} · 总量 ${n(s.taskTotal)}` },
    { label: '累计审查', value: n(s.taskTotal), unit: '项', icon: '档', tone: 'acc', delta: `已归档 ${n(s.archived)}`, foot: `覆盖素材 ${n(s.materialTotal)} 条` },
    { label: '命中违规', value: n(s.violationTotal), unit: '项', icon: '规', tone: 'orange', delta: `高风险 ${n(s.highViolation)}`, foot: `高 ${n(sev['高'])} · 中 ${n(sev['中'])} · 低 ${n(sev['低'])}` },
    { label: '整改及时率', value: n(s.rectifyRate), unit: '%', icon: '改', tone: 'green', delta: `已完成 ${n(s.rectifyDone)}`, foot: `整改中 ${Math.max(0, n(s.rectifyTotal) - n(s.rectifyDone))} · 逾期 ${n(s.rectifyOverdue)}` }
  ];
});

const KPI_LINKS: Record<string, any> = {
  在约主播: ['/talent/readiness'], 素材总量: ['/liveOps/contentAnalysis'], 待提交素材: ['/liveOps/contentAnalysis', { status: '未提交' }],
  证照合同临期: ['/talent/readiness'], 商单总量: ['/operationManage/analysis'], 命中违规: ['/complianceCenter/violationAnalysis'],
  整改及时率: ['/complianceCenter/violationAnalysis'], 待复核任务: ['/complianceCenter/workbench'], 累计审查: ['/complianceCenter/workbench']
};
function canGoKpi(label: string) { const l = KPI_LINKS[label]; return !!l && canOpen(router, l[0]); }
function goKpi(label: string) { const l = KPI_LINKS[label]; if (l) safePush(router, l[0], l[1]); }
function openKpi(k: any) { detail.k = k; detail.visible = true; }
/* ================= 三期：真 ECharts 图表带 ================= */
const mgrTrendRef = ref<HTMLElement>();
/* 时间窗联动：点趋势上的某场→按该场日期切全页口径，再点同一点取消（2026-11-20 升级批） */
const dayFilter = ref('');
const daySessions = computed(() => {
  if (!dayFilter.value) return [];
  return ((ops.value.sessions || []) as any[]).filter((s) => dayKey(s) === dayFilter.value);
});
const dayKey = (s: any) => {
  const str = String(s.startTime || '');
  if (str.length >= 10) return str.slice(5, 10);
  return '';
};
const dayAgg = computed(() => {
  const arr = daySessions.value;
  return { count: arr.length, gmv: arr.reduce((a, b) => a + n(b.gmv), 0), viewers: arr.reduce((a, b) => a + n(b.viewers), 0) };
});
function clearDayFilter() { dayFilter.value = ''; renderCharts(); }
const mgrRoseRef = ref<HTMLElement>();
const mgrHeatRef = ref<HTMLElement>();
const adGaugeRef = ref<HTMLElement>();
const adRoseRef = ref<HTMLElement>();
const adHeatRef = ref<HTMLElement>();
const opFunnelRef = ref<HTMLElement>();
const opTrendRef = ref<HTMLElement>();
const opRankRef = ref<HTMLElement>();

const drill = reactive({ visible: false, eyebrow: '', title: '', big: '', bigUnit: '', rows: [] as [string, string][], path: '', pathLabel: '' });
useOverlayDismiss(drill);

let charts: echarts.ECharts[] = [];
function disposeCharts() { charts.forEach((c) => { try { c.dispose(); } catch { /* ignore */ } }); charts = []; }
const onWinResize = () => charts.forEach((c) => c.resize());
// 主题切换时按新 CSS 变量重渲染图表（cockpit-theme 事件在换肤落定后派发）
const onThemeSwap = () => renderCharts();
window.addEventListener('resize', onWinResize);
window.addEventListener('cockpit-theme', onThemeSwap);
onBeforeUnmount(() => { window.removeEventListener('resize', onWinResize); window.removeEventListener('cockpit-theme', onThemeSwap); disposeCharts(); });

function openDrill(o: Partial<typeof drill>) {
  Object.assign(drill, { eyebrow: '', title: '', big: '', bigUnit: '', rows: [], path: '', pathLabel: '' }, o, { visible: true });
}
function emptyChart(el: HTMLElement, txt: string) {
  const c = echarts.init(el);
  c.setOption({ title: { text: txt, left: 'center', top: 'middle', textStyle: { color: vizPalette().text, fontSize: 12, fontWeight: 400 } } });
  charts.push(c);
}
const WD = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
function mountHeat(el: HTMLElement, items: { d: Date; label: string }[], color: string, onPick: (cell: { count: number; samples: string[] }, wd: number, h: number) => void) {
  if (!items.length) return emptyChart(el, '暂无样本，运行数据积累后自动点亮');
  const hours = items.map((i) => i.d.getHours());
  const hourLo = Math.min(8, Math.min(...hours));
  const hourHi = Math.max(22, Math.max(...hours));
  const cols: string[] = [];
  for (let h = hourLo; h <= hourHi; h++) cols.push(`${h}时`);
  const cells = new Map<string, { count: number; samples: string[] }>();
  for (const it of items) {
    const wd = (it.d.getDay() + 6) % 7;
    const h = it.d.getHours();
    if (h < hourLo || h > hourHi) continue;
    const key = `${wd}-${h}`;
    const cell = cells.get(key) || { count: 0, samples: [] as string[] };
    cell.count++;
    if (cell.samples.length < 8) cell.samples.push(it.label);
    cells.set(key, cell);
  }
  const data: [number, number, number][] = [];
  let max = 1;
  cells.forEach((v, k) => {
    const [wd, h] = k.split('-').map(Number);
    data.push([h - hourLo, wd, v.count]);
    if (v.count > max) max = v.count;
  });
  const c = echarts.init(el);
  const p = vizPalette();
  c.setOption({
    tooltip: { ...vizTooltip(), formatter: (t: any) => `${WD[t.value[1]]} ${cols[t.value[0]]}<br/><b>${t.value[2]}</b> 条，点击看清单` },
    grid: { left: 40, right: 10, top: 8, bottom: 22 },
    xAxis: { type: 'category', data: cols, axisLabel: { color: p.text, fontSize: 9.5, interval: hourHi - hourLo > 13 ? 1 : 0 }, axisLine: { lineStyle: { color: p.line } }, axisTick: { show: false }, splitLine: { show: false } },
    yAxis: { type: 'category', data: WD, axisLabel: { color: p.text, fontSize: 10 }, axisLine: { show: false }, axisTick: { show: false } },
    visualMap: { show: false, min: 0, max, inRange: { color: ['rgba(148,163,184,.10)', color] } },
    series: [{ type: 'heatmap', data, itemStyle: { borderRadius: 3 }, emphasis: { itemStyle: { shadowBlur: 8, shadowColor: 'rgba(0,0,0,.45)' } } }]
  });
  c.on('click', (t: any) => {
    const wd = t.value[1];
    const h = hourLo + t.value[0];
    const cell = cells.get(`${wd}-${h}`);
    if (cell) onPick(cell, wd, h);
  });
  charts.push(c);
}

function renderManagerCharts() {
  const p = vizPalette();
  const trend = (ops.value.trend || []) as any[];
  if (mgrTrendRef.value) {
    const el = mgrTrendRef.value;
    if (!trend.length) emptyChart(el, '暂无场次记录，开播后自动生成战绩曲线');
    else {
      const c = echarts.init(el);
      (el as any).__mgrTrend = c; // 供自动化巡检精算数据点坐标（convertFromData），不参与渲染
      c.setOption({
        tooltip: { ...vizTooltip(), trigger: 'axis' },
        legend: { data: ['GMV(万)', '观看人次'], textStyle: { color: p.text, fontSize: 10.5 }, top: 0, right: 0, itemWidth: 14, itemHeight: 8 },
        grid: { left: 46, right: 50, top: 30, bottom: 22 },
        xAxis: { type: 'category', data: trend.map((t) => t.name), axisLabel: { color: p.text, fontSize: 10 }, axisLine: { lineStyle: { color: p.line } }, axisTick: { show: false }, splitLine: { show: false } },
        yAxis: [
          { type: 'value', name: 'GMV(万)', nameTextStyle: { color: p.text, fontSize: 10 }, axisLabel: { color: p.text, fontSize: 10 }, splitLine: { lineStyle: { color: p.line } } },
          { type: 'value', name: '观看', nameTextStyle: { color: p.text, fontSize: 10 }, axisLabel: { color: p.text, fontSize: 10 }, splitLine: { show: false } }
        ],
        series: [
          { name: 'GMV(万)', type: 'line', smooth: true, symbolSize: (val: any, params: any) => (trend[params.dataIndex] && dayKey(trend[params.dataIndex]) === dayFilter.value ? 13 : 8), data: trend.map((t) => Math.round((n(t.gmv) / 10000) * 10) / 10), lineStyle: { width: 2.5, color: p.gold }, itemStyle: { color: p.gold }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(231,185,60,.32)' }, { offset: 1, color: 'rgba(231,185,60,0)' }]) } },
          { name: '观看人次', type: 'line', yAxisIndex: 1, smooth: true, symbolSize: 6, data: trend.map((t) => n(t.viewers)), lineStyle: { width: 2, color: p.accent }, itemStyle: { color: p.accent } }
        ]
      });
      c.on('click', (t: any) => {
        const s = trend[t.dataIndex];
        if (!s) return;
        const key = dayKey(s);
        if (!key) return;
        // 趋势点专职时间窗开关：场次下钻仍走热力/玫瑰图，避免抽屉吃掉第二次点击（2026-11-20 升级批实测修正）
        if (dayFilter.value === key) {
          dayFilter.value = '';
          renderCharts();
          ElMessage({ message: '已退回全周期口径', type: 'info', duration: 1600, grouping: true });
          return;
        }
        dayFilter.value = key;
        renderCharts();
        ElMessage({ message: `时间窗切到 ${key}：${dayAgg.value.count} 场 / GMV ${(dayAgg.value.gmv / 10000).toFixed(1)} 万 / 观看 ${dayAgg.value.viewers.toLocaleString()}，再点该点退回全周期`, type: 'success', duration: 2600, grouping: true });
      });
      charts.push(c);
    }
  }
  if (mgrRoseRef.value) {
    const rows = ((ops.value.clients || []) as any[]).map((r) => ({ name: String(r.name || '-'), value: n(r.amount) })).filter((r) => r.value > 0);
    if (!rows.length) emptyChart(mgrRoseRef.value, '暂无商单金额分布');
    else {
      const c = echarts.init(mgrRoseRef.value);
      c.setOption(roseOption(rows, false, { legend: true }) as any);
      c.on('click', (t: any) => {
        const cl = ((ops.value.clients || []) as any[]).find((r) => String(r.name) === t.name);
        if (!cl) return;
        openDrill({ eyebrow: '客户下钻 · 运营经理', title: t.name, big: Math.round(n(cl.amount)).toLocaleString(), bigUnit: '商单金额', rows: [['商单数', `${n(cl.orders)} 单`], ['毛利', Math.round(n(cl.gross)).toLocaleString()], ['金额占比', `${Math.round((n(cl.amount) / Math.max(1, rows.reduce((s, r) => s + r.value, 0))) * 100)}%`]], path: '/operationManage/order', pathLabel: '去商单看板 →' });
      });
      charts.push(c);
    }
  }
  if (mgrHeatRef.value) {
    const items = ((ops.value.sessions || []) as any[])
      .map((s) => ({ d: new Date(String(s.startTime || '').replace(' ', 'T')), label: `${String(s.startTime || '').slice(11, 16)} ${s.anchorName || '未指派'}　GMV ${Math.round(n(s.gmv)).toLocaleString()}` }))
      .filter((i) => !isNaN(i.d.getTime()));
    mountHeat(mgrHeatRef.value, items, p.gold, (cell, wd, h) => {
      openDrill({ eyebrow: '开播热力下钻', title: `${WD[wd]} ${h}:00 档`, big: `${cell.count}`, bigUnit: '场', rows: cell.samples.map((x, i) => [`场次 ${i + 1}`, x] as [string, string]), path: '/liveOps/schedule', pathLabel: '去排期台 →' });
    });
  }
}

function renderOperatorCharts() {
  const p = vizPalette();
  if (opFunnelRef.value) {
    const dist = (content.value.statusDist || []) as any[];
    const order = ['未提交', '审查中', '待复核', '已驳回', '已归档'];
    const colors = [p.accent, p.blue, p.gold, p.rose, p.emerald];
    const data = order.map((k) => ({ name: k, value: n(dist.find((d) => d.name === k)?.value) })).filter((d) => d.value > 0);
    if (!data.length) emptyChart(opFunnelRef.value, '素材库还是空的，去作业台开写第一条');
    else {
      const c = echarts.init(opFunnelRef.value);
      c.setOption({
        tooltip: { ...vizTooltip(), formatter: '{b}：{c} 条，点击查看该状态素材' },
        series: [{ type: 'funnel', left: '4%', width: '92%', top: 8, bottom: 8, minSize: '16%', sort: 'none', gap: 5, label: { show: true, position: 'inside', color: '#0b1220', fontSize: 11.5, fontWeight: 700, formatter: '{b} {c}' }, itemStyle: { borderWidth: 0, borderRadius: 4 }, data, color: data.map((d) => colors[order.indexOf(d.name) % colors.length]) }]
      } as any);
      c.on('click', (t: any) => {
        const rows = opRows.value.filter((r: any) => r.status === t.name).slice(0, 8);
        openDrill({ eyebrow: '流水线下钻 · 内容运营', title: `${t.name} · ${t.value} 条`, rows: rows.map((r: any, i) => [`素材 ${i + 1}`, `${(r.snippet || '（无内容）').slice(0, 18)} · ${r.ownerName || '未归属'}`] as [string, string]), path: `/liveOps/materials?status=${encodeURIComponent(t.name)}`, pathLabel: '筛选该状态素材 →' });
      });
      charts.push(c);
    }
  }
  if (opTrendRef.value) {
    const trend = (content.value.trend || []) as any[];
    if (!trend.length) emptyChart(opTrendRef.value, '近 14 天暂无生产记录');
    else {
      const c = echarts.init(opTrendRef.value);
      c.setOption({
        tooltip: { ...vizTooltip(), trigger: 'axis' },
        legend: { data: ['新建', '送审', '驳回'], textStyle: { color: p.text, fontSize: 10.5 }, top: 0, right: 0, itemWidth: 14, itemHeight: 8 },
        grid: { left: 34, right: 14, top: 30, bottom: 22 },
        xAxis: { type: 'category', data: trend.map((t) => t.date), axisLabel: { color: p.text, fontSize: 9.5, interval: 1 }, axisLine: { lineStyle: { color: p.line } }, axisTick: { show: false } },
        yAxis: { type: 'value', minInterval: 1, axisLabel: { color: p.text, fontSize: 10 }, splitLine: { lineStyle: { color: p.line } } },
        series: [
          { name: '新建', type: 'bar', barWidth: 10, itemStyle: { color: p.accent, borderRadius: [3, 3, 0, 0], opacity: 0.85 }, data: trend.map((t) => n(t.a)) },
          { name: '送审', type: 'line', smooth: true, symbolSize: 5, lineStyle: { width: 2, color: p.gold }, itemStyle: { color: p.gold }, data: trend.map((t) => n(t.b)) },
          { name: '驳回', type: 'line', smooth: true, symbolSize: 5, lineStyle: { width: 2, color: p.rose, type: 'dashed' }, itemStyle: { color: p.rose }, data: trend.map((t) => n(t.c)) }
        ]
      });
      c.on('click', (t: any) => {
        const d0 = trend[t.dataIndex];
        if (!d0) return;
        openDrill({ eyebrow: '生产节奏下钻', title: `${d0.date} 当日流水`, rows: [['新建素材', `${n(d0.a)} 条`], ['送审', `${n(d0.b)} 条`], ['被驳回', `${n(d0.c)} 条`]], path: '/liveOps/contentAnalysis', pathLabel: '去内容分析 →' });
      });
      charts.push(c);
    }
  }
  if (opRankRef.value) {
    const rows = ((content.value.topOwners || []) as any[]).map((o) => ({ name: String(o.name || '-'), value: n(o.cnt ?? o.pending ?? o.value) })).filter((o) => o.value > 0).slice(0, 8);
    if (!rows.length) emptyChart(opRankRef.value, '暂无归属主播的素材');
    else {
      const c = echarts.init(opRankRef.value);
      c.setOption(polarBarOption(rows) as any);
      c.on('click', (t: any) => {
        const mine = opRows.value.filter((r: any) => r.ownerName === t.name).slice(0, 8);
        openDrill({ eyebrow: '主播产出下钻', title: t.name, big: `${n((content.value.topOwners || []).find((o: any) => o.name === t.name)?.pending ?? t.value)}`, bigUnit: '条未归档素材', rows: mine.map((r: any, i) => [`素材 ${i + 1}`, `${(r.snippet || '（无内容）').slice(0, 18)} · ${r.status}`] as [string, string]), path: '/liveOps/opsStudio', pathLabel: '去作业台处理 →' });
      });
      charts.push(c);
    }
  }
}

function renderAdminCharts() {
  const p = vizPalette();
  if (adGaugeRef.value) {
    const nodes = healthNodes.value;
    const ok = nodes.filter((h: any) => h.status === 'ok').length;
    const score = Math.round((ok / Math.max(1, nodes.length)) * 100);
    const c = echarts.init(adGaugeRef.value);
    c.setOption({
      series: [{
        type: 'gauge', startAngle: 220, endAngle: -40, min: 0, max: 100, radius: '92%', center: ['50%', '58%'],
        progress: { show: true, width: 15, itemStyle: { color: score >= 80 ? p.emerald : score >= 50 ? p.gold : p.rose } },
        axisLine: { lineStyle: { width: 15, color: [[1, 'rgba(148,163,184,.16)']] } },
        pointer: { show: false }, axisTick: { show: false }, splitLine: { show: false }, axisLabel: { show: false },
        anchor: { show: false }, title: { show: true, offsetCenter: [0, '40%'], color: p.text, fontSize: 11 },
        detail: { valueAnimation: true, fontSize: 36, fontWeight: 800, color: p.text, offsetCenter: [0, '6%'], formatter: '{value}' },
        data: [{ value: score, name: `${ok}/${nodes.length} 节点正常 · 点击跑全量体检` }]
      }]
    } as any);
    c.on('click', () => { if (!selfChecking.value) runSelfCheck(); });
    charts.push(c);
  }
  if (adRoseRef.value) {
    let rows: { name: string; value: number }[] = [];
    const vt = vio.value.byType;
    if (Array.isArray(vt)) rows = vt.map((r: any) => ({ name: String(r.name || '-'), value: n(r.cnt ?? r.value) }));
    else if (vio.value.byType || data.value.byType) rows = Object.entries(vio.value.byType || data.value.byType || {}).map(([k, v]: any) => ({ name: k, value: n(v) }));
    rows = rows.filter((r) => r.value > 0);
    if (!rows.length) emptyChart(adRoseRef.value, '暂无违规命中分布');
    else {
      const c = echarts.init(adRoseRef.value);
      c.setOption(roseOption(rows, false, { legend: true }) as any);
      c.on('click', (t: any) => {
        const total = rows.reduce((s, r) => s + r.value, 0);
        openDrill({ eyebrow: '违规类型下钻 · 平台治理', title: t.name, big: `${t.value}`, bigUnit: `命中 · 占 ${Math.round((t.value / Math.max(1, total)) * 100)}%`, rows: [['处置口径', t.name.includes('AC') ? '词库直查命中，考虑增补变体映射' : '算法识别命中，抽查误报率']], path: '/complianceCenter/violationAnalysis', pathLabel: '去违规分析 →' });
      });
      charts.push(c);
    }
  }
  if (adHeatRef.value) {
    const items = (audit.value as any[])
      .map((a) => ({ d: new Date(String(a.operTime || '').replace(' ', 'T')), label: `${String(a.operTime || '').slice(11, 16)} ${a.operName || '系统'} · ${a.title || '业务操作'}` }))
      .filter((i) => !isNaN(i.d.getTime()));
    mountHeat(adHeatRef.value, items, p.purple, (cell, wd, h) => {
      openDrill({ eyebrow: '平台活跃下钻', title: `${WD[wd]} ${h}:00 档`, big: `${cell.count}`, bigUnit: '次业务操作', rows: cell.samples.map((x, i) => [`操作 ${i + 1}`, x] as [string, string]), path: '/govern/audit', pathLabel: '去操作审计 →' });
    });
  }
}

function renderCharts() {
  disposeCharts();
  const v = variant.value;
  if (v === 'manager') renderManagerCharts();
  else if (v === 'operator') renderOperatorCharts();
  else if (v === 'admin') renderAdminCharts();
}
</script>

<style lang="scss" scoped>
.cp-page { display: flex; flex-direction: column; gap: 16px; }

/* Hero */
.cp-hero { position: relative; overflow: hidden; border-radius: 14px; border: 1px solid var(--a25); background: linear-gradient(105deg, var(--hero1), var(--c2t) 48%, var(--hero2)); padding: 20px 22px; box-shadow: 0 10px 30px rgba(0,0,0,.18); }
.hero-ring { position: absolute; right: -46px; top: -70px; width: 200px; height: 200px; border-radius: 50%; border: 22px solid var(--a10); pointer-events: none; }
.hero-ring.r2 { right: 92px; top: -120px; width: 260px; height: 260px; border-width: 1px; border-color: var(--a25); opacity: .55; }
.hero-grid { position: relative; display: grid; grid-template-columns: minmax(0, 3fr) minmax(280px, 2fr); gap: 28px; }
.hero-ttl { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 700; color: var(--accent-t); }
.hero-ttl .spark { color: var(--gold); text-shadow: 0 0 12px var(--gold); }
.hero-ttl .badge { margin-left: auto; font-size: 11px; font-weight: 600; color: var(--on); background: var(--acc-grad); border-radius: 6px; padding: 2px 10px; white-space: nowrap; }
.hero-sum { margin: 14px 0 0; font-size: 13.5px; line-height: 2; color: var(--sub); }
.hero-sum :deep(b) { color: var(--text); font-weight: 700; padding: 0 2px; }
.hero-sum :deep(b.rose) { color: var(--rose); }
.hero-sum :deep(b.gold) { color: var(--gold); }
.hero-sum :deep(b.acc) { color: var(--accent-t); }
.hero-foot { margin-top: 12px; display: flex; align-items: center; gap: 8px; font-size: 12px; color: var(--faint); }
.hero-foot .sep { width: 1px; height: 12px; background: var(--a25); }
.hero-data { margin-left: auto; border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); border-radius: 8px; padding: 5px 11px; font-size: 12px; cursor: pointer; }
.hero-data:hover { background: var(--a25); }
.live-dot { width: 6px; height: 6px; border-radius: 50%; background: var(--emerald); box-shadow: 0 0 8px var(--emerald); display: inline-block; flex-shrink: 0; }
.hero-side { border-left: 1px solid var(--a25); padding-left: 26px; min-width: 0; }
.side-h { font-size: 14px; font-weight: 700; color: var(--text); }
.side-h span { margin-left: 6px; font-size: 11.5px; font-weight: 400; color: var(--faint); }
.adv-row { display: flex; align-items: flex-start; gap: 10px; padding: 7px 0; }
.adv-row .p { flex-shrink: 0; font-size: 10px; font-weight: 700; border-radius: 5px; padding: 1px 7px; margin-top: 3px; }
.adv-row .p.hi { background: var(--rose-bg); color: var(--rose); }
.adv-row .p.mid { background: var(--orange-bg); color: var(--orange); }
.adv-row .p.lo { background: var(--blue-bg); color: var(--blue-t); }
.adv-row .tx { font-size: 12.5px; line-height: 1.7; color: var(--sub); overflow: hidden; }
.adv-empty { margin: 10px 0 0; font-size: 12.5px; color: var(--faint); }

/* KPI */
.kpi-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 14px; }
.kpi-card { position: relative; overflow: hidden; border-radius: 12px; padding: 14px 16px; border: 1px solid var(--line-soft); background: linear-gradient(135deg, var(--c1t), var(--panel)); transition: transform .2s, border-color .2s; cursor: pointer; }
.kpi-card:hover { transform: translateY(-2px); }
.kpi-card.acc { background: linear-gradient(135deg, var(--c1t), var(--c2t) 55%, var(--panel)); border-color: var(--a25); }
.kpi-card.blue { background: linear-gradient(135deg, var(--blue-g1), var(--blue-g2), var(--panel)); border-color: var(--blue-bd); }
.kpi-card.rose { background: linear-gradient(135deg, var(--rose-g1), var(--rose-g2), var(--panel)); border-color: var(--rose-bd); }
.kpi-card.green { background: linear-gradient(135deg, var(--green-g1), var(--green-g2), var(--panel)); border-color: var(--green-bd); }
.kpi-card.orange { background: linear-gradient(135deg, var(--orange-bg), var(--panel)); border-color: var(--a25); }
.kpi-card.gold { background: linear-gradient(135deg, var(--gold-bg), var(--panel)); border-color: var(--a25); }
.kpi-card .deco { position: absolute; right: -22px; top: -30px; width: 84px; height: 84px; border-radius: 50%; border: 1px solid var(--a25); background: var(--a10); pointer-events: none; }
.kpi-top { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.kpi-top .lbl { font-size: 13px; font-weight: 600; color: var(--text); white-space: nowrap; }
.kpi-top .ic { width: 30px; height: 30px; border-radius: 9px; display: grid; place-items: center; font-size: 13px; color: var(--accent-t); border: 1px solid var(--a25); background: var(--a10); flex-shrink: 0; }
.kpi-card.blue .ic { color: var(--blue-t); border-color: var(--blue-bd); background: var(--blue-bg); }
.kpi-card.rose .ic { color: var(--rose); border-color: var(--rose-bd); background: var(--rose-bg); }
.kpi-card.green .ic { color: var(--emerald-t); border-color: var(--green-bd); background: var(--emerald-bg); }
.kpi-card.gold .ic { color: var(--gold); border-color: var(--gold); background: var(--gold-bg); }
.kpi-card.orange .ic { color: var(--orange); border-color: var(--orange); background: var(--orange-bg); }
.kpi-num { display: flex; align-items: flex-end; justify-content: space-between; gap: 10px; margin-top: 10px; }
/* ===== 三期图表带 ===== */
.cp-charts { display: grid; gap: 14px; margin-bottom: 14px; }
.cp-charts.mgr { grid-template-columns: 2fr 1fr; }
.cp-charts.mgr .chart-card.full { grid-column: 1 / -1; }
.cp-charts.op { grid-template-columns: 1fr 2fr; }
.cp-charts.op .chart-card.full { grid-column: 1 / -1; }
.cp-charts.adm { grid-template-columns: 1fr 1.5fr; }
.cp-charts.adm .chart-card.wide2 { grid-column: 1 / -1; }
.chart-card { min-width: 0; }
.chart-box { width: 100%; }
.chart-box.h200 { height: 200px; }
.chart-box.h220 { height: 220px; }
.chart-box.h240 { height: 240px; }
.chart-box.h250 { height: 250px; }
.cp-dw .dw-row { display: flex; justify-content: space-between; align-items: baseline; gap: 12px; padding: 8px 2px; border-bottom: 1px dashed var(--line, rgba(148,163,184,.2)); font-size: 12.5px; color: var(--mut, #94a3b8); }
.cp-dw .dw-row b { color: var(--text, #e2e8f0); font-weight: 600; max-width: 62%; text-align: right; }
@media (max-width: 1100px) {
  .cp-charts { grid-template-columns: 1fr; }
  .cp-charts .chart-card.full, .cp-charts .chart-card.wide2 { grid-column: auto; }
}
.kpi-num .v { font-size: 28px; font-weight: 700; line-height: 1; color: var(--text); font-variant-numeric: tabular-nums; white-space: nowrap; }

.kpi-num .v small { font-size: 12px; font-weight: 400; color: var(--mut); margin-left: 3px; }
.kpi-num .delta { font-size: 10.5px; border-radius: 999px; padding: 2px 8px; white-space: nowrap; border: 1px solid var(--a25); background: var(--a10); color: var(--accent-t); }
.kpi-card.blue .delta { border-color: var(--blue-bd); background: var(--blue-bg); color: var(--blue-t); }
.kpi-card.rose .delta { border-color: var(--rose-bd); background: var(--rose-bg); color: var(--rose); }
.kpi-card.green .delta { border-color: var(--green-bd); background: var(--emerald-bg); color: var(--emerald-t); }
.kpi-card.gold .delta { border-color: var(--gold); background: var(--gold-bg); color: var(--gold); }
.kpi-card.orange .delta { border-color: var(--orange); background: var(--orange-bg); color: var(--orange); }
.kpi-foot { margin-top: 8px; display: flex; align-items: center; gap: 7px; font-size: 11.5px; color: var(--faint); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.gdot { width: 6px; height: 6px; border-radius: 50%; background: var(--accent); box-shadow: 0 0 6px var(--glow); flex-shrink: 0; }
.kpi-card.blue .gdot { background: var(--blue); box-shadow: 0 0 6px var(--blue); }
.kpi-card.rose .gdot { background: var(--rose); box-shadow: 0 0 6px var(--rose); }
.kpi-card.green .gdot { background: var(--emerald); box-shadow: 0 0 6px var(--emerald); }
.kpi-card.gold .gdot { background: var(--gold); box-shadow: 0 0 6px var(--gold); }
.kpi-card.orange .gdot { background: var(--orange); box-shadow: 0 0 6px var(--orange); }

/* 面板 / 列表 / 标签 */
.cp-lists { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 16px; }
.cp-panel { display: flex; flex-direction: column; border-radius: 12px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); overflow: hidden; min-width: 0; }
.cp-panel .ph { display: flex; align-items: center; justify-content: space-between; gap: 12px; border-bottom: 1px solid var(--line-soft); padding: 14px 18px; background: var(--ph-bg); }
.cp-panel .ph .f-tag { font-size: 11px; font-weight: 700; color: #14100a; background: var(--gold, #e7b93c); border-radius: 999px; padding: 3px 11px; white-space: nowrap; cursor: pointer; box-shadow: 0 0 10px rgba(231,185,60,.4); }
.cp-panel .ph .f-tag:hover { filter: brightness(1.08); }
.cp-panel .ph .t { display: flex; align-items: center; gap: 9px; font-size: 15px; font-weight: 700; color: var(--text); white-space: nowrap; }
.cp-panel .ph .t::before { content: ''; width: 4px; height: 16px; border-radius: 2px; background: var(--acc-grad); box-shadow: 0 0 8px var(--glow); flex-shrink: 0; }
.cp-panel .ph .t span { font-size: 10.5px; font-weight: 600; color: var(--on); background: var(--acc-grad); border-radius: 4px; padding: 1px 7px; white-space: nowrap; }
.cp-panel .ph .sub { margin-top: 4px; padding-left: 13px; font-size: 11px; color: var(--faint); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.cp-panel .ph .more { font-size: 12px; color: var(--accent-t); cursor: pointer; white-space: nowrap; flex-shrink: 0; }
.cp-panel .ph .more:hover { text-decoration: underline; }
.itm-list { display: flex; flex-direction: column; }
.itm { padding: 12px 18px; border-bottom: 1px solid var(--line-soft); transition: background .15s; cursor: pointer; }
.itm:last-child { border-bottom: 0; }
.itm:hover { background: var(--itm-hover); }
.itm-ttl { margin-top: 7px; font-size: 13.5px; font-weight: 600; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.itm-desc { margin-top: 3px; font-size: 12px; color: var(--mut); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.tags { display: flex; flex-wrap: wrap; gap: 6px; align-items: center; }
.tg { font-size: 10.5px; font-weight: 500; border-radius: 5px; padding: 1px 8px; white-space: nowrap; background: var(--a10); color: var(--accent-t); }
.tg.acc { background: var(--a10); color: var(--accent-t); }
.tg.blue { background: var(--blue-bg); color: var(--blue-t); }
.tg.green { background: var(--emerald-bg); color: var(--emerald-t); }
.tg.rose { background: var(--rose-bg); color: var(--rose); }
.tg.orange { background: var(--orange-bg); color: var(--orange); }
.tg.gold { background: var(--gold-bg); color: var(--gold); }
.panel-empty { margin: 0; padding: 30px 18px; text-align: center; font-size: 12.5px; color: var(--faint); }

/* 按钮 / 快捷 */
.cp-btn { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); border-radius: 8px; padding: 6px 12px; font-size: 12px; cursor: pointer; transition: background .16s; }
.cp-btn:hover { background: var(--a25); }
.cp-btn.ghost { border-color: var(--line); background: transparent; color: var(--sub); }
.cp-btn.ghost:hover { border-color: var(--a40); color: var(--accent-t); background: var(--a10); }
.quick-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; padding: 14px 18px 16px; }
.quick-grid .cp-btn { width: 100%; }

/* 条形图 */
.bars { display: flex; flex-direction: column; gap: 12px; padding: 14px 18px 16px; }
.bar-row { display: flex; align-items: center; gap: 10px; min-width: 0; }
.b-label { width: 86px; flex-shrink: 0; font-size: 12.5px; color: var(--sub); text-align: right; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.b-label.word { width: 66px; }
.b-track { flex: 1; height: 10px; border-radius: 999px; background: var(--input-bg); overflow: hidden; min-width: 0; }
.b-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--c1), var(--c3)); transition: width .6s ease; }
.b-fill.grad { background: var(--acc-grad); }
.b-val { width: 34px; flex-shrink: 0; font-size: 12.5px; color: var(--sub); font-variant-numeric: tabular-nums; text-align: right; }

/* 整改 */
.rectify-box { display: flex; align-items: center; gap: 26px; padding: 16px 18px 8px; }
.rectify-num { font-size: 40px; font-weight: 800; line-height: 1; color: var(--emerald); font-variant-numeric: tabular-nums; }
.rectify-num small { font-size: 14px; font-weight: 400; color: var(--mut); margin-left: 3px; }
.rectify-meta { display: flex; gap: 26px; }
.rectify-meta > div { display: flex; flex-direction: column; gap: 2px; }
.rectify-meta b { font-size: 19px; color: var(--text); font-variant-numeric: tabular-nums; }
.rectify-meta b.rose { color: var(--rose); }
.rectify-meta span { font-size: 11px; color: var(--faint); }
.rectify-track { height: 8px; margin: 4px 18px 14px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.rectify-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--emerald), var(--accent)); transition: width .6s ease; }

/* 覆盖条 */
.cp-cov { display: flex; align-items: center; justify-content: space-between; gap: 18px; overflow: hidden; border-radius: 12px; border: 1px solid var(--a25); background: linear-gradient(90deg, var(--hero1), var(--c2t) 50%, var(--hero2)); padding: 14px 18px; }
.cov-l { display: flex; align-items: center; gap: 12px; min-width: 0; }
.cov-ic { width: 40px; height: 40px; flex-shrink: 0; border-radius: 11px; border: 1px solid var(--a25); background: var(--a10); display: grid; place-items: center; font-size: 18px; color: var(--accent-t); }
.cov-t1 { font-size: 11px; letter-spacing: .14em; color: var(--accent-t); opacity: .85; }
.cov-t2 { margin-top: 4px; display: flex; align-items: center; flex-wrap: wrap; gap: 8px 10px; font-size: 12.5px; color: var(--sub); }
.cov-t2 b { font-size: 15px; color: var(--text); font-weight: 600; }
.cov-sep { width: 1px; height: 14px; background: var(--a25); }
.live { display: inline-flex; align-items: center; gap: 7px; border-radius: 999px; border: 1px solid var(--green-bd); background: var(--emerald-bg); padding: 4px 12px; font-size: 11.5px; color: var(--emerald-t); white-space: nowrap; flex-shrink: 0; }
.chain { display: inline-flex; align-items: center; flex-wrap: wrap; gap: 4px 2px; }
.chain-step { display: inline-flex; align-items: center; gap: 5px; color: var(--sub); white-space: nowrap; }
.chain-step b { font-size: 12px; color: var(--accent-t); font-variant-numeric: tabular-nums; font-weight: 700; }
.chain-step i { font-style: normal; color: var(--faint); margin: 0 2px; }

/* 经理：作战时间线 */
.cp-timeline { padding: 10px 18px 14px; }
.tl-row { display: grid; grid-template-columns: 58px 18px minmax(0,1fr) auto; gap: 8px; align-items: stretch; min-height: 54px; }
.tl-time { padding-top: 3px; font-size: 12px; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.tl-time small { display: block; color: var(--faint); font-size: 11px; margin-top: 2px; }
.tl-rail { position: relative; }
.tl-rail::before { content: ''; position: absolute; left: 8px; top: 4px; bottom: -6px; width: 1px; background: var(--line); }
.tl-row:last-child .tl-rail::before { bottom: 12px; }
.tl-dot { position: absolute; left: 4px; top: 5px; width: 9px; height: 9px; border-radius: 50%; background: var(--accent); box-shadow: 0 0 0 4px color-mix(in srgb, var(--accent) 14%, transparent); }
.tl-dot.warn { background: var(--rose); box-shadow: 0 0 0 4px var(--rose-bg); }
.tl-body { min-width: 0; padding: 1px 0 10px; }
.tl-title { display: flex; align-items: center; gap: 7px; min-width: 0; font-size: 13.5px; font-weight: 600; color: var(--text); }
.tl-title span { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.tl-meta { margin-top: 4px; font-size: 11.5px; color: var(--faint); }
.tl-act { align-self: center; }

/* 运营：内容流水线 */
.cp-pipe { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 10px; padding: 14px 18px 16px; }
.pipe-stage { min-width: 0; padding: 10px; border-radius: 10px; border: 1px solid var(--line-soft); background: linear-gradient(160deg, color-mix(in srgb, var(--c) 7%, var(--panel2)), var(--panel2)); cursor: pointer; transition: border-color .16s; }
.pipe-stage:hover { border-color: color-mix(in srgb, var(--c) 50%, transparent); }
.ps-head { display: flex; justify-content: space-between; align-items: center; font-size: 12.5px; color: var(--mut); }
.ps-head b { font-size: 22px; color: var(--text); font-variant-numeric: tabular-nums; }
.ps-track { height: 4px; margin: 7px 0; border-radius: 3px; background: var(--line); overflow: hidden; }
.ps-track i { display: block; height: 100%; background: var(--c); border-radius: 3px; }
.ps-items { display: flex; flex-direction: column; gap: 3px; }
.ps-item { font-size: 11.5px; color: var(--sub); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

/* 管理员：健康矩阵 */
.hgrid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 10px; padding: 14px 18px 16px; }
.hnode { position: relative; padding: 11px 12px; border-radius: 10px; border: 1px solid var(--line-soft); background: linear-gradient(160deg, color-mix(in srgb, var(--c) 8%, var(--panel2)), var(--panel2)); cursor: default; }
.hnode .n-k { display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--mut); }
.hnode .n-k i { width: 7px; height: 7px; border-radius: 50%; background: var(--c); box-shadow: 0 0 0 4px color-mix(in srgb, var(--c) 10%, transparent); }
.hnode .n-act { margin-left: auto; font-size: 10px; color: var(--accent-t); }
.hnode .n-v { margin-top: 7px; font-size: 19px; font-weight: 700; color: var(--text); font-variant-numeric: tabular-nums; }
.hnode .n-f { margin-top: 3px; font-size: 11.5px; color: var(--faint); }
.hnode.ok { --c: var(--emerald); }
.hnode.warn { --c: var(--gold); }
.hnode.bad { --c: var(--rose); }
.hnode.unknown { --c: var(--mut); }
.hnode[onclick], .hnode:hover { }

/* 平台底账 */
.platform-strip { display: flex; align-items: center; gap: 34px; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 14px 20px; overflow: hidden; }
.ps-title { font-size: 11px; letter-spacing: .14em; color: var(--accent-t); white-space: nowrap; flex-shrink: 0; }
.ps-item { display: flex; align-items: baseline; gap: 7px; white-space: nowrap; }
.ps-item b { font-size: 20px; color: var(--text); font-variant-numeric: tabular-nums; }
.ps-item span { font-size: 11.5px; color: var(--faint); }

/* 自检抽屉 */
.sc-sec { margin-top: 18px; }
.sc-h { font-size: 12px; font-weight: 700; color: var(--text); margin-bottom: 8px; display: flex; align-items: center; gap: 8px; }
.sc-badge { font-size: 10.5px; border-radius: 999px; padding: 1px 8px; background: var(--emerald-bg); color: var(--emerald-t); }
.sc-badge.bad { background: var(--rose-bg); color: var(--rose); }
.sc-row { display: flex; align-items: center; gap: 9px; padding: 8px 10px; border-radius: 8px; border: 1px solid var(--line-soft); background: var(--panel2); margin-bottom: 6px; cursor: pointer; font-size: 12.5px; }
.sc-row .sc-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--emerald); flex-shrink: 0; }
.sc-row.warn .sc-dot, .sc-row.bad .sc-dot { background: var(--gold); }
.sc-row.bad .sc-dot { background: var(--rose); }
.sc-row.unknown .sc-dot { background: var(--mut); }
.sc-row b { color: var(--text); font-weight: 600; }
.sc-row .sc-v { margin-left: auto; color: var(--accent-t); font-variant-numeric: tabular-nums; font-weight: 600; }
.sc-row em { font-style: normal; color: var(--faint); font-size: 11px; max-width: 150px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

@media (max-width: 1200px) {
  .kpi-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .hero-grid { grid-template-columns: 1fr; gap: 18px; }
  .hero-side { border-left: 0; padding-left: 0; border-top: 1px solid var(--a25); padding-top: 12px; }
  .hgrid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .cp-pipe { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
@media (max-width: 900px) {
  .cp-lists { grid-template-columns: 1fr; }
  .cp-cov { flex-direction: column; align-items: flex-start; }
  .quick-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 640px) {
  .kpi-grid { grid-template-columns: 1fr; }
  .hgrid { grid-template-columns: 1fr; }
  .cp-pipe { grid-template-columns: 1fr; }
}
</style>

<style>
.cp-drawer .el-drawer__body { padding: 0; }
.cp-drawer .cp-dw { padding: 26px 24px; color: var(--text); }
.cp-drawer .dw-eyebrow { font-size: 10px; letter-spacing: .18em; color: var(--accent-t); }
.cp-drawer .cp-dw h3 { margin: 10px 0 8px; font-size: 20px; line-height: 1.4; }
.cp-drawer .dw-value { font-size: 40px; font-weight: 800; line-height: 1; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.cp-drawer .dw-value small { font-size: 13px; margin-left: 4px; color: var(--mut); font-weight: 500; }
.cp-drawer .dw-delta { margin-top: 12px; display: inline-block; font-size: 11.5px; border-radius: 999px; padding: 3px 10px; border: 1px solid var(--a25); background: var(--a10); color: var(--accent-t); }
.cp-drawer .dw-foot { margin-top: 16px; font-size: 12.5px; line-height: 1.75; color: var(--sub); }
.cp-drawer .dw-go { margin-top: 24px; width: 100%; border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); padding: 10px 14px; border-radius: 9px; font-size: 13px; cursor: pointer; }
.cp-drawer .dw-go:hover { background: var(--a25); }
</style>