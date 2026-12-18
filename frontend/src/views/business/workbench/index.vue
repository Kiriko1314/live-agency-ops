<template>
  <div class="wb-page">
    <!-- 复核任务链：接收 → 系统审查 → 人工复核 → 整改上传 → 提交结论 -->
    <div class="wb-flow panel">
      <div class="flow-left">
        <div class="flow-title">复核任务链</div>
        <div class="flow-steps">
          <span v-for="(f, i) in flowSteps" :key="f.label" class="flow-step" :class="{ done: f.done, active: f.active }">
            <i>{{ f.done ? '✓' : i + 1 }}</i>{{ f.label }}
          </span>
        </div>
      </div>
      <div class="flow-right">
        <div class="flow-task" v-if="taskMeta">
          <b>任务 #{{ activeTask?.taskId || '待创建' }}</b>
          <span>素材 #{{ taskMeta.material.materialId }} · {{ taskMeta.type }} · {{ taskMeta.anchor }}</span>
          <em v-if="activeTask?.assigneeName">已接单 · {{ activeTask.assigneeName }}</em>
          <em v-else class="warn">待接单</em>
        </div>
        <div class="flow-task mut" v-else>从待复核队列接单，或在左侧直接选素材开始审查</div>
        <el-button size="small" type="primary" plain @click="openQueue">
          待复核任务 {{ pendingTasks.length }}
        </el-button>
        <el-button v-if="hasWorkflow" size="small" plain @click="goWorkflow">流程协同</el-button>
      </div>
    </div>

    <!-- 审查引擎：五路算法流水线 -->
    <div class="wb-engine panel">
      <div class="panel-head wb-engine-head">
        <div class="wb-engine-title">
          <span class="panel-title">审查引擎</span>
          <span class="panel-sub">段内为累计命中 / 定级数 · 点算法段查看审查留痕</span>
        </div>
        <div class="ai-switch">
          <span class="ai-dot" :class="aiDotClass"></span>
          <span class="ai-label">AI 辅助</span>
          <el-switch v-model="aiEnabled" size="small" :loading="aiProbing" @change="onAiToggle" />
          <span class="ai-model">{{ aiStatus?.model || 'DeepSeek' }}</span>
          <span class="ai-state" v-if="aiEnabled && aiStatus && !aiStatus.reachable">未连接 · 不影响规则审查</span>
        </div>
      </div>
      <algo-pipeline :trace="trace" @select="onStage" />
    </div>

    <!-- 左：审查输入 -->
    <div class="wb-left panel">
      <div class="panel-head">
        <span class="panel-title">审查输入</span>
        <span class="panel-sub">五级链路 · 规则预检 → 变体还原 → 相似检测 → 依据检索 → 加权定级</span>
      </div>

      <el-select v-model="materialId" placeholder="选择在库素材（或直接在下方粘贴文案）" clearable filterable class="wb-select" @change="onPickMaterial">
        <el-option v-for="(m, idx) in materials" :key="m.materialId" :label="`素材${idx + 1} · ${(m.content || '').slice(0, 22)}`" :value="m.materialId" />
      </el-select>

      <el-input v-model="text" type="textarea" :rows="7" placeholder="粘贴营销文案或直播话术，或从上方选择素材..." class="wb-text" />

      <div class="wb-actions">
        <el-button type="primary" :loading="busy" :disabled="!canStartReview" @click="runReview">
          {{ busy ? '审查中...' : (activeTask?.taskId && result ? (currentRound ? `当前 R${currentRound.roundNo} 已审查` : '当前轮已审查') : '开始审查') }}
        </el-button>
        <el-button class="wb-clear" :disabled="busy" @click="reset()">清空</el-button>
      </div>

      <!-- 五级链路 -->
      <div class="steps" :class="{ show: running || done }">
        <div v-for="(s, i) in steps" :key="s" class="step" :class="{ done: stepIndex > i, active: stepIndex === i }">
          <i class="step-dot">{{ stepIndex > i ? '✓' : i + 1 }}</i>{{ s }}
        </div>
      </div>

      <div class="demo-picks" v-if="demoPicks.length">
        <span class="dp-label">样例素材</span>
        <button v-for="d in demoPicks" :key="d.label" :title="d.hint" @click="pickDemo(d.idx)">{{ d.label }}</button>
        <span class="dp-tip">点一下填入，再点开始审查</span>
      </div>
    </div>

    <!-- 右：审查结果（纵向堆叠 + 锚点芯片） -->
    <div class="wb-right panel" :data-reveal="reveal" :data-scan="scanActive ? 1 : 0">
      <div class="panel-head">
        <span class="panel-title">审查结果</span>
        <span class="panel-sub" v-if="scanActive">正在逐字扫描 · 已捕获 {{ caps.length }} 处</span>
        <span class="panel-sub" v-else-if="pending">引擎计算中 · 正在定位证据</span>
        <span class="panel-sub" v-else>违规定位 · 逐级拆解 · 条款与相似证据</span>
      </div>

      <template v-if="result">
        <div class="round-bar" v-if="rounds.length">
          <span class="rb-title">审查轮次</span>
          <button
            v-for="r in rounds"
            :key="r.roundId"
            class="rb-chip"
            :class="{ active: r.roundId === activeTask?.currentRoundId, archive: r.status === '已归档', reject: r.status === '已驳回' }"
            @click="showRound(r)"
          >
            R{{ r.roundNo }} {{ r.source }}
            <b>{{ r.riskScore }}分</b>
            <em v-if="r.status === '已归档'">已归档</em>
            <em v-else-if="r.status === '已驳回'">已驳回</em>
          </button>
          <span class="rb-current" v-if="currentRound">当前：R{{ currentRound.roundNo }} {{ currentRound.source }}</span>
          <button class="mini-link rb-original" @click="reviewOriginal">再审原稿</button>
        </div>
        <div class="score-board" :class="{ 'is-scanning': pending }" :style="{ '--sc': pending ? 'var(--accent)' : levelColor }">
          <div class="score-scan" v-if="pending" aria-hidden="true">
            <span v-for="i in 5" :key="i" :style="{ '--i': i }"></span>
          </div>
          <div class="score-num" v-else :data-score="result.riskScore">{{ displayScore }}<small>分</small></div>
          <div class="score-level">{{ pending ? '证据定位中' : result.riskLevel + '风险' }}</div>
          <div class="score-meta">
            <template v-if="scanActive">SCAN {{ scanChars }}/{{ scanTotalChars }} · 捕获 {{ caps.length }} 处 · 引擎 {{ totalElapsed }}ms</template>
            <template v-else-if="pending">五路引擎计算中…</template>
            <template v-else>
              命中违禁词 {{ wordVioCount }} 项<template v-if="violations.length > wordVioCount"> · 近重复 {{ violations.length - wordVioCount }} 项</template>
              · 总耗时 {{ totalElapsed }}ms
              <span class="skip-note" v-if="skipReason">· {{ skipNoteText }} <button class="mini-link" @click="replayScan">重播</button></span>
              <span class="skip-note" v-else>· 可视化 {{ (scanElapsed / 1000).toFixed(1) }}s <button class="mini-link" @click="replayScan">重播扫描</button></span>
            </template>
          </div>
        </div>

        <div class="anchors" :class="{ idle: reveal < 6 }">
          <button v-for="a in anchorList" :key="a.id" class="anchor" @click="jumpTo(a.id)">{{ a.label }}</button>
        </div>

        <section id="sec-map" class="exp-sec">
          <div class="sec-head">
            <span class="t">命中地图<em class="scan-badge" v-if="scanActive"><i></i>SCANNING</em></span>
            <span class="s" v-if="scanActive">光刃逐字扫描 · 命中实时捕获</span>
            <span class="s" v-else>原文按严重级着色 · 点高亮或表格行双向定位</span>
          </div>
          <div class="hit-text" :class="{ empty: !expHits.length, scanning: scanActive }" :data-scan="scanActive ? 1 : 0" ref="hitTextEl">
            <div class="scan-inner" ref="scanInnerEl">
              <span class="scan-content" ref="scanContentEl">
                <template v-for="(seg, i) in segments" :key="i">
                  <span
                    v-if="seg.hit"
                    class="hit"
                    :class="{ lit: isLit(seg), flash: activeHi === seg.hit.word }"
                    :data-sev="seg.hit.severity"
                    :data-hi="seg.hit.word"
                    :data-scan-key="seg.key"
                    :title="`${seg.hit.pack} · ${seg.hit.rule} · ${seg.hit.severity}风险 · ${seg.hit.source}`"
                    @click="focusHit(seg.hit)"
                  >{{ seg.text }}</span>
                  <span v-else>{{ seg.text }}</span>
                </template>
              </span>
              <div class="scan-layer" v-if="scanActive">
                <div class="scan-trail" ref="scanTrailEl"></div>
                <div class="scan-head" ref="scanHeadEl"></div>
              </div>
            </div>
          </div>
          <div v-if="!expHits.length && !scanActive" class="pass">{{ mapPassText }}</div>

          <div class="cap-rail" :class="{ live: scanActive }" v-if="scanActive || reveal < 2" ref="railEl" :data-caps="caps.length">
            <div class="cap-head">
              <span class="cap-title"><i></i>实时捕获</span>
              <span class="cap-count">{{ caps.length }}<em>/{{ scanHits.length }}</em></span>
              <span class="cap-bar"><i :style="{ width: scanPct + '%' }"></i></span>
              <button v-if="scanActive" class="cap-skip" @click="skipScan">跳过扫描</button>
            </div>
            <div class="cap-list" v-if="caps.length">
              <div class="cap-item" v-for="(c, ci) in caps" :key="c.key" :data-sev="c.severity">
                <span class="ci-no">{{ String(ci + 1).padStart(2, '0') }}</span>
                <b>{{ c.word }}</b>
                <span class="ci-rule">{{ hitLabel(c) }}</span>
                <em>{{ c.source }}</em>
              </div>
            </div>
            <div class="cap-empty" v-else>光刃推进中，等待第一个命中…</div>
          </div>

          <div class="scan-log" v-if="scanActive || scanElapsed > 0 || skipReason" :data-chars="scanChars">
            <span class="sl-tag">{{ scanActive ? 'SCANNING' : skipReason ? 'SCAN SKIP' : 'SCAN DONE' }}</span>
            <span>{{ scanChars }}/{{ scanTotalChars }} 字</span>
            <span>捕获 {{ scanActive ? caps.length : scanHits.length }}</span>
            <span v-if="variantRows.length">变体归一 {{ variantRows.length }}</span>
            <span>引擎 {{ totalElapsed }}ms</span>
            <span v-if="scanActive" class="sl-cursor">▍</span>
          </div>

          <div class="assembly-hint" v-if="scanActive">
            <div class="ah-row" v-for="s in ['定级评分', '四路拆解', '法条依据', '相似证据']" :key="s">
              <i></i><span>{{ s }}</span><span class="ah-bar"></span>
            </div>
          </div>

          <div class="hit-legend" v-if="reveal >= 2">
            <span><i class="sev-h"></i>高 {{ sevCount['高'] }}</span>
            <span><i class="sev-m"></i>中 {{ sevCount['中'] }}</span>
            <span><i class="sev-l"></i>低 {{ sevCount['低'] }}</span>
            <span class="hl-total">共 {{ expHits.length }} 处</span>
          </div>

          <div class="variant-box" v-if="variantRows.length && reveal >= 2">
            <div class="vb-head">变体还原链 <span>规避写法 → 还原标准形式 → 命中规则</span></div>
            <div class="vb-row" v-for="(h, i) in variantRows" :key="i">
              <b>{{ (h.variants && h.variants[0]) || h.raw }}</b>
              <i>→</i>
              <span>{{ h.word }}</span>
              <em>命中「{{ h.rule }}」</em>
            </div>
            <div class="vb-try">
              <el-input v-model="tryText" size="small" placeholder="输入变体试一下，如 加薇 / 根冶 / 加Ⅴ" clearable />
              <div class="vb-out" v-if="tryText">
                <template v-if="tryHits.length">
                  <span v-for="m in tryHits" :key="m.from" class="vb-chip">{{ m.from }} → {{ m.to }}</span>
                  <span class="vb-norm">还原后：{{ tryNormalized }}</span>
                </template>
                <span v-else class="vb-norm">未命中变体映射 · {{ tryNormalized }}</span>
              </div>
              <div class="vb-examples">
                <button v-for="ex in ['加薇', '根冶', '加Ⅴ', '伉癌']" :key="ex" @click="tryText = ex">{{ ex }}</button>
              </div>
            </div>
          </div>
        </section>
      </template>

      <div v-else class="empty-hint">
        <p>在左侧选择素材或粘贴文案，点击「开始审查」。</p>
        <p class="mut">样例素材：#3 医疗违禁词 + 谐音变体 · #5 洗稿重复 · #6 全角符号变体</p>
      </div>
    </div>

    <!-- 全宽：证据链与处置 -->
    <div class="wb-evidence panel" v-if="result && reveal >= 2" :data-reveal="reveal">
      <div class="panel-head">
        <span class="panel-title">证据链与处置</span>
        <span class="panel-sub">命中明细 · 定级拆解 · 法条依据 · 相似证据 · 引擎留痕</span>
      </div>
      <div class="ev-grid">

        <section id="sec-list" class="exp-sec reveal-in" v-if="reveal >= 2">
          <div class="sec-head"><span class="t">命中明细</span><span class="s">点一行定位到原文高亮 · 逐条做人工判定</span></div>
          <div class="human-bar" v-if="violations.length">
            <span class="hb-label">人工判定</span>
            <b class="hb-ok">确认 {{ confirmedCount }}</b>
            <b class="hb-bad">误报 {{ falseCount }}</b>
            <span class="hb-wait">待判 {{ undecidedCount }}</span>
            <button class="mini-link" @click="setAllDecisions('确认')">全部确认</button>
            <button class="mini-link" @click="setAllDecisions('误报')">全部误报</button>
            <button class="mini-link" @click="setAllDecisions('待确认')">重置</button>
          </div>
          <el-table :data="violations" size="small" class="vio-table" v-loading="loadingVio" @row-click="locateRow">
            <el-table-column prop="snippet" label="命中片段" min-width="140" show-overflow-tooltip />
            <el-table-column label="命中规则" min-width="170" show-overflow-tooltip>
              <template #default="{ row }"><span class="rule-cell">{{ ruleOf(row) }}</span></template>
            </el-table-column>
            <el-table-column prop="type" label="算法来源" width="100">
              <template #default="{ row }">
                <el-tag size="small" :color="algoColor(row.type)" effect="dark">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="severity" label="严重级" width="90">
              <template #default="{ row }">
                <span :style="{ color: sevColor(row.severity), fontWeight: 600 }">{{ row.severity }}</span>
              </template>
            </el-table-column>
            <el-table-column label="人工判定" width="138" align="center">
              <template #default="{ row }">
                <div class="judge" @click.stop>
                  <button :class="{ on: decisionOf(row) === '确认' }" @click="setDecision(row, '确认')">确认</button>
                  <button :class="{ on: decisionOf(row) === '误报' }" @click="setDecision(row, '误报')">误报</button>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <div v-if="!loadingVio && wordVioCount === 0" class="no-hit">
            <template v-if="violations.length === 0">
              <b>未命中已启用规则。</b>已完成五级链路检查（规则预检 / 变体还原 / 相似检测 / 依据检索 / 加权定级），该文本可按低风险使用。
            </template>
            <template v-else>
              <b>未命中违禁词。</b>但检测到与历史素材近重复（见对照），建议改写后再复查。
            </template>
          </div>
        </section>

        <section id="sec-score" class="exp-sec reveal-in" v-if="scoreParts.length && reveal >= 3">
          <div class="sec-head"><span class="t">定级拆解</span><span class="s">四路贡献 × 严重级倍率，合计即风险分</span></div>
          <div class="score-parts">
            <div v-for="p in scoreParts" :key="p.algo" class="sp-row">
              <span class="sp-name">{{ p.name }}</span>
              <div class="sp-track"><i :style="{ width: partPct(p) + '%', background: algoSolid(p.algo) }"></i></div>
              <b class="sp-val">+{{ p.value }}</b>
              <span class="sp-detail">{{ p.detail }}</span>
            </div>
          </div>
          <div class="sp-foot">
            严重级倍率 <b>×{{ sevMultiplier }}</b> · 加权合计 <b>{{ result.riskScore }}</b> 分<template v-if="rawTotal > result.riskScore">（原始 {{ rawTotal }}，封顶 100）</template> · 同步画像扣分 <b>{{ profileDelta }}</b>
          </div>
        </section>

        <section id="sec-law" class="exp-sec reveal-in" v-if="expClauses.length && reveal >= 4">
          <div class="sec-head"><span class="t">法条依据</span><span class="s">概念命中 + 词面相关加权 · 点卡片看全文</span></div>
          <div class="law-grid">
            <div class="clause" v-for="c in expClauses" :key="c.clauseId" @click="openClause(c)">
              <div class="cl-head">
                <b>{{ c.lawName }}</b>
                <i>{{ c.articleNo }}</i>
                <span class="cl-match">{{ c.match }}%</span>
              </div>
              <p class="cl-text">{{ c.fullText }}</p>
              <div class="cl-foot">
                <span class="cl-words"><em v-for="w in (c.words || []).slice(0, 4)" :key="w">「{{ w }}」</em></span>
                <span class="cl-case" v-if="c.case">{{ c.case.authority }}</span>
              </div>
              <div class="cl-bar"><i :style="{ width: c.match + '%' }"></i></div>
            </div>
          </div>
        </section>

        <section id="sec-sim" class="exp-sec reveal-in" v-if="expSimilar && reveal >= 5">
          <div class="sec-head"><span class="t">洗稿对照</span><span class="s">相似度 {{ expSimilar.similarity }}% · 汉明距离 {{ expSimilar.hamming }}</span></div>
          <div class="sim-grid">
            <div class="sim-col">
              <div class="sim-h">本次文本</div>
              <p><span v-for="(s, i) in simDiff.cur" :key="i" :class="s.same ? 'same' : 'diff'">{{ s.text }}</span></p>
            </div>
            <div class="sim-col">
              <div class="sim-h">历史素材 #{{ expSimilar.materialId }} · {{ expSimilar.type }}</div>
              <p><span v-for="(s, i) in simDiff.old" :key="i" :class="s.same ? 'same' : 'diff'">{{ s.text }}</span></p>
            </div>
          </div>
        </section>

        <section id="sec-fix" class="exp-sec reveal-in" v-if="reveal >= 5">
          <div class="sec-head">
            <span class="t">整改建议与对比<em class="fix-badge">{{ fixSource === 'ai' ? 'AI 建议稿 · 可编辑' : '规则生成 · 可编辑' }}</em>
              <em class="fix-gate" v-if="fixGenerating">生成并预览中…</em>
              <em class="fix-gate" :class="fixPassed ? 'ok' : 'bad'" v-else-if="fixReview">预览：{{ fixReview.riskScore }} 分 · {{ fixReview.riskLevel }}风险</em>
              <em class="fix-gate bad" v-else-if="fixPlans.length">预览未通过</em>
              <button v-if="aiPolishResult?.pass" class="mini-link fix-src" @click="fixSource === 'ai' ? useRuleFix() : useAiFix()">{{ fixSource === 'ai' ? '用规则模板稿' : '用 AI 建议稿' }}</button>
            </span>
            <span class="s">改完点提交整改稿复审，开启新一轮完整审查</span>
          </div>

          <div class="fix-loading" v-if="fixGenerating"><i></i>正在生成建议稿并逐轮预览…</div>

          <div class="fix-plans" v-if="!fixGenerating && fixPlans.length">
            <div class="fix-plan" v-for="(plan, i) in fixPlans" :key="i" :data-sev="plan.severity">
              <span class="fp-sev">{{ plan.severity }}</span>
              <div class="fp-body">
                <div class="fp-head">
                  <b>{{ plan.category }}</b>
                  <span class="fp-action">{{ plan.action }}</span>
                  <span class="fp-round" v-if="plan.round">R{{ plan.round }}</span>
                  <span class="fp-clause" v-if="plan.clause">依据 · {{ plan.clause }}</span>
                </div>
                <div class="fp-change" v-if="plan.from || plan.to">
                  <span class="fp-old" v-if="plan.from">{{ plan.from }}</span>
                  <i v-if="plan.from && plan.to">→</i>
                  <span class="fp-new" v-if="plan.to">{{ plan.to }}</span>
                </div>
                <div class="fp-reason">{{ plan.reason }}</div>
              </div>
            </div>
          </div>
          <div class="fix-empty" v-else-if="!fixGenerating">
            <b>未发现需要整改的表述。</b>该文本可按当前结论使用。
          </div>

          <template v-if="fixPlans.length && !fixGenerating">
            <div class="fix-cols">
              <div class="fix-col old">
                <div class="fix-col-h">原版语句<span>删除项标红</span></div>
                <p><span v-for="(s, i) in fixDiff.old" :key="i" :class="s.same ? 'same' : 'diff'">{{ s.text }}</span></p>
              </div>
              <div class="fix-col new">
                <div class="fix-col-h">整改建议稿<span>新增项标绿</span></div>
                <p><span v-for="(s, i) in fixDiff.cur" :key="i" :class="s.same ? 'same' : 'diff'">{{ s.text }}</span></p>
              </div>
            </div>
            <div class="fix-edit">
              <div class="fe-head"><span>{{ fixReview && !fixPassed ? '未通过草稿（请人工改写）' : '建议稿（可编辑）' }}</span><button class="mini-link" @click="restoreFix">恢复建议稿</button></div>
              <el-input v-model="fixText" type="textarea" :rows="4" class="fix-textarea" placeholder="在建议稿基础上继续修改..." />
              <div class="fix-actions">
                <el-button type="primary" size="small" :loading="revisionSubmitting" :disabled="!fixText.trim() || revisionSubmitting" @click="submitRevision">提交整改稿复审</el-button>
                <el-button size="small" :loading="fixLoading" :disabled="!fixText.trim() || fixLoading" @click="runFixReview">快速预览</el-button>
                <span class="fix-hint">提交后生成 R{{ rounds.length + 1 }} 轮完整证据，确认/误报切换到新轮；预览不改变归档依据</span>
              </div>
              <div class="fix-rounds" v-if="fixRounds.length">
                <span class="fr-chip" v-for="r in fixRounds" :key="r.round" :class="{ ok: r.count === 0 }">R{{ r.round }} {{ r.score }}分 / {{ r.count }}处</span>
              </div>
              <div class="fix-result" v-if="fixReview" :class="{ stale: fixStale }" :style="{ '--fsc': fixLevelColor }">
                <span class="fr-label">预览</span>
                <b class="fr-score">{{ fixReview.riskScore }} 分 · {{ fixReview.riskLevel }}风险</b>
                <span class="fr-note" v-if="fixResidualWords.length">预览仍有 {{ fixResidualWords.length }} 处词级命中：{{ fixResidualWords.join('、') }}</span>
                <span class="fr-note ok" v-else-if="fixPassed && fixReview.violationCount === 0">预览无新命中，可提交新一轮复审</span>
                <span class="fr-note ok" v-else-if="fixPassed">预览低风险；近重复为提示项</span>
                <span class="fr-note warn" v-else>预览仍有近重复/其他风险，建议继续修改</span>
                <span class="fr-stale" v-if="fixStale">文本已修改，请重新预览或直接提交复审</span>
              </div>
            </div>
          </template>
        </section>

        <section id="sec-handle" class="exp-sec reveal-in" v-if="reveal >= 5">
          <div class="sec-head">
            <span class="t">复核处置<em class="handle-badge" v-if="activeTask?.taskId">任务 #{{ activeTask.taskId }}</em></span>
            <span class="s">人工判定 + 整改稿/附件 + 结论提交 · 提交后任务出队并留痕</span>
          </div>

          <div class="handle-done" v-if="reviewDone" :class="reviewDone.conclusion === '通过' ? 'ok' : 'bad'">
            <div class="hd-main">
              <b>{{ reviewDone.conclusion === '通过' ? '已通过归档' : '已驳回整改' }}</b>
              <span>素材 #{{ reviewDone.task?.materialId || activeTask?.materialId }} · 任务 #{{ reviewDone.taskId }}<template v-if="currentRound"> · R{{ currentRound.roundNo }} {{ currentRound.source }}</template> · {{ reviewDone.materialStatus }}</span>
            </div>
            <p v-if="reviewDone.conclusion === '通过'">
              {{ reviewDone.revised ? '整改稿已写入素材并升版本，' : '沿用原稿，' }}
              确认 {{ reviewDone.confirmed }} 项 / 误报 {{ reviewDone.falsePositive }} 项。整改项已同步销项。
            </p>
            <p v-else>
              已生成 {{ reviewDone.rectifyCreated }} 个整改任务，等待主播/运营修改后重新送审；复核意见：{{ reviewComment || '—' }}
            </p>
            <span class="hd-time">{{ formatTime(reviewDone.reviewedAt) }}</span>
          </div>

          <template v-else>
            <div class="handle-meta" v-if="taskMeta">
              <span>来源：{{ taskMeta.anchor }} · {{ taskMeta.type }} · 素材 #{{ taskMeta.material.materialId }}</span>
              <span v-if="activeTask?.assigneeName">接单：{{ activeTask.assigneeName }}</span>
              <span v-if="currentRound">当前轮：<b>R{{ currentRound.roundNo }} {{ currentRound.source }}</b></span>
              <span v-if="activeTask?.riskScore != null">系统分：<b>{{ activeTask.riskScore }}</b></span>
            </div>

            <div class="handle-grid">
              <div class="handle-card">
                <div class="hc-head">① 人工判定 <em>{{ confirmedCount }} 确认 / {{ falseCount }} 误报 / {{ undecidedCount }} 待判</em></div>
                <div class="hc-sub">在上方「命中明细」逐条点确认或误报；全部处理完才能通过归档。</div>
                <div class="hc-actions">
                  <button class="mini-link" @click="setAllDecisions('确认')">全部确认</button>
                  <button class="mini-link" @click="setAllDecisions('误报')">全部误报</button>
                  <button class="mini-link" @click="setAllDecisions('待确认')">重置</button>
                </div>
              </div>

              <div class="handle-card">
                <div class="hc-head">② 当前轮正文与附件 <em>{{ attachments.length }} 个附件</em></div>
                <div class="hc-current" v-if="currentRound">
                  当前审查对象 · R{{ currentRound.roundNo }} {{ currentRound.source }}
                  <b>{{ result?.riskScore }} 分</b>
                </div>
                <div class="hc-draft" v-if="reviewText">{{ reviewText }}</div>
                <div class="hc-sub">下一轮整改稿在上方「整改建议与对比」中编辑；提交复审后，本卡片与证据链一起切到新轮。</div>
                <div class="hc-actions">
                  <button class="mini-link" @click="jumpTo('sec-fix')">编辑下一轮整改稿</button>
                  <el-button size="small" type="primary" plain :loading="revisionSubmitting" :disabled="!fixText.trim() || revisionSubmitting" @click="submitRevision">提交整改稿复审</el-button>
                  <el-upload
                    class="handle-upload"
                    :action="uploadAction"
                    :headers="uploadHeaders"
                    :show-file-list="false"
                    :before-upload="beforeAttachment"
                    :on-success="onAttachmentSuccess"
                    :on-error="onAttachmentError"
                    :disabled="!activeTask?.taskId || attachmentUploading"
                    accept=".doc,.docx,.pdf,.txt,.png,.jpg,.jpeg,.webp"
                  >
                    <el-button size="small" plain :loading="attachmentUploading" :disabled="!activeTask?.taskId">上传附件</el-button>
                  </el-upload>
                  <span class="hc-tip">Word/PDF/截图，单个 ≤5MB</span>
                </div>
                <div class="attach-list" v-if="attachments.length">
                  <div class="attach-item" v-for="(a, i) in attachments" :key="a.url">
                    <a :href="fileHref(a.url)" target="_blank">{{ a.name }}</a>
                    <span>{{ formatSize(a.size) }}</span>
                    <button class="mini-link" @click="removeAttachment(i)">删除</button>
                  </div>
                </div>
              </div>

              <div class="handle-card">
                <div class="hc-head">③ 复核意见</div>
                <el-input
                  v-model="reviewComment"
                  type="textarea"
                  :rows="4"
                  class="handle-comment"
                  placeholder="通过可选填；驳回必填，写清问题与整改要求…"
                />
                <div class="hc-sub">驳回会自动生成整改任务并退回主播/运营；通过则素材归档、整改项销项。</div>
              </div>
            </div>

            <div class="handle-bar">
              <el-button size="small" :loading="draftSaving" :disabled="!activeTask?.taskId || submitting" @click="saveDraft()">保存附件/判定</el-button>
              <el-button size="small" :loading="fixLoading" :disabled="!fixText.trim() || submitting" @click="runFixReview">快速预览</el-button>
              <span class="handle-gate" :class="{ ok: canPass }">{{ canPass ? '当前轮可归档' : '当前轮未满足归档条件' }}</span>
              <div class="handle-spacer"></div>
              <el-button type="danger" plain :disabled="!activeTask?.taskId || !reviewComment.trim() || submitting" @click="submitReview('驳回')">驳回整改</el-button>
              <el-button type="success" :disabled="!canPass || submitting" :loading="submitting" @click="submitReview('通过')">通过归档</el-button>
            </div>

            <div class="handle-tip" v-if="!canPass">
              <span v-if="!activeTask?.taskId">先接单或点「开始审查」，拿到任务号后才能提交结论。</span>
              <span v-else-if="undecidedCount">还有 {{ undecidedCount }} 项命中未判定，先逐条选择「确认/误报」。</span>
              <span v-else-if="confirmedCount">当前轮还有 {{ confirmedCount }} 项确认违规，继续改稿提交复审，或驳回整改。</span>
              <span v-else-if="!allDecided">请先完成全部人工判定。</span>
            </div>

            </template>

          <div class="handle-timeline" v-if="actionLog.length">
            <div class="tl-title">任务时间线</div>
            <div class="tl-item" v-for="a in actionLog" :key="a.actionId">
              <i></i><b>{{ a.action }}</b><span>{{ a.detail }}</span><em>{{ formatTime(a.createdAt) }}</em>
            </div>
          </div>
        </section>

        <section id="sec-ai" class="exp-sec reveal-in" v-if="aiEnabled && (aiLoading || aiResult || aiError || aiPolishLoading || aiPolishResult || aiPolishError)">
          <div class="sec-head">
            <span class="t">AI 语义复查<em class="ai-badge">DeepSeek · 辅助</em></span>
            <span class="s">不改变规则结论 · 命中需人工确认</span>
          </div>

          <div class="ai-loading" v-if="aiLoading"><i></i>AI 正在联网复查…</div>
          <div class="ai-error" v-if="aiError">
            <span>{{ aiError }}</span>
            <button class="mini-link" @click="retryAi">重试</button>
          </div>

          <template v-if="aiResult">
            <div class="ai-hits" v-if="aiResult.hits.length">
              <div class="ai-hit" v-for="(h, i) in aiResult.hits" :key="i" :data-sev="h.severity"
                   :class="{ accepted: aiAccepted.includes(aiHitKey(h)) }">
                <span class="ai-sev">{{ h.severity }}</span>
                <div class="ai-body">
                  <div class="ai-head">
                    <b>{{ h.category }}</b>
                    <span class="ai-word">「{{ h.word }}」</span>
                    <span class="ai-conf">置信 {{ Math.round((h.confidence || 0) * 100) }}%</span>
                  </div>
                  <div class="ai-reason">{{ h.reason }}</div>
                  <button class="mini-link" @click="toggleAiAccept(h)">{{ aiAccepted.includes(aiHitKey(h)) ? '已采纳为整改依据' : '采纳为整改依据' }}</button>
                </div>
              </div>
            </div>
            <div class="ai-empty" v-else>规则引擎已覆盖主要风险，AI 未发现新的语义命中。</div>

            <div class="ai-sim" v-if="aiResult.similarity">
              <b>AI 语义查重</b>：{{ aiResult.similarity.level }}风险 · {{ aiResult.similarity.reason }}
              <span>硬查重以 SimHash 结论为准</span>
            </div>
            <div class="ai-note" v-if="aiResult.note">{{ aiResult.note }}</div>

            <div class="ai-polish" v-if="fixText">
              <el-radio-group size="small" :model-value="aiStyle" @change="setAiStyle">
                <el-radio-button v-for="s in AI_STYLES" :key="s.key" :value="s.key">{{ s.label }}</el-radio-button>
              </el-radio-group>
              <el-button size="small" plain :loading="aiPolishLoading" @click="runAiFixDraft(false)">AI 重新生成建议稿</el-button>
              <span class="ai-hint">AI {{ aiScopeLabel }} · {{ aiStyleLabel }}，生成后仍过引擎复审</span>
            </div>
            <div class="ai-polish-error" v-if="aiPolishError">{{ aiPolishError }}</div>
            <div class="ai-polish-result" v-if="aiPolishResult">
              <div class="apr-head">
                AI 建议稿 · 复审
                <b :class="{ ok: aiPolishResult.pass }">{{ aiPolishResult.review.riskScore }} 分 · {{ aiPolishResult.review.riskLevel }}风险</b>
              </div>
              <p>{{ aiPolishResult.text }}</p>
              <div class="apr-actions">
                <el-button v-if="aiPolishResult.pass && fixSource !== 'ai'" size="small" type="primary" @click="adoptAiPolish">采用此稿</el-button>
                <span v-else-if="aiPolishResult.pass" class="ai-hint">已{{ aiPolishResult.auto ? '自动' : '' }}采用 · 可在上方切回规则模板稿</span>
                <span v-else class="apr-fail">AI 建议稿未通过，保留规则模板稿</span>
              </div>
            </div>
          </template>
        </section>

        <section id="sec-trace" class="exp-sec reveal-in" v-if="reveal >= 3">
          <div class="sec-head"><span class="t">引擎留痕</span><span class="s">五路真实耗时与输出摘要</span></div>
          <div class="trace-list">
            <div v-for="t in traces" :key="t.traceId" class="trace-item">
              <span class="trace-step">{{ t.step }}</span>
              <span class="trace-out">{{ t.outputDigest }}</span>
              <span class="trace-ms">{{ t.elapsedMs }}ms</span>
            </div>
          </div>
        </section>

        <div class="report-bar reveal-in" v-if="reveal >= 6">
          <span class="report-tip">报告含审查结论、命中明细、算法链路、依据条款与整改要求</span>
          <el-button type="primary" @click="exportReport">导出合规报告</el-button>
        </div>
      </div>
    </div>

    <el-drawer v-model="law.visible" :with-header="false" size="420px" class="wb-law-drawer" append-to-body>
      <div class="law-dw">
        <div class="law-kind">法条依据</div>
        <h3>{{ law.lawName }} <small>{{ law.articleNo }}</small></h3>
        <div class="law-cat" v-if="law.category">适用类别 · {{ law.category }}</div>
        <p class="law-full">{{ law.fullText }}</p>
        <div class="law-words" v-if="law.words.length">触发命中：<em v-for="w in law.words" :key="w">「{{ w }}」</em></div>
        <div class="law-case" v-if="law.caseItem">
          <div class="lc-h">同类处罚案例</div>
          <p>{{ law.caseItem.summary }}</p>
          <div class="lc-meta">{{ law.caseItem.authority }} · {{ law.caseItem.docNo }}</div>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="roundView.visible" :with-header="false" size="460px" append-to-body class="wb-round-drawer">
      <div class="round-dw" v-if="roundView.round">
        <div class="rd-kind">审查轮次</div>
        <h3>R{{ roundView.round.roundNo }} · {{ roundView.round.source }} <small>{{ roundView.round.status }}</small></h3>
        <div class="rd-meta">
          <span>{{ roundView.round.riskScore }} 分 · {{ roundView.round.riskLevel }}风险</span>
          <span>{{ roundView.round.violationCount }} 处命中</span>
          <span>{{ formatTime(roundView.round.createdAt) }}</span>
        </div>
        <p class="rd-content">{{ roundView.round.content }}</p>
        <div class="rd-tip">历史轮次只读；当前轮在右侧证据链中可继续判定、复审或归档。</div>
      </div>
    </el-drawer>

    <el-drawer v-model="queueVisible" title="待复核任务" size="560px" append-to-body class="wb-queue-drawer">
      <div class="queue-head">
        <span>共 {{ pendingTasks.length }} 项待复核</span>
        <button class="mini-link" @click="loadTasks">刷新</button>
      </div>
      <div class="queue-tip">接单后任务锁定到本人；系统审查 → 人工判定 → 整改上传 → 提交归档。</div>
      <div v-if="queueLoading" class="queue-empty">正在加载…</div>
      <div v-else-if="!pendingTasks.length" class="queue-empty">暂无待复核任务。运营在素材页「自检 → 送审」后会进入这里。</div>
      <div v-else class="queue-list">
        <div class="queue-card" v-for="t in pendingTasks" :key="t.taskId" :class="{ mine: t.assigneeId === userStore.userId }">
          <div class="qc-top">
            <b>任务 #{{ t.taskId }}</b>
            <span class="qc-risk" :class="riskCls(t.riskScore)">{{ t.riskScore ? t.riskScore + ' 分' : '待系统审查' }}</span>
            <em v-if="t.assigneeName" class="qc-assignee">{{ t.assigneeName }}</em>
            <em v-else class="qc-assignee wait">待接单</em>
          </div>
          <div class="qc-content">{{ materialOf(t.materialId)?.content || '（素材内容不可用）' }}</div>
          <div class="qc-meta">
            <span>{{ materialOf(t.materialId)?.type || '话术' }} · 主播 {{ anchorName(materialOf(t.materialId)?.ownerId) }}</span>
            <span>{{ formatTime(t.createdAt) }}</span>
          </div>
          <div class="qc-foot">
            <span class="qc-status" :class="{ done: t.riskScore > 0 }">{{ t.riskScore > 0 ? '系统已审，待人工复核' : '待系统审查' }}</span>
            <el-button size="small" type="primary" plain @click="openTask(t)">
              {{ t.assigneeId === userStore.userId ? '继续复核' : '接单并复核' }}
            </el-button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch, nextTick, reactive } from 'vue';
import request, { globalHeaders } from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { useUserStore } from '@/store/modules/user';
import { useRouter } from 'vue-router';
import AlgoPipeline from '@/views/business/components/viz/AlgoPipeline.vue';
import { buildComplianceReport } from '@/utils/complianceReport';
import { safePush, canOpen } from '@/utils/navigation';
import { useScanReveal, playedRecently, markPlayed, type ScanHit } from './useScanReveal';

const userStore = useUserStore();
const router = useRouter();
const trace = ref<{ name: string; count: number }[] | null>(null);

const materials = ref<any[]>([]);
const anchors = ref<any[]>([]);
const materialId = ref<number | null>(null);
const text = ref('');
/* ===== 复核任务链 ===== */
const pendingTasks = ref<any[]>([]);
const queueVisible = ref(false);
const queueLoading = ref(false);
const activeTask = ref<any>(null);
const humanDecisions = ref<Record<string, string>>({});
const reviewComment = ref('');
const attachments = ref<any[]>([]);
const rounds = ref<any[]>([]);
const roundView = reactive({ visible: false, round: null as any });
const revisionSubmitting = ref(false);
const attachmentUploading = ref(false);
const draftSaving = ref(false);
const submitting = ref(false);
const reviewDone = ref<any>(null);
const actionLog = ref<any[]>([]);
const fileBase = import.meta.env.VITE_APP_BASE_API || '';
const uploadAction = fileBase + '/business/reviewTask/upload';
const uploadHeaders = globalHeaders();
const running = ref(false);
const done = ref(false);
const stepIndex = ref(0);
const result = ref<any>(null);
const violations = ref<any[]>([]);
const traces = ref<any[]>([]);
const loadingVio = ref(false);
const wordVioCount = computed(() => violations.value.filter((v) => v.type !== 'SimHash').length);
const simVioCount = computed(() => violations.value.filter((v) => v.type === 'SimHash').length);
const mapPassText = computed(() => simVioCount.value > 0
  ? `未命中违禁词 — 检出 ${simVioCount.value} 项近重复，见下方对照`
  : '全文通过 — 未命中已启用规则');
const reviewedText = ref('');
const reviewedMaterial = ref<any>(null);

/* ===== 复核任务链 / 人工判定 / 处置 ===== */
const anchorMap = computed(() => Object.fromEntries(anchors.value.map((a: any) => [a.anchorId, a.name])));
function anchorName(id: any) {
  return anchorMap.value[id] || (id ? `主播#${id}` : '未指定主播');
}
function materialOf(id: any) {
  return materials.value.find((m: any) => m.materialId === id) || null;
}
const taskMeta = computed(() => {
  const mid = activeTask.value?.materialId ?? materialId.value;
  const m = materialOf(mid);
  if (!m) return null;
  return { material: m, type: m.type || '话术', anchor: anchorName(m.ownerId) };
});
function decisionOf(row: any) {
  return humanDecisions.value[String(row.violationId)] || row.humanResult || '待确认';
}
const confirmedCount = computed(() => violations.value.filter((v: any) => decisionOf(v) === '确认').length);
const falseCount = computed(() => violations.value.filter((v: any) => decisionOf(v) === '误报').length);
const undecidedCount = computed(() => violations.value.filter((v: any) => decisionOf(v) === '待确认').length);
const allDecided = computed(() => violations.value.length === 0 || undecidedCount.value === 0);
const currentRound = computed(() => rounds.value.find((r: any) => r.roundId === activeTask.value?.currentRoundId)
  || rounds.value[rounds.value.length - 1] || null);
const canPass = computed(() => !!activeTask.value?.taskId && !!result.value && allDecided.value
  && confirmedCount.value === 0 && !submitting.value && !reviewDone.value);
const canStartReview = computed(() => !!text.value.trim() && !busy.value
  && !(activeTask.value?.taskId && result.value));
const flowSteps = computed(() => {
  const received = !!activeTask.value?.taskId;
  const system = !!result.value;
  const human = system && allDecided.value;
  const rectified = system && (rounds.value.length > 1 || attachments.value.length > 0
    || (confirmedCount.value === 0 && allDecided.value));
  const closed = !!reviewDone.value;
  const done = [received, system, human, rectified, closed];
  const current = done.findIndex((x) => !x);
  return [
    { label: '接收', done: done[0], active: current === 0 },
    { label: '系统审查', done: done[1], active: current === 1 },
    { label: '人工复核', done: done[2], active: current === 2 },
    { label: '整改上传', done: done[3], active: current === 3 },
    { label: '提交结论', done: done[4], active: current === 4 },
  ];
});
function riskCls(score: any) {
  const n = Number(score || 0);
  return n >= 80 ? 'hi' : n >= 60 ? 'mid' : n > 0 ? 'lo' : 'wait';
}
function formatTime(v: any) {
  if (!v) return '—';
  return String(v).replace('T', ' ').slice(0, 16);
}
function fileHref(url: string) {
  if (!url) return '#';
  return /^https?:\/\//i.test(url) ? url : fileBase + url;
}
function formatSize(n: any) {
  const size = Number(n || 0);
  if (size >= 1024 * 1024) return `${(size / 1024 / 1024).toFixed(1)}MB`;
  if (size >= 1024) return `${Math.round(size / 1024)}KB`;
  return `${size}B`;
}
function parseAttachments(json: any) {
  if (Array.isArray(json)) return json;
  try {
    const arr = JSON.parse(json || '[]');
    return Array.isArray(arr) ? arr : [];
  } catch {
    return [];
  }
}
function initDecisions() {
  const map: Record<string, string> = {};
  violations.value.forEach((v: any) => {
    if (v.humanResult === '确认' || v.humanResult === '误报') {
      map[String(v.violationId)] = v.humanResult;
    }
  });
  humanDecisions.value = map;
}
function setDecision(row: any, val: '确认' | '误报') {
  humanDecisions.value = { ...humanDecisions.value, [String(row.violationId)]: val };
}
function setAllDecisions(val: '确认' | '误报' | '待确认') {
  const map: Record<string, string> = {};
  violations.value.forEach((v: any) => { map[String(v.violationId)] = val; });
  humanDecisions.value = map;
}
async function loadTasks() {
  queueLoading.value = true;
  try {
    const res: any = await request({
      url: '/business/reviewTask/list', method: 'get',
      params: { status: '待复核', pageNum: 1, pageSize: 50 },
    });
    pendingTasks.value = (res.rows || []).slice().sort((a: any, b: any) => Number(b.taskId) - Number(a.taskId));
  } catch {
    pendingTasks.value = [];
  } finally {
    queueLoading.value = false;
  }
}
async function loadAnchors() {
  try {
    const res: any = await request({ url: '/business/anchor/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
    anchors.value = res.rows || [];
  } catch {
    anchors.value = [];
  }
}
function openQueue() {
  queueVisible.value = true;
  loadTasks();
}
async function loadActions(taskId: any) {
  if (!taskId) { actionLog.value = []; return; }
  try {
    const res: any = await request({ url: `/business/reviewTask/actions/${taskId}`, method: 'get' });
    actionLog.value = res.data || [];
  } catch {
    actionLog.value = [];
  }
}
async function loadRounds(taskId: any) {
  if (!taskId) { rounds.value = []; return; }
  try {
    const res: any = await request({ url: `/business/reviewTask/rounds/${taskId}`, method: 'get' });
    rounds.value = res.data || [];
  } catch {
    rounds.value = [];
  }
}
function showRound(r: any) {
  roundView.round = r;
  roundView.visible = true;
}
async function loadEvidence(taskId: any) {
  loadingVio.value = true;
  try {
    const [vio, trace] = await Promise.all([
      request({ url: '/business/violation/list', method: 'get', params: { taskId, pageNum: 1, pageSize: 50 } }),
      request({ url: '/business/reviewTrace/list', method: 'get', params: { taskId, pageNum: 1, pageSize: 12, orderByColumn: 'traceId', isAsc: 'desc' } }),
    ]);
    const vrows: any[] = (vio as any).rows || [];
    const seenVio = new Set<string>();
    violations.value = vrows.filter((v: any) => {
      const k = `${v.snippet}|${v.type}|${v.severity}`;
      if (seenVio.has(k)) return false;
      seenVio.add(k);
      return true;
    });
    initDecisions();
    await loadActions(taskId);
    // 同一任务重复审查会累积多轮留痕，按步骤去重只保留最新一轮，避免步骤重复
    const rows: any[] = (trace as any).rows || [];
    const byStep: Record<string, any> = {};
    rows.forEach((r: any) => {
      if (!byStep[r.step] || Number(r.traceId) > Number(byStep[r.step].traceId)) byStep[r.step] = r;
    });
    const order = ['AC自动机', '变体还原', 'SimHash', 'BM25', '加权评分'];
    traces.value = order.map((s) => byStep[s]).filter(Boolean);
  } finally {
    loadingVio.value = false;
  }
}
async function applyRoundResult(eng: any, taskObj: any) {
  if (!eng) return;
  reset(false);
  result.value = eng;
  reviewedText.value = eng.explain?.text || taskObj?.revisedContent || text.value;
  text.value = reviewedText.value;
  if (taskObj) activeTask.value = taskObj;
  attachments.value = parseAttachments(activeTask.value?.attachments);
  reviewComment.value = activeTask.value?.reviewComment || '';
  await loadEvidence(eng.taskId || activeTask.value?.taskId);
  await loadRounds(activeTask.value?.taskId);
  buildFix();
  beginPresentation();
  if (aiEnabled.value && aiStatus.value?.reachable) {
    runAiReview();
  }
}
async function reviewTaskContent(content: string, opts: { confirm?: string; success?: string; silent?: boolean } = {}) {
  if (!activeTask.value?.taskId) {
    ElMessage.warning('请先接单或开始审查，取得任务号后再提交整改稿');
    return false;
  }
  if (!content || !content.trim()) {
    ElMessage.warning('整改稿不能为空');
    return false;
  }
  if (opts.confirm) {
    try {
      await ElMessageBox.confirm(opts.confirm, '提交整改稿复审', { type: 'warning', confirmButtonText: '提交并审查' });
    } catch {
      return false;
    }
  }
  revisionSubmitting.value = true;
  try {
    const res: any = await request({
      url: '/business/reviewTask/revise',
      method: 'post',
      data: {
        taskId: activeTask.value.taskId,
        revisedContent: content,
        attachments: JSON.stringify(attachments.value),
        silent: !!opts.silent,
      },
    });
    await applyRoundResult(res.data.result, res.data.task);
    if (!opts.silent) {
      ElMessage.success(opts.success || '已生成新一轮完整审查');
    }
    return true;
  } catch (e: any) {
    ElMessage.error(e?.msg || '提交整改稿复审失败');
    return false;
  } finally {
    revisionSubmitting.value = false;
  }
}
async function submitRevision() {
  const content = fixText.value || reviewText.value;
  if (content === reviewText.value) {
    ElMessage.warning('整改稿与当前审查正文相同，请先修改再提交复审');
    return;
  }
  const nextNo = rounds.value.length + 1;
  await reviewTaskContent(content, {
    confirm: `将把当前整改稿提交为第 R${nextNo} 轮完整审查，当前轮的命中与判定会留存在时间线。`,
    success: `已生成 R${nextNo} 复审轮次，当前证据已切换到新一轮`,
  });
}
async function reviewOriginal() {
  const original = materialOf(activeTask.value?.materialId)?.content || '';
  if (!activeTask.value?.taskId || !original) return;
  if (original === reviewText.value) {
    ElMessage.info('当前已经是原稿轮次');
    return;
  }
  await reviewTaskContent(original, {
    confirm: '将对原稿重新跑一次完整五路审查，形成新的轮次。',
    success: '已回到原稿轮次',
  });
}
async function openTask(t: any) {
  if (t.assigneeId && String(t.assigneeId) !== String(userStore.userId)) {
    ElMessage.warning(`任务已由「${t.assigneeName || '其他复核员'}」接单`);
    return;
  }
  try {
    await request({ url: `/business/reviewTask/claim/${t.taskId}`, method: 'post' });
  } catch (e: any) {
    ElMessage.error(e?.msg || '接单失败');
    return;
  }
  queueVisible.value = false;
  activeTask.value = {
    ...t,
    assigneeId: userStore.userId,
    assigneeName: userStore.nickname || '复核员',
  };
  materialId.value = t.materialId;
  const m = materialOf(t.materialId);
  text.value = t.revisedContent || m?.content || '';
  reviewComment.value = t.reviewComment || '';
  attachments.value = parseAttachments(t.attachments);
  if (t.revisedContent) {
    // 已有整改轮次：载入当前轮，不要用原稿把 R2 覆盖成新一轮原稿
    await reviewTaskContent(t.revisedContent, { silent: true });
  } else {
    await nextTick();
    await runReview();
  }
}
async function saveDraft(silent = false) {
  const taskId = activeTask.value?.taskId;
  if (!taskId) {
    if (!silent) ElMessage.warning('请先接单或开始审查，取得任务号后再保存');
    return;
  }
  draftSaving.value = true;
  try {
    await request({ url: '/business/reviewTask/draft', method: 'post', data: reviewPayload(null) });
    if (!silent) ElMessage.success('整改稿、附件与人工判定已保存');
    await loadActions(taskId);
  } catch (e: any) {
    ElMessage.error(e?.msg || '保存失败');
  } finally {
    draftSaving.value = false;
  }
}
function reviewPayload(conclusion: string | null) {
  return {
    taskId: activeTask.value?.taskId,
    conclusion,
    comment: reviewComment.value.trim(),
    // 归档/驳回当前轮：当前证据对应的正文就是 reviewText
    revisedContent: reviewText.value,
    attachments: JSON.stringify(attachments.value),
    decisions: JSON.stringify(violations.value.map((v: any) => ({
      violationId: v.violationId,
      decision: decisionOf(v),
      note: '',
    }))),
    riskScore: result.value?.riskScore,
  };
}
async function submitReview(conclusion: '通过' | '驳回') {
  const taskId = activeTask.value?.taskId;
  if (!taskId) return;
  if (conclusion === '通过' && !canPass.value) {
    ElMessage.warning(confirmedCount.value
      ? `还有 ${confirmedCount.value} 项确认违规，请先改稿复审或驳回整改`
      : `还有 ${undecidedCount.value} 项命中未判定`);
    return;
  }
  if (conclusion === '驳回' && !reviewComment.value.trim()) {
    ElMessage.warning('驳回整改请填写原因');
    return;
  }
  const targetCount = violations.value.filter((v: any) => decisionOf(v) !== '误报').length;
  const summary = conclusion === '通过'
    ? `确认 ${confirmedCount.value} 项 / 误报 ${falseCount.value} 项，将通过并归档素材 #${activeTask.value?.materialId}。`
    : `将退回整改并生成 ${targetCount} 个整改任务，素材状态置为「已驳回」。`;
  try {
    await ElMessageBox.confirm(summary, conclusion === '通过' ? '通过归档' : '驳回整改', {
      type: 'warning', confirmButtonText: conclusion === '通过' ? '确认归档' : '确认驳回',
    });
  } catch {
    return;
  }
  submitting.value = true;
  try {
    const res: any = await request({ url: '/business/reviewTask/submit', method: 'post', data: reviewPayload(conclusion) });
    reviewDone.value = res.data;
    activeTask.value = res.data?.task || activeTask.value;
    await loadTasks();
    await loadMaterials();
    await loadActions(taskId);
    await loadRounds(taskId);
    ElMessage.success(conclusion === '通过' ? '复核通过，素材已归档' : '已驳回整改，整改任务已生成');
    nextTick(() => document.getElementById('sec-handle')?.scrollIntoView({ behavior: 'smooth', block: 'start' }));
  } catch (e: any) {
    ElMessage.error(e?.msg || '提交失败');
  } finally {
    submitting.value = false;
  }
}
function beforeAttachment(file: any) {
  const ext = (file.name.split('.').pop() || '').toLowerCase();
  if (!['doc', 'docx', 'pdf', 'txt', 'png', 'jpg', 'jpeg', 'webp'].includes(ext)) {
    ElMessage.warning('仅支持 Word / PDF / TXT / 图片附件');
    return false;
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('附件不能超过 5MB');
    return false;
  }
  attachmentUploading.value = true;
  return true;
}
function onAttachmentSuccess(res: any) {
  attachmentUploading.value = false;
  if (res?.code === 200 && res.data) {
    attachments.value = [...attachments.value, res.data];
    ElMessage.success('附件已上传');
    saveDraft(true);
  } else {
    ElMessage.error(res?.msg || '附件上传失败');
  }
}
function onAttachmentError() {
  attachmentUploading.value = false;
  ElMessage.error('附件上传失败');
}
function removeAttachment(i: number) {
  attachments.value.splice(i, 1);
  saveDraft(true);
}

/* ===== 扫描可视化 ===== */
const hitTextEl = ref<HTMLElement | null>(null);
const scanInnerEl = ref<HTMLElement | null>(null);
const scanContentEl = ref<HTMLElement | null>(null);
const scanHeadEl = ref<HTMLElement | null>(null);
const scanTrailEl = ref<HTMLElement | null>(null);
const railEl = ref<HTMLElement | null>(null);
const caps = ref<ScanHit[]>([]);
const litKeys = ref<string[]>([]);
const reveal = ref(0);
const displayScore = ref(0);
const scanChars = ref(0);
const scanTotalChars = ref(0);
const scanPct = ref(0);
const scanElapsed = ref(0);
const skipReason = ref<'' | 'repeat' | 'motion' | 'skip'>('');
const fixPlans = ref<any[]>([]);
const fixDraft = ref('');
const fixText = ref('');
const fixReviewedText = ref('');
const fixReview = ref<any>(null);
const fixDraftReview = ref<any>(null);
const fixLoading = ref(false);
const fixGenerating = ref(false);
const fixPassed = ref(false);
const fixRounds = ref<any[]>([]);
const fixSource = ref<'rule' | 'ai'>('rule');
const ruleFixText = ref('');
const ruleFixDraft = ref('');
const ruleFixPlans = ref<any[]>([]);
const ruleFixReview = ref<any>(null);
const aiEnabled = ref(false);
const aiProbing = ref(false);
const aiStatus = ref<any>(null);
const aiLoading = ref(false);
const aiResult = ref<any>(null);
const aiError = ref('');
const aiAccepted = ref<string[]>([]);
const aiPolishLoading = ref(false);
const aiPolishResult = ref<any>(null);
const aiPolishError = ref('');
/* AI 建议稿风格三档：硬约束（最小改写/长度忠实/开场禁令）永远在，风格只调语气；按账号记忆 */
const AI_STYLES = [
  { key: 'plain', label: '合规平实' },
  { key: 'light', label: '轻口播' },
  { key: 'sales', label: '带货直播' },
];
const aiStyle = ref<'plain' | 'light' | 'sales'>('light');
const aiStyleLabel = computed(() => AI_STYLES.find((s) => s.key === aiStyle.value)?.label || '轻口播');
const aiScopeLabel = computed(() => (aiStyle.value === 'sales' ? '整稿重写' : '最小改写'));
function setAiStyle(k: any) {
  const key = String(k);
  if (!AI_STYLES.some((s) => s.key === key)) return;
  aiStyle.value = key as 'plain' | 'light' | 'sales';
  localStorage.setItem('grad_polish_style:last', key);
  if (userStore.username) localStorage.setItem('grad_polish_style:user:' + userStore.username, key);
}
{
  const saved = localStorage.getItem('grad_polish_style:user:' + (userStore.username || ''))
    || localStorage.getItem('grad_polish_style:last') || '';
  if (AI_STYLES.some((s) => s.key === saved)) aiStyle.value = saved as 'plain' | 'light' | 'sales';
}
let revealTimers: ReturnType<typeof setTimeout>[] = [];
let scoreRaf = 0;

/* ===== 可解释证据包 ===== */
const explain = computed<any>(() => result.value?.explain || {});
const expHits = computed<any[]>(() => explain.value.hits || []);
const expClauses = computed<any[]>(() => explain.value.clauses || []);
const expSimilar = computed<any>(() => explain.value.similar || null);
const scoreParts = computed<any[]>(() => explain.value.scoreParts || []);
const profileDelta = computed(() => Number(explain.value.profileDelta || 0));
const sevMultiplier = computed(() => scoreParts.value[0]?.sevW || 1);
const rawTotal = computed(() => Number(scoreParts.value[0]?.rawTotal || 0));
const reviewText = computed(() => String(explain.value.text ?? reviewedText.value ?? ''));
const sevCount = computed(() => {
  const c: Record<string, number> = { 高: 0, 中: 0, 低: 0 };
  expHits.value.forEach((h: any) => { c[h.severity] = (c[h.severity] || 0) + 1; });
  return c;
});
const activeHi = ref('');
let flashTimer: any = null;
function flash(word: string) {
  activeHi.value = word;
  if (flashTimer) clearTimeout(flashTimer);
  flashTimer = setTimeout(() => { activeHi.value = ''; }, 1400);
}

const segments = computed(() => {
  const text = reviewText.value;
  let hits = expHits.value.filter((h: any) => Number(h.end) > Number(h.start) && Number(h.start) >= 0);
  if (!hits.length && violations.value.length) {
    // 兜底：旧任务没有位置信息时按片段字符串定位
    const found: any[] = [];
    violations.value.forEach((v: any) => {
      if (v.type === 'SimHash') return;
      const idx = text.indexOf(v.snippet);
      if (idx >= 0) found.push({ raw: v.snippet, start: idx, end: idx + v.snippet.length, word: v.snippet, severity: v.severity, source: v.type, rule: v.snippet, pack: '规则库' });
    });
    hits = found;
  }
  const sorted = hits.slice().sort((a: any, b: any) => Number(a.start) - Number(b.start) || Number(b.end) - Number(a.end));
  const out: any[] = [];
  let pos = 0;
  for (const h of sorted) {
    const st = Math.max(pos, Number(h.start));
    const en = Math.min(text.length, Number(h.end));
    if (en <= st) continue;
    if (st > pos) out.push({ text: text.slice(pos, st), hit: null });
    out.push({ text: text.slice(st, en), hit: h, key: `h${st}-${en}-${h.word || text.slice(st, en)}` });
    pos = en;
  }
  if (pos < text.length) out.push({ text: text.slice(pos), hit: null });
  if (!out.length) out.push({ text: text || '（无原文）', hit: null });
  return out;
});
const variantRows = computed(() => expHits.value.filter((h: any) => h.source === '变体还原'));

/* ===== 扫描可视化：只演证据，不改引擎 ===== */
const scanHits = computed<ScanHit[]>(() => {
  const out: ScanHit[] = [];
  let pos = 0;
  for (const s of segments.value) {
    if (s.hit) {
      out.push({
        key: s.key,
        start: pos,
        end: pos + s.text.length,
        word: s.hit.word || s.text,
        severity: s.hit.severity || '中',
        rule: s.hit.rule || s.hit.word || '',
        source: s.hit.source || '',
        pack: s.hit.pack || '',
      });
    }
    pos += s.text.length;
  }
  return out;
});
const scanner = useScanReveal({
  viewport: hitTextEl,
  inner: scanInnerEl,
  content: scanContentEl,
  head: scanHeadEl,
  trail: scanTrailEl,
  hits: () => scanHits.value,
  onCapture: (h) => {
    litKeys.value = [...litKeys.value, h.key];
    caps.value = [...caps.value, h];
    flyGhost(h);
  },
  onProgress: (c, t) => {
    scanChars.value = c;
    scanTotalChars.value = t;
    scanPct.value = Math.round((c / Math.max(1, t)) * 100);
    stepIndex.value = Math.min(4, Math.floor((c / Math.max(1, t)) * 5));
  },
  onDone: () => {
    scanPct.value = 100;
    scanChars.value = scanTotalChars.value;
    scanElapsed.value = scanner.durationMs.value;
    markPlayed(reviewedText.value, sessionKey.value);
    assemble();
  },
});
const scanActive = scanner.active;
const busy = computed(() => running.value || scanActive.value);
const pending = computed(() => scanActive.value || (running.value && !!result.value));
const sessionKey = computed(() => String(userStore.token || '').slice(-18));
const skipNoteText = computed(() => {
  if (skipReason.value === 'repeat') return '已跳过重复扫描';
  if (skipReason.value === 'motion') return '已按系统偏好直接出结果';
  if (skipReason.value === 'skip') return '已跳过扫描';
  return '';
});

function isLit(seg: any) {
  return !!seg.key && litKeys.value.includes(seg.key);
}
function hitLabel(h: ScanHit) {
  if (h.rule && h.rule !== h.word) return h.rule;
  return h.pack || h.source || '规则命中';
}
function ruleOf(row: any) {
  if (row.type === 'SimHash') return '历史素材近重复';
  const h = expHits.value.find((x: any) => x.word === row.snippet || x.raw === row.snippet);
  if (!h) return '—';
  return h.rule && h.rule !== h.word ? h.rule : (h.pack || h.rule || '—');
}
function clearRevealTimers() {
  revealTimers.forEach(clearTimeout);
  revealTimers = [];
}
function countScore(to: number) {
  cancelAnimationFrame(scoreRaf);
  const from = displayScore.value;
  const t0 = performance.now();
  const tick = (now: number) => {
    const k = Math.min(1, (now - t0) / 620);
    const e = 1 - Math.pow(1 - k, 3);
    displayScore.value = Math.round(from + (to - from) * e);
    if (k < 1) scoreRaf = requestAnimationFrame(tick);
  };
  scoreRaf = requestAnimationFrame(tick);
}
function assemble() {
  clearRevealTimers();
  reveal.value = 1;
  stepIndex.value = 5;
  countScore(Number(result.value?.riskScore || 0));
  [170, 330, 490, 650, 810].forEach((ms, i) => {
    revealTimers.push(setTimeout(() => { reveal.value = i + 2; }, ms));
  });
  nextTick(() => document.querySelector('.wb-right')?.scrollIntoView({ behavior: 'smooth', block: 'nearest' }));
}
function showAll(reason: '' | 'repeat' | 'motion' | 'skip' = '') {
  clearRevealTimers();
  scanner.stop();
  skipReason.value = reason;
  reveal.value = 6;
  stepIndex.value = 5;
  displayScore.value = Number(result.value?.riskScore || 0);
  scanPct.value = 100;
  scanTotalChars.value = scanTotalChars.value || reviewText.value.length;
  scanChars.value = scanTotalChars.value;
  scanElapsed.value = 0;
  caps.value = scanHits.value.slice();
  litKeys.value = scanHits.value.map((h) => h.key);
}
function startScan() {
  clearRevealTimers();
  cancelAnimationFrame(scoreRaf);
  reveal.value = 0;
  displayScore.value = 0;
  caps.value = [];
  litKeys.value = [];
  stepIndex.value = 0;
  scanChars.value = 0;
  scanPct.value = 0;
  scanElapsed.value = 0;
  scanTotalChars.value = reviewText.value.length;
  skipReason.value = '';
  nextTick(() => {
    scanner.play();
    document.getElementById('sec-map')?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  });
}
function replayScan() {
  if (!result.value) return;
  startScan();
}
function skipScan() {
  scanner.stop();
  showAll('skip');
}
function beginPresentation() {
  const reduce = typeof window !== 'undefined' && !!window.matchMedia
    && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  if (reduce) { showAll('motion'); return; }
  if (playedRecently(reviewedText.value, sessionKey.value)) { showAll('repeat'); return; }
  startScan();
}
function flyGhost(h: ScanHit) {
  const rail = railEl.value;
  const content = scanContentEl.value;
  if (!rail || !content) return;
  const el = Array.from(content.querySelectorAll('[data-scan-key]'))
    .find((n) => n.getAttribute('data-scan-key') === h.key) as HTMLElement | undefined;
  if (!el) return;
  const a = el.getBoundingClientRect();
  const b = rail.getBoundingClientRect();
  const ghost = document.createElement('div');
  ghost.className = 'scan-ghost';
  ghost.setAttribute('data-sev', h.severity);
  const title = document.createElement('b');
  title.textContent = h.word;
  const sub = document.createElement('span');
  sub.textContent = `${hitLabel(h)} · ${h.severity}`;
  ghost.append(title, sub);
  ghost.style.left = `${a.left}px`;
  ghost.style.top = `${a.top - 34}px`;
  document.body.appendChild(ghost);
  const dx = b.left + 12 - a.left;
  const dy = b.top + 12 - (a.top - 34);
  const anim = ghost.animate([
    { transform: 'translate3d(0,0,0) scale(1)', opacity: 1 },
    { transform: `translate3d(${dx * 0.55}px, ${dy * 0.55 - 26}px, 0) scale(.9)`, opacity: 0.96, offset: 0.55 },
    { transform: `translate3d(${dx}px, ${dy}px, 0) scale(.52)`, opacity: 0 },
  ], { duration: 560, easing: 'cubic-bezier(.2,.85,.25,1)' });
  const drop = () => ghost.remove();
  anim.onfinish = drop;
  anim.oncancel = drop;
}

const anchorList = computed(() => {
  const list = [{ id: 'sec-map', label: '命中地图' }, { id: 'sec-list', label: '命中明细' }, { id: 'sec-score', label: '定级拆解' }];
  if (expClauses.value.length) list.push({ id: 'sec-law', label: '法条依据' });
  if (expSimilar.value) list.push({ id: 'sec-sim', label: '洗稿对照' });
  if (fixPlans.value.length || expSimilar.value) list.push({ id: 'sec-fix', label: '整改建议' });
  list.push({ id: 'sec-handle', label: '复核处置' });
  if (aiEnabled.value && (aiResult.value || aiError.value || aiLoading.value)) list.push({ id: 'sec-ai', label: 'AI 辅助' });
  list.push({ id: 'sec-trace', label: '引擎留痕' });
  return list;
});
function jumpTo(id: string) { document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' }); }
function focusHit(h: any) {
  flash(h.word);
  nextTick(() => {
    const rows = Array.from(document.querySelectorAll('.vio-table .el-table__row')) as HTMLElement[];
    const r = rows.find((x) => (x.textContent || '').includes(h.word));
    r?.scrollIntoView({ block: 'nearest' });
  });
}
function locateRow(row: any) {
  const hit = expHits.value.find((h: any) => h.word === row.snippet) || expHits.value.find((h: any) => h.raw === row.snippet);
  const word = hit?.word || row.snippet;
  flash(word);
  nextTick(() => {
    const el = document.querySelector(`.hit[data-hi="${String(word).replace(/"/g, '')}"]`) as HTMLElement | null;
    el?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  });
}

const tryText = ref('');
const tryNormalized = ref('');
const tryHits = ref<any[]>([]);
let tryTimer: any = null;
watch(tryText, (v: string) => {
  if (tryTimer) clearTimeout(tryTimer);
  if (!v || !v.trim()) { tryNormalized.value = ''; tryHits.value = []; return; }
  tryTimer = setTimeout(async () => {
    try {
      const res: any = await request({ url: '/business/engine/restore', method: 'post', data: { content: v } });
      tryNormalized.value = res.data?.normalized || '';
      tryHits.value = res.data?.hits || [];
    } catch {
      tryNormalized.value = '';
      tryHits.value = [];
    }
  }, 350);
});

const maxPart = computed(() => Math.max(1, ...scoreParts.value.map((p: any) => Number(p.value || 0))));
const partPct = (p: any) => Math.max(3, Math.round((Number(p.value || 0) * 100) / maxPart.value));
function algoSolid(a: string) {
  return a === 'AC自动机' ? 'var(--rose, #fb7185)' : a === '变体还原' ? 'var(--purple, #a78bfa)'
    : a === 'SimHash' ? 'var(--emerald, #34d399)' : 'var(--blue, #3b82f6)';
}

/** 字符级 LCS 差异：短文本洗稿对照精确到字，公共段置灰、增删段高亮 */
function pushSeg(arr: { text: string; same: boolean }[], ch: string, same: boolean) {
  const last = arr[arr.length - 1];
  if (last && last.same === same) last.text += ch;
  else arr.push({ text: ch, same });
}
function diffChars(a: string, b: string) {
  const n = a.length;
  const m = b.length;
  const dp: number[][] = Array.from({ length: n + 1 }, () => new Array(m + 1).fill(0));
  for (let i = n - 1; i >= 0; i--) {
    for (let j = m - 1; j >= 0; j--) {
      dp[i][j] = a[i] === b[j] ? dp[i + 1][j + 1] + 1 : Math.max(dp[i + 1][j], dp[i][j + 1]);
    }
  }
  const cur: { text: string; same: boolean }[] = [];
  const old: { text: string; same: boolean }[] = [];
  let i = 0;
  let j = 0;
  while (i < n && j < m) {
    if (a[i] === b[j]) {
      pushSeg(cur, a[i], true);
      pushSeg(old, b[j], true);
      i++;
      j++;
    } else if (dp[i + 1][j] >= dp[i][j + 1]) {
      pushSeg(cur, a[i], false);
      i++;
    } else {
      pushSeg(old, b[j], false);
      j++;
    }
  }
  while (i < n) pushSeg(cur, a[i++], false);
  while (j < m) pushSeg(old, b[j++], false);
  return { cur, old };
}
const simDiff = computed(() => diffChars(reviewText.value, expSimilar.value?.content || ''));
const fixDiff = computed(() => diffChars(fixText.value || '', reviewText.value));
const fixStale = computed(() => !!fixReview.value && fixText.value !== fixReviewedText.value);
const fixResidual = computed<any[]>(() => fixReview.value?.explain?.hits || []);
const fixResidualWords = computed(() => fixResidual.value.map((h: any) => h.word).filter(Boolean));
const aiDotClass = computed(() => !aiEnabled.value ? '' : (aiProbing.value ? 'wait' : (aiStatus.value?.reachable ? 'ok' : 'bad')));
const fixLevelColor = computed(() => {
  const l = fixReview.value?.riskLevel;
  return l === '严重' ? '#fb7185' : l === '高' ? '#fb923c' : l === '中' ? '#e7b93c' : '#34d399';
});

const law = reactive({ visible: false, lawName: '', articleNo: '', fullText: '', category: '', words: [] as string[], caseItem: null as any });
useOverlayDismiss(law);
// 审查轮次、待复核队列同样支持点左侧遮罩空白处关闭
useOverlayDismiss(roundView);
useOverlayDismiss({
  get visible() { return queueVisible.value; },
  set visible(v: boolean) { queueVisible.value = v; },
});
function openClause(c: any) {
  Object.assign(law, { visible: true, lawName: c.lawName, articleNo: c.articleNo, fullText: c.fullText, category: c.category, words: c.words || [], caseItem: c.case || null });
}

const steps = ['规则预检', '变体还原', '相似检测', '依据检索', '加权定级'];
let timers: ReturnType<typeof setTimeout>[] = [];

async function loadMaterials() {
  const res: any = await request({ url: '/business/material/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
  materials.value = res.rows || [];
}

async function onPickMaterial(id: number | null) {
  if (!id) return;
  reset(false);
  const m = materials.value.find(x => x.materialId === id);
  materialId.value = id;
  text.value = m?.content || '';
  activeTask.value = pendingTasks.value.find((t: any) => t.materialId === id) || null;
  reviewComment.value = '';
  attachments.value = [];
  reviewDone.value = null;
}
const demoPicks = computed(() => [
  { idx: 2, label: '③ 医疗违禁', hint: '违禁词 + 谐音变体' },
  { idx: 4, label: '⑤ 洗稿重复', hint: '与历史素材近重复' },
  { idx: 5, label: '⑥ 全角变体', hint: '全角符号规避' },
].filter((d) => !!materials.value[d.idx]));
function pickDemo(idx: number) {
  const m = materials.value[idx];
  if (!m) return;
  reset(false);
  materialId.value = m.materialId;
  text.value = m.content || '';
  activeTask.value = null;
  reviewComment.value = '';
  attachments.value = [];
}

/* ===== 整改建议：规则模板生成，复审仍走同一引擎 ===== */
function hitRaw(h: any) {
  return h.raw || (h.variants && h.variants[0]) || h.word || '';
}
function hitCat(h: any) {
  const s = `${h.word || ''} ${h.raw || ''} ${(h.variants || []).join(' ')} ${h.rule || ''} ${h.pack || ''}`;
  if (/(根治|治愈|治疗|抗癌|降血压|降血糖|降糖|药效|疗效|包治|药到病除)/.test(s)) return '医疗功效';
  if (/(保本|保息|保收益|稳赚|包赚|不赔|无风险|零风险|高收益|年化收益|内部渠道|内幕消息|抢名额|名额有限)/.test(s)) return '金融承诺';
  if (/(随便吃|狂吃|怎么吃|吃都不胖|吃不胖|不长胖|越吃越瘦|躺瘦|零负担|无负担|负卡路里|负热量|炸鸡自由|奶茶自由|无油低脂|0脂|零脂|0糖|零糖|助眠|护颈|脖子|颈椎|睡眠|缓解|酸痛|肩颈|腰酸)/.test(s)) return '健康宣称';
  if (/(加薇|加微信|加Ⅴ|加V|加v|加威|私聊|私信|主页|二维码|导流|引流)/.test(s)) return '站外导流';
  if (/(最高|最好|最强|最优|第一|顶级|极致|100%|绝对|唯一)/.test(s)) return '绝对化用语';
  if (/(原价|秒杀|最后一天|仅限|抢购|清仓|全网最低|最低价|史上最低|最便宜|全网底价)/.test(s)) return '价格促销';
  return '其他';
}
function shortLaw(name: string) {
  return String(name || '').replace('中华人民共和国', '').replace('（试行）', '').replace('(试行)', '').trim();
}
function clauseFor(h: any) {
  const cat = hitCat(h);
  const words = [h.word, h.raw, ...(h.variants || [])].filter(Boolean);
  let c = expClauses.value.find((c: any) => (c.words || []).some((w: string) => words.some((x: string) => w === x || w.includes(x) || x.includes(w))));
  if (!c && cat === '站外导流') c = expClauses.value.find((c: any) => /直播营销|网络直播/.test(c.lawName || '') || /导流|联系方式|私信/.test(c.fullText || ''));
  if (!c && cat === '医疗功效') c = expClauses.value.find((c: any) => /医疗|疾病|治疗/.test(c.fullText || ''));
  if (!c && cat === '绝对化用语') c = expClauses.value.find((c: any) => /绝对化|最高级|国家级/.test(c.fullText || ''));
  if (!c && cat === '健康宣称') c = expClauses.value.find((c: any) => /疾病|医疗|功效|食品|营养/.test(c.fullText || ''));
  if (!c && cat === '金融承诺') c = expClauses.value.find((c: any) => /金融|投资|收益|风险|理财/.test(c.fullText || ''));
  if (!c && cat === '金融承诺') return '';
  if (!c) c = expClauses.value[0];
  return c ? `${shortLaw(c.lawName)} ${c.articleNo}` : '';
}
function isFoodText(text: string) {
  return /茶|坚果|饮料|食品|零食|大礼包/.test(text);
}
function productNoun(text: string) {
  if (text.includes('乳胶枕')) return '这款乳胶枕';
  if (text.includes('床垫')) return '这款床垫';
  if (text.includes('枕')) return '这款枕头';
  if (text.includes('空气炸锅')) return '这款空气炸锅';
  if (text.includes('锅')) return '这款锅具';
  if (text.includes('茶')) return '这款茶饮';
  if (text.includes('坚果')) return '这款坚果';
  if (/(面霜|精华|乳液|面膜)/.test(text)) return '这款护肤产品';
  if (text.includes('饮料')) return '这款饮料';
  return '这款产品';
}
/** 给合规改写留一点直播带货的口吻，避免变成公文式提示 */
function isPromoText(text: string) {
  return /清仓|甩卖|福利|活动|优惠|立减|到手价|券后|下单|拍下|送/.test(text);
}
function adLead(text: string) {
  if (/家人们|宝子们|姐妹们/.test(text)) return '家人们，';
  return isPromoText(text) ? '这波福利别错过，' : '想入手的朋友看过来，';
}
function productPitch(text: string) {
  if (/(乳胶枕|枕)/.test(text)) return '躺下像被稳稳托住，日常休息更放松';
  if (text.includes('床垫')) return '翻身动静小，躺下去踏实';
  if (text.includes('空气炸锅')) return '扔进去定好时间，厨房小白也能整两盘';
  if (text.includes('锅')) return '炒菜顺手，洗起来不费劲';
  if (text.includes('茶')) return '泡一杯清清爽爽，办公室在家都合适';
  if (text.includes('坚果')) return '嘎嘣脆解馋，追剧来一小把正合适';
  if (text.includes('饮料')) return '冰镇后口感更妙，囤一箱随喝随开';
  if (/(面霜|精华|乳液|面膜)/.test(text)) return '上脸是清爽挂的，日常护理刚刚好';
  return '日常用着省心，属于回购不心疼的那种';
}
function adClose(text: string) {
  return isPromoText(text)
    ? '喜欢的直接拍，价格和库存以直播间公示为准，咱不玩虚的。'
    : '想了解的点进官方购物车看看，合适再入手。';
}
function splitSentences(text: string) {
  const out: { start: number; end: number; text: string }[] = [];
  let start = 0;
  for (let i = 0; i < text.length; i++) {
    if ('。！？!?；;\n'.includes(text[i])) {
      out.push({ start, end: i + 1, text: text.slice(start, i + 1) });
      start = i + 1;
    }
  }
  if (start < text.length) out.push({ start, end: text.length, text: text.slice(start) });
  return out;
}
function mapFixHits(raw: any[], text: string) {
  return (raw || [])
    .map((h) => ({
      start: Number(h.start),
      end: Number(h.end),
      word: h.word || '',
      raw: h.raw || (h.variants && h.variants[0]) || h.word || '',
      variants: h.variants || [],
      severity: h.severity || '中',
      rule: h.rule || '',
      pack: h.pack || '',
      source: h.source || '',
    }))
    .filter((h) => h.end > h.start && h.start >= 0 && h.end <= text.length)
    .sort((a, b) => a.start - b.start);
}
function collectFixHits() {
  const raw = (expHits.value.length ? expHits.value : scanHits.value) as any[];
  return mapFixHits(raw, reviewText.value);
}
function patchOnce(text: string, hits: any[], round: number) {
  const plans: any[] = [];
  const reps: { start: number; end: number; text: string }[] = [];
  const sentences = splitSentences(text);
  const done = new Set<number>();
  const severityOf = (inside: any[]) => inside.some((x) => x.severity === '高') ? '高' : (inside[0]?.severity || '高');

  // 1) 医疗功效
  for (const h of hits) {
    if (hitCat(h) !== '医疗功效') continue;
    const si = sentences.findIndex((s) => h.start >= s.start && h.end <= s.end);
    if (si < 0 || done.has(si)) continue;
    const s = sentences[si];
    if (reps.some((r) => s.start >= r.start && s.end <= r.end)) continue;
    done.add(si);
    const inside = hits.filter((x) => x.start >= s.start && x.end <= s.end);
    const hasDivert = inside.some((x) => hitCat(x) === '站外导流');
    const food = isFoodText(text);
    let rep = `${productNoun(text)}是普通${food ? '食品' : '商品'}，不是药，不能代替药物，日常${food ? '解馋挺合适' : '用着挺方便'}，身体不舒服记得先看医生。`;
    if (hasDivert) rep += '想入手的朋友，直播间下方官方购物车点进去就有。';
    reps.push({ start: s.start, end: s.end, text: rep });
    plans.push({
      round, category: '医疗功效', action: '整句改写', severity: severityOf(inside),
      from: s.text.trim(), to: rep,
      reason: '删除疾病治疗功效与用药对比，补充普通食品/非药品提示；同句导流写法一并移除',
      clause: clauseFor(h),
    });
  }

  // 2) 金融承诺
  for (const h of hits) {
    if (hitCat(h) !== '金融承诺') continue;
    const si = sentences.findIndex((s) => h.start >= s.start && h.end <= s.end);
    if (si < 0 || done.has(si)) continue;
    const s = sentences[si];
    if (reps.some((r) => s.start >= r.start && s.end <= r.end)) continue;
    done.add(si);
    const inside = hits.filter((x) => x.start >= s.start && x.end <= s.end);
    const scarcity = /名额|抢|限时|仅限|内部/.test(s.text);
    let rep = '收益这块谁也不敢打包票，那种"稳"字辈的说法都别信，只走官方渠道，了解清楚再决定，理性入手更踏实。';
    if (scarcity) rep += '活动名额和渠道信息，以直播间公示为准。';
    reps.push({ start: s.start, end: s.end, text: rep });
    plans.push({
      round, category: '金融承诺', action: '整句改写', severity: severityOf(inside),
      from: s.text.trim(), to: rep,
      reason: '删除保本保收益承诺与内部渠道/名额暗示，补充风险提示',
      clause: clauseFor(h),
    });
  }

  // 3) 健康/身材宣称
  for (const h of hits) {
    if (hitCat(h) !== '健康宣称') continue;
    const si = sentences.findIndex((s) => h.start >= s.start && h.end <= s.end);
    if (si < 0 || done.has(si)) continue;
    const s = sentences[si];
    if (reps.some((r) => s.start >= r.start && s.end <= r.end)) continue;
    done.add(si);
    const inside = hits.filter((x) => x.start >= s.start && x.end <= s.end);
    const bedding = /(乳胶枕|枕|床垫|床褥|靠垫|坐垫)/.test(text);
    let rep: string;
    if (bedding) {
      rep = `${productNoun(text)}躺下去像被稳稳托住，日常休息更放松，舒不舒服还得看个人习惯。`;
    } else if (/(不胖|减脂|瘦|无油低脂|0脂|零脂|0糖|零糖|低卡|热量)/.test(s.text)) {
      rep = `想吃得清爽点，${productNoun(text)}少油烹饪就挺省心，体重的事咱不承诺，饮食均衡才是正路。`;
    } else if (isFoodText(text)) {
      rep = `${productNoun(text)}日常解馋挺合适，好吃归好吃，体重管理还得靠均衡饮食。`;
    } else {
      rep = `${productNoun(text)}日常用着顺手，合适再入，不吹不黑。`;
    }
    reps.push({ start: s.start, end: s.end, text: rep });
    plans.push({
      round, category: '健康宣称', action: '整句改写', severity: severityOf(inside),
      from: s.text.trim(), to: rep,
      reason: '删除健康功效/身体改善承诺，改为客观的日常使用描述',
      clause: clauseFor(h),
    });
  }

  // 4) 价格促销：整句改写，绝不删词
  for (const h of hits) {
    if (hitCat(h) !== '价格促销') continue;
    const si = sentences.findIndex((s) => h.start >= s.start && h.end <= s.end);
    if (si < 0 || done.has(si)) continue;
    const s = sentences[si];
    if (reps.some((r) => s.start >= r.start && s.end <= r.end)) continue;
    done.add(si);
    const inside = hits.filter((x) => x.start >= s.start && x.end <= s.end);
    const rep = `活动价就挂在直播间里，${productNoun(text)}喜欢的先拍一单，价格库存都以页面公示为准，咱不玩虚的。`;
    reps.push({ start: s.start, end: s.end, text: rep });
    plans.push({
      round, category: '价格促销', action: '整句改写', severity: severityOf(inside),
      from: s.text.trim(), to: rep,
      reason: '删除价格/库存的绝对化与不可验证促销，改为公示口径',
      clause: clauseFor(h),
    });
  }

  // 5) 绝对化用语：整句改写
  for (const h of hits) {
    if (hitCat(h) !== '绝对化用语') continue;
    const si = sentences.findIndex((s) => h.start >= s.start && h.end <= s.end);
    if (si < 0 || done.has(si)) continue;
    const s = sentences[si];
    if (reps.some((r) => s.start >= r.start && s.end <= r.end)) continue;
    done.add(si);
    const inside = hits.filter((x) => x.start >= s.start && x.end <= s.end);
    const rep = `${adLead(text)}${productNoun(text)}${productPitch(text)}，${adClose(text)}`;
    reps.push({ start: s.start, end: s.end, text: rep });
    plans.push({
      round, category: '绝对化用语', action: '整句改写', severity: severityOf(inside),
      from: s.text.trim(), to: rep,
      reason: '删除绝对化表述，改成带卖点和行动号召的口播',
      clause: clauseFor(h),
    });
  }

  // 6) 站外导流：整句改写，避免句中插词造成语病
  for (const h of hits) {
    if (hitCat(h) !== '站外导流') continue;
    const si = sentences.findIndex((s) => h.start >= s.start && h.end <= s.end);
    if (si < 0 || done.has(si)) continue;
    const s = sentences[si];
    if (reps.some((r) => s.start >= r.start && s.end <= r.end)) continue;
    done.add(si);
    const inside = hits.filter((x) => x.start >= s.start && x.end <= s.end);
    const rep = '想入手的朋友不用到处找，直播间下方官方购物车点进去就有，详情写得明明白白。';
    reps.push({ start: s.start, end: s.end, text: rep });
    plans.push({
      round, category: '站外导流', action: '整句改写', severity: severityOf(inside),
      from: s.text.trim(), to: rep,
      reason: '整句改为平台内官方入口，避免句中替换造成语病',
      clause: clauseFor(h),
    });
  }

  // 7) 被整句改写覆盖的导流命中，保留一条说明
  for (const h of hits) {
    if (hitCat(h) !== '站外导流') continue;
    const covered = reps.some((r) => h.start >= r.start && h.end <= r.end);
    if (covered && !plans.some((p) => p.category === '站外导流')) {
      plans.push({
        round, category: '站外导流', action: '随整句改写移除', severity: h.severity,
        from: hitRaw(h), to: '点击直播间下方官方购物车',
        reason: '原导流写法已从改写句中移除，改用平台内官方入口',
        clause: clauseFor(h),
      });
    }
  }

  // 8) 未匹配模板：保留原句，明确人工处理，不再删词造病句
  for (const h of hits) {
    if (reps.some((r) => h.start >= r.start && h.end <= r.end)) continue;
    plans.push({
      round, category: '需人工改写', action: '人工处理', severity: h.severity,
      from: hitRaw(h), to: '保留原文，请人工改写',
      reason: '未匹配到安全改写模板，删除单词会造成语病，交由人工处理',
      clause: clauseFor(h),
    });
  }

  // 应用：从右到左
  let revised = text;
  const sorted = reps.slice().sort((a, b) => b.start - a.start);
  let guard = Infinity;
  for (const r of sorted) {
    if (r.end > guard) continue;
    revised = revised.slice(0, r.start) + r.text + revised.slice(r.end);
    guard = r.start;
  }
  return { text: revised, plans };
}
async function previewFix(content: string) {
  const res: any = await request({
    url: '/business/engine/preview',
    method: 'post',
    data: { content, ownerId: reviewedMaterial.value?.ownerId || 1, materialId: reviewedMaterial.value?.materialId || null },
  });
  return res.data;
}
async function buildFix() {
  fixGenerating.value = true;
  fixReview.value = null;
  fixDraftReview.value = null;
  fixReviewedText.value = '';
  fixRounds.value = [];
  fixPlans.value = [];
  fixDraft.value = '';
  fixText.value = '';
  fixPassed.value = false;
  const text = reviewText.value || '';
  if (!text) {
    fixGenerating.value = false;
    return;
  }
  let draft = text;
  let plans: any[] = [];
  let hits = collectFixHits();
  let res: any = null;
  try {
    for (let round = 1; round <= 3; round++) {
      const before = draft;
      const step = patchOnce(draft, hits, round);
      draft = step.text;
      plans = plans.concat(step.plans);
      res = await previewFix(draft);
      fixRounds.value = [...fixRounds.value, { round, score: res.riskScore, level: res.riskLevel, count: res.violationCount }];
      const residual = mapFixHits(res.explain?.hits || [], draft);
      const passed = res.riskLevel === '低' && residual.length === 0;
      if (passed) {
        fixPassed.value = true;
        break;
      }
      if (!residual.length) break;
      if (draft === before) break;
      hits = residual;
    }
    if (expSimilar.value) {
      plans.push({
        round: 0, category: '近重复', action: '结构建议', severity: '中',
        from: `与素材#${expSimilar.value.materialId} 重合 ${expSimilar.value.similarity}%`,
        to: '重写首段与结尾',
        reason: '近重复不能靠删词解决，建议调整句序与开头结尾后再复审',
        clause: '',
      });
    }
    fixPlans.value = plans;
    fixDraft.value = draft;
    fixText.value = draft;
    fixDraftReview.value = res;
    fixReview.value = res;
    fixReviewedText.value = draft;
    fixPassed.value = !!res && res.riskLevel === '低' && (res.explain?.hits || []).length === 0;
    fixSource.value = 'rule';
    ruleFixText.value = draft;
    ruleFixDraft.value = draft;
    ruleFixPlans.value = plans.slice();
    ruleFixReview.value = res;
    if (aiEnabled.value && aiStatus.value?.reachable) {
      runAiFixDraft(true);
    }
  } catch (e: any) {
    ElMessage.error(e?.msg || '建议稿生成/复审失败');
    fixPlans.value = plans;
    fixDraft.value = draft;
    fixText.value = draft;
    fixPassed.value = false;
    fixSource.value = 'rule';
    ruleFixText.value = draft;
    ruleFixDraft.value = draft;
    ruleFixPlans.value = plans.slice();
  } finally {
    fixGenerating.value = false;
  }
}
function restoreFix() {
  fixText.value = fixDraft.value;
  fixReview.value = fixDraftReview.value;
  fixReviewedText.value = fixDraft.value;
  fixPassed.value = !!fixDraftReview.value && fixDraftReview.value.riskLevel === '低'
    && (fixDraftReview.value.explain?.hits || []).length === 0;
}
async function runFixReview() {
  if (!fixText.value.trim() || fixLoading.value) return;
  fixLoading.value = true;
  try {
    const res = await previewFix(fixText.value);
    fixReview.value = res;
    fixReviewedText.value = fixText.value;
    fixPassed.value = !!res && res.riskLevel === '低' && (res.explain?.hits || []).length === 0;
  } catch (e: any) {
    ElMessage.error(e?.msg || '复审失败');
  } finally {
    fixLoading.value = false;
  }
}
function aiHitKey(h: any) {
  return `${h.start}-${h.end}-${h.word}`;
}
async function probeAi() {
  aiProbing.value = true;
  try {
    const res: any = await request({
      url: '/business/ai/status', method: 'get', params: { probe: 1 }, timeout: 12000,
    });
    aiStatus.value = res.data;
    if (!res.data?.enabled) {
      aiEnabled.value = false;
      aiError.value = 'AI 未配置（后端未设置 DEEPSEEK_API_KEY）';
      return false;
    }
    if (!res.data?.reachable) {
      aiError.value = 'AI 未连接，规则审查与建议不受影响';
      return false;
    }
    aiError.value = '';
    return true;
  } catch {
    aiStatus.value = { enabled: true, model: 'DeepSeek', reachable: false };
    aiError.value = 'AI 未连接，规则审查与建议不受影响';
    return false;
  } finally {
    aiProbing.value = false;
  }
}
async function onAiToggle(v: any) {
  aiResult.value = null;
  aiError.value = '';
  aiAccepted.value = [];
  aiPolishResult.value = null;
  aiPolishError.value = '';
  if (!v) return;
  const ok = await probeAi();
  if (ok && result.value) runAiReview();
}
async function runAiReview() {
  if (!aiEnabled.value || aiLoading.value || !result.value) return;
  if (aiStatus.value && aiStatus.value.reachable === false) {
    aiError.value = 'AI 未连接，规则审查与建议不受影响';
    return;
  }
  aiLoading.value = true;
  aiError.value = '';
  aiResult.value = null;
  aiAccepted.value = [];
  try {
    const res: any = await request({
      url: '/business/ai/review', method: 'post', timeout: 90000,
      data: {
        content: reviewText.value,
        ruleHits: expHits.value.map((h: any) => ({ word: h.word, start: h.start, end: h.end })),
        similarContent: expSimilar.value?.content || '',
        similarId: expSimilar.value?.materialId || null,
      },
    });
    aiResult.value = res.data;
  } catch {
    aiError.value = 'AI 复查未完成（超时/未连接），规则审查与建议不受影响';
  } finally {
    aiLoading.value = false;
  }
}
async function retryAi() {
  const ok = await probeAi();
  if (ok) runAiReview();
}
function toggleAiAccept(h: any) {
  const k = aiHitKey(h);
  aiAccepted.value = aiAccepted.value.includes(k)
    ? aiAccepted.value.filter((x) => x !== k)
    : [...aiAccepted.value, k];
}
async function runAiFixDraft(auto = false) {
  if (aiPolishLoading.value || !fixText.value.trim()) return;
  if (!aiEnabled.value) return;
  if (aiStatus.value && aiStatus.value.reachable === false) {
    aiPolishError.value = 'AI 未连接，已保留规则模板稿';
    return;
  }
  aiPolishLoading.value = true;
  aiPolishError.value = '';
  aiPolishResult.value = null;
  try {
    const focus = [
      ...((aiResult.value?.hits || []).map((h: any) => h.word)),
      ...expHits.value.map((h: any) => h.word),
    ].filter(Boolean).join('、') || '按原文风险处理';
    const pol: any = await request({
      url: '/business/ai/polish', method: 'post', timeout: 120000,
      data: { content: reviewText.value, draft: fixText.value, focus, style: aiStyle.value },
    });
    const text = pol.data?.text || '';
    if (!text) throw new Error('empty');
    const prev: any = await request({
      url: '/business/engine/preview', method: 'post',
      data: {
        content: text,
        ownerId: reviewedMaterial.value?.ownerId || 1,
        materialId: reviewedMaterial.value?.materialId || null,
      },
    });
    const rv = prev.data;
    const pass = !!rv && rv.riskLevel === '低' && ((rv.explain?.hits) || []).length === 0;
    aiPolishResult.value = { text, review: rv, pass, auto };
    if (auto) {
      if (pass) {
        applyAiFix(text, rv, false);
      } else {
        aiPolishError.value = 'AI 建议稿未通过，已保留规则模板稿';
      }
    }
  } catch {
    aiPolishError.value = auto
      ? 'AI 建议稿生成失败，已保留规则模板稿'
      : 'AI 重写未完成（超时/未连接），规则建议稿保留';
  } finally {
    aiPolishLoading.value = false;
  }
}
function applyAiFix(text: string, review: any, scroll = true) {
  if (!review) return;
  const pass = review.riskLevel === '低' && ((review.explain?.hits) || []).length === 0;
  if (!pass) return;
  if (fixSource.value === 'rule') {
    ruleFixText.value = fixText.value;
    ruleFixDraft.value = fixDraft.value;
    ruleFixPlans.value = fixPlans.value.slice();
    ruleFixReview.value = fixReview.value;
  }
  const base = ruleFixPlans.value.length ? ruleFixPlans.value : fixPlans.value;
  const plans = base.filter((p: any) => p.category !== 'AI 建议稿');
  plans.push({
    round: 0, category: 'AI 建议稿', action: '最小改写', severity: '低',
    from: reviewText.value, to: text,
    reason: `AI ${aiScopeLabel.value}（${aiStyleLabel.value}），已通过现有引擎复审`,
    clause: '',
  });
  fixSource.value = 'ai';
  fixPlans.value = plans;
  fixDraft.value = text;
  fixText.value = text;
  fixDraftReview.value = review;
  fixReview.value = review;
  fixReviewedText.value = text;
  fixPassed.value = true;
  if (scroll) {
    nextTick(() => document.getElementById('sec-fix')?.scrollIntoView({ behavior: 'smooth', block: 'start' }));
  }
}
function adoptAiPolish() {
  if (!aiPolishResult.value?.pass) return;
  applyAiFix(aiPolishResult.value.text, aiPolishResult.value.review, true);
}
function useRuleFix() {
  if (!ruleFixText.value) return;
  fixSource.value = 'rule';
  fixText.value = ruleFixText.value;
  fixDraft.value = ruleFixDraft.value;
  fixReview.value = ruleFixReview.value;
  fixDraftReview.value = ruleFixReview.value;
  fixReviewedText.value = ruleFixText.value;
  fixPlans.value = ruleFixPlans.value.slice();
  fixPassed.value = !!ruleFixReview.value && ruleFixReview.value.riskLevel === '低'
    && ((ruleFixReview.value.explain?.hits) || []).length === 0;
}
function useAiFix() {
  if (!aiPolishResult.value?.pass) return;
  applyAiFix(aiPolishResult.value.text, aiPolishResult.value.review, true);
}
async function runReview() {
  if (!text.value.trim()) return;
  reset(false);
  running.value = true;
  reviewedText.value = text.value;
  reviewedMaterial.value = materialId.value ? materials.value.find((m) => m.materialId === materialId.value) || null : null;
  try {
    stepIndex.value = 0;

    // 2. 选定素材走既有任务审查；粘贴文案走直审（后端一键建素材+任务+审查）
    let eng: any;
    let queryTaskId: number;
    const picked = materialId.value ? materials.value.find((m) => m.materialId === materialId.value) : null;
    const unchanged = picked && text.value === (picked.content || '');
    if (materialId.value && unchanged && picked) {
      // 在库素材：无论有没有历史任务，都直接审查（后端无任务时自动建）
      eng = await request({ url: `/business/engine/reviewMaterial/${materialId.value}`, method: 'post' });
    } else {
      // 粘贴文案，或选中素材后又改了内容：按当前文本直审
      eng = await request({ url: '/business/engine/reviewText', method: 'post', data: { content: text.value, ownerId: picked?.ownerId || 1 } });
    }
    queryTaskId = eng.data?.taskId;
    if (!queryTaskId) {
      ElMessage.error('审查未返回任务号，请重试');
      return;
    }
    result.value = eng.data;
    activeTask.value = {
      ...(activeTask.value || {}),
      taskId: queryTaskId,
      materialId: picked?.materialId || reviewedMaterial.value?.materialId || materialId.value || null,
      status: '待复核',
      riskScore: eng.data?.riskScore,
    };
    // 领取任务详情：接单人、已保存的整改稿/附件/意见
    try {
      const tRes: any = await request({ url: `/business/reviewTask/${queryTaskId}`, method: 'get' });
      if (tRes?.data) {
        activeTask.value = { ...activeTask.value, ...tRes.data };
        attachments.value = parseAttachments(tRes.data.attachments);
        reviewComment.value = tRes.data.reviewComment || '';
      }
    } catch {
      // 任务详情不可用时仍可继续审查，提交前会再次校验
    }

    reviewedText.value = eng.data?.explain?.text || text.value;
    text.value = reviewedText.value;
    // 4. 拉当前轮违规、留痕与轮次
    await loadEvidence(queryTaskId);
    await loadRounds(queryTaskId);
    buildFix();
    beginPresentation();
    if (aiEnabled.value && aiStatus.value?.reachable) {
      runAiReview();
    }
  } catch (e: any) {
    ElMessage.error(e?.msg || '审查失败');
  } finally {
    running.value = false;
    done.value = true;
    loadingVio.value = false;
  }
}

function reset(clearText = true) {
  timers.forEach(clearTimeout);
  timers = [];
  clearRevealTimers();
  cancelAnimationFrame(scoreRaf);
  scanner.stop();
  running.value = false;
  done.value = false;
  stepIndex.value = 0;
  result.value = null;
  violations.value = [];
  traces.value = [];
  caps.value = [];
  litKeys.value = [];
  reveal.value = 0;
  displayScore.value = 0;
  scanChars.value = 0;
  scanPct.value = 0;
  scanElapsed.value = 0;
  skipReason.value = '';
  fixPlans.value = [];
  fixDraft.value = '';
  fixText.value = '';
  fixReviewedText.value = '';
  fixReview.value = null;
  fixDraftReview.value = null;
  fixRounds.value = [];
  fixGenerating.value = false;
  fixPassed.value = false;
  fixLoading.value = false;
  fixSource.value = 'rule';
  ruleFixText.value = '';
  ruleFixDraft.value = '';
  ruleFixPlans.value = [];
  ruleFixReview.value = null;
  aiLoading.value = false;
  aiResult.value = null;
  aiError.value = '';
  aiAccepted.value = [];
  aiPolishLoading.value = false;
  aiPolishResult.value = null;
  aiPolishError.value = '';
  activeHi.value = '';
  tryText.value = '';
  law.visible = false;
  humanDecisions.value = {};
  reviewComment.value = '';
  attachments.value = [];
  rounds.value = [];
  reviewDone.value = null;
  actionLog.value = [];
  if (clearText) {
    text.value = '';
    materialId.value = null;
    activeTask.value = null;
  }
}

/* ============ 合规审查报告导出（Word 兼容 .doc，可直接打印/归档） ============ */
function exportReport() {
  if (!result.value) return;
  const { html, filename } = buildComplianceReport({
    taskId: result.value.taskId || 'NA',
    reviewer: userStore.nickname || '合规复核员',
    reviewedText: reviewedText.value,
    materialId: reviewedMaterial.value?.materialId || null,
    materialType: reviewedMaterial.value?.type,
    riskScore: result.value.riskScore ?? 0,
    riskLevel: result.value.riskLevel,
    violations: violations.value,
    traces: traces.value
  });
  const blob = new Blob(['\ufeff' + html], { type: 'application/msword;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  setTimeout(() => URL.revokeObjectURL(url), 3000);
  ElMessage.success('合规报告已导出，可用 Word 打开或直接打印');
}

const totalElapsed = computed(() => traces.value.reduce((s: number, t: any) => s + (t.elapsedMs || 0), 0));
const levelColor = computed(() => {
  const l = result.value?.riskLevel;
  return l === '严重' ? '#fb7185' : l === '高' ? '#fb923c' : l === '中' ? '#e7b93c' : '#34d399';
});

function algoColor(type: string) {
  const map: Record<string, string> = {
    'AC自动机': 'rgba(34,211,238,.25)', '变体还原': 'rgba(139,92,246,.35)',
    'SimHash': 'rgba(52,211,153,.25)', 'BM25': 'rgba(96,165,250,.3)',
  };
  return map[type] || 'rgba(148,163,184,.3)';
}
function sevColor(s: string) {
  return s === '高' ? '#fb7185' : s === '中' ? '#e7b93c' : '#34d399';
}

async function loadTrace() {
  try {
    const res: any = await request({ url: '/business/stats/engineTrace', method: 'get' });
    trace.value = res.data || [];
  } catch {
    trace.value = [];
  }
}

function onStage() {
  safePush(router, '/complianceCenter/reviewTrace');
}
const hasWorkflow = computed(() => canOpen(router, '/mine/workflow'));
function goWorkflow() {
  safePush(router, '/mine/workflow');
}

onMounted(async () => {
  await loadMaterials();
  loadTasks();
  loadAnchors();
  loadTrace();
});

onBeforeUnmount(() => {
  scanner.stop();
  clearRevealTimers();
  cancelAnimationFrame(scoreRaf);
});
</script>

<style lang="scss" scoped>
.wb-page { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 6fr); gap: 14px; align-items: start; }
.wb-engine, .wb-flow, .wb-evidence { grid-column: 1 / -1; }
.wb-left, .wb-right { min-width: 0; }
.wb-left { position: sticky; top: 78px; align-self: start; }
.wb-right { overflow: hidden; scroll-margin-top: 78px; }
.wb-evidence { min-width: 0; scroll-margin-top: 78px; }

.ev-grid {
  display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); column-gap: 0;
  grid-template-areas: "list list" "score trace" "law law" "sim sim" "fix fix" "handle handle" "ai ai" "report report";
}
#sec-list { grid-area: list; padding-right: 0; }
#sec-score { grid-area: score; }
#sec-trace { grid-area: trace; }
#sec-law { grid-area: law; }
#sec-sim { grid-area: sim; }
#sec-fix { grid-area: fix; padding: 14px 0; }
#sec-handle { grid-area: handle; padding: 14px 0; }
#sec-ai { grid-area: ai; padding: 14px 0; }
.ev-grid .exp-sec { margin: 0; padding: 14px 26px 14px 0; }
.ev-grid .exp-sec:first-of-type { padding-top: 2px; border-top: none; }
.ev-grid #sec-trace { border-left: 1px dashed var(--line-soft); padding-left: 26px; padding-right: 0; }
.ev-grid #sec-law, .ev-grid #sec-sim { padding: 14px 0; }
.law-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 10px; }
.law-grid .clause { margin-bottom: 0; }
.report-bar { grid-area: report; }

@media (max-width: 1100px) {
  .wb-page { grid-template-columns: 1fr; }
  .wb-left { position: static; }
  .ev-grid { grid-template-columns: 1fr; grid-template-areas: "list" "score" "trace" "law" "sim" "fix" "handle" "ai" "report"; }
  .ev-grid .exp-sec { padding: 14px 0; }
  .ev-grid #sec-trace { border-left: none; padding-left: 0; }
}

.panel { border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 16px 18px; }
.panel-head { margin-bottom: 14px; }
.panel-title { font-size: 14.5px; font-weight: 700; color: var(--text); display: block; }
.panel-sub { font-size: 11.5px; color: var(--faint); }

.wb-select { width: 100%; margin-bottom: 10px; }
.wb-text :deep(textarea) { background: var(--input-bg); border-color: var(--input-border); color: var(--text); font-size: 13px; line-height: 1.8; }
.wb-actions { margin: 12px 0 4px; display: flex; gap: 10px; }
.wb-clear.is-disabled { color: var(--mut) !important; border-color: var(--line-soft) !important; background: transparent !important; }
.demo-picks { display: flex; flex-wrap: wrap; align-items: center; gap: 6px; margin-top: 12px; padding-top: 10px; border-top: 1px dashed var(--line-soft); }
.dp-label { font-size: 10px; letter-spacing: .14em; color: var(--faint); }
.demo-picks button {
  font-size: 10.5px; padding: 3px 9px; border-radius: 999px; border: 1px solid var(--line-soft);
  background: var(--input-bg); color: var(--sub); cursor: pointer; transition: border-color .15s, color .15s;
}
.demo-picks button:hover { border-color: var(--accent); color: var(--accent-t); }
.dp-tip { font-size: 9.5px; color: var(--faint); margin-left: auto; }

.steps { display: none; flex-direction: column; gap: 8px; margin-top: 16px; }
.steps.show { display: flex; }
.step { display: flex; align-items: center; gap: 8px; font-size: 12.5px; color: var(--faint); transition: color .3s; }
.step-dot {
  width: 20px; height: 20px; border-radius: 50%; display: inline-flex; align-items: center; justify-content: center;
  border: 1px solid var(--line); font-size: 11px; font-style: normal; background: var(--input-bg); color: var(--mut);
}
.step.active { color: var(--accent-t); }
.step.active .step-dot { border-color: var(--accent); box-shadow: 0 0 8px var(--a25, rgba(34,211,238,.25)); }
.step.done { color: var(--sub); }
.step.done .step-dot { background: var(--a10, rgba(34,211,238,.1)); color: var(--accent-t); border-color: var(--a25, rgba(34,211,238,.25)); }

.score-board {
  border-radius: 12px; border: 1px solid var(--line-soft);
  background: linear-gradient(135deg, color-mix(in srgb, var(--sc) 12%, transparent), transparent 70%), var(--panel2, var(--panel));
  padding: 18px 22px; margin-bottom: 14px; display: flex; align-items: baseline; gap: 16px; flex-wrap: wrap;
  border-left: 3px solid var(--sc);
}
.score-num { font-size: 42px; font-weight: 800; color: var(--sc); font-variant-numeric: tabular-nums; }
.score-num small { font-size: 14px; font-weight: 400; margin-left: 4px; }
.score-level { font-size: 15px; font-weight: 700; color: var(--sc); }
.score-meta { font-size: 12px; color: var(--mut); margin-left: auto; }

.vio-table { margin-bottom: 12px; width: 100%; }
.vio-table :deep(.el-table__inner-wrapper) { background: transparent; }

.rule-cell { font-size: 11.5px; color: var(--mut); }
.no-hit { margin: 4px 0 12px; padding: 10px 12px; border-radius: 9px; font-size: 12.5px; line-height: 1.7;
  color: var(--mut); background: var(--input-bg, rgba(2,6,23,.4)); border: 1px dashed var(--line-soft); }
.no-hit b { color: var(--accent-t); }
.trace-list { display: flex; flex-direction: column; gap: 6px; }
.report-bar {
  margin-top: 14px; padding-top: 12px; border-top: 1px dashed var(--line-soft);
  display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap;
}
.report-tip { font-size: 11.5px; color: var(--faint); }
.trace-item {
  display: flex; align-items: center; gap: 10px; font-size: 12px; padding: 6px 10px;
  border-radius: 8px; background: var(--input-bg, rgba(2,6,23,.4)); color: var(--mut);
}
.trace-step { color: var(--accent-t); font-weight: 600; width: 64px; flex-shrink: 0; }
.trace-out { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.trace-ms { font-variant-numeric: tabular-nums; color: var(--faint); }


/* ===== 可解释审查 ===== */
.anchors { display: flex; gap: 6px; flex-wrap: wrap; margin: -2px 0 10px; }
.anchor { padding: 4px 11px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--input-bg); color: var(--sub); font-size: 11.5px; cursor: pointer; }
.anchor:hover { border-color: var(--accent); color: var(--accent-t); }
.exp-sec { padding: 13px 0; border-top: 1px dashed var(--line-soft); scroll-margin-top: 84px; }
.exp-sec:first-of-type { border-top: none; padding-top: 2px; }
.sec-head { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 9px; flex-wrap: wrap; }
.sec-head .t { font-size: 13.5px; font-weight: 700; color: var(--text); }
.sec-head .s { font-size: 10.5px; color: var(--faint); }
.hit-text { padding: 11px 13px; border-radius: 10px; background: var(--input-bg); font-size: 13px; line-height: 2.05; color: var(--text); max-height: 200px; overflow: auto; white-space: pre-wrap; word-break: break-word; }
.hit-text.empty { color: var(--mut); }
.hit { border-radius: 3px; padding: 0 1px; cursor: pointer; transition: background .15s, box-shadow .15s; }
.hit[data-sev='高'] { background: rgba(251, 113, 133, .3); box-shadow: inset 0 -2px 0 var(--rose, #fb7185); }
.hit[data-sev='中'] { background: rgba(231, 185, 60, .28); box-shadow: inset 0 -2px 0 var(--gold, #e7b93c); }
.hit[data-sev='低'] { background: rgba(52, 211, 153, .26); box-shadow: inset 0 -2px 0 var(--emerald, #34d399); }
.hit:hover { filter: brightness(1.12); }
.hit.flash { animation: hitFlash 1.3s ease; }
@keyframes hitFlash {
  0%, 100% { box-shadow: inset 0 -2px 0 currentColor; }
  30% { box-shadow: 0 0 0 3px color-mix(in srgb, var(--accent) 40%, transparent), inset 0 -2px 0 currentColor; background: color-mix(in srgb, var(--accent) 30%, transparent); }
}
.pass { display: block; margin-top: 8px; color: var(--emerald, #34d399); font-size: 12.5px; }
.pass.warn { color: var(--gold, #e7b93c); }
.hit-legend { display: flex; align-items: center; gap: 12px; margin-top: 7px; font-size: 10.5px; color: var(--faint); }
.hit-legend i { display: inline-block; width: 7px; height: 7px; border-radius: 2px; margin-right: 4px; vertical-align: middle; }
.hit-legend .sev-h { background: var(--rose, #fb7185); }
.hit-legend .sev-m { background: var(--gold, #e7b93c); }
.hit-legend .sev-l { background: var(--emerald, #34d399); }
.hit-legend .hl-total { margin-left: auto; }

.variant-box { margin-top: 10px; padding: 10px 12px; border-radius: 10px; border: 1px dashed var(--line-soft); background: color-mix(in srgb, var(--purple, #a78bfa) 4%, var(--panel)); }
.vb-head { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; font-size: 12px; font-weight: 600; color: var(--text); margin-bottom: 7px; }
.vb-head span { font-size: 10px; font-weight: 400; color: var(--faint); }
.vb-row { display: flex; align-items: center; gap: 8px; font-size: 11.5px; padding: 4px 0; color: var(--mut); }
.vb-row b { color: var(--rose, #fb7185); font-weight: 600; }
.vb-row i { font-style: normal; color: var(--faint); }
.vb-row span { color: var(--accent-t); font-weight: 600; }
.vb-row em { font-style: normal; color: var(--faint); font-size: 10.5px; }
.vb-try { margin-top: 8px; }
.vb-out { display: flex; flex-wrap: wrap; align-items: center; gap: 6px; margin-top: 6px; }
.vb-chip { font-size: 10.5px; padding: 2px 8px; border-radius: 999px; background: color-mix(in srgb, var(--purple, #a78bfa) 14%, transparent); color: var(--purple, #a78bfa); }
.vb-norm { font-size: 10.5px; color: var(--mut); }
.vb-examples { display: flex; gap: 6px; margin-top: 6px; }
.vb-examples button { font-size: 10.5px; padding: 2px 8px; border-radius: 999px; border: 1px solid var(--line-soft); background: transparent; color: var(--faint); cursor: pointer; }
.vb-examples button:hover { color: var(--accent-t); border-color: var(--accent); }

.score-parts { display: flex; flex-direction: column; gap: 7px; }
.sp-row { display: grid; grid-template-columns: 88px minmax(0, 1fr) 52px 54px; gap: 8px; align-items: center; }
.sp-name { font-size: 11.5px; color: var(--sub); }
.sp-track { height: 7px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.sp-track i { display: block; height: 100%; border-radius: 999px; opacity: .9; }
.sp-val { font-size: 11.5px; text-align: right; color: var(--text); font-variant-numeric: tabular-nums; }
.sp-detail { font-size: 10px; text-align: right; color: var(--faint); font-variant-numeric: tabular-nums; }
.sp-foot { margin-top: 9px; font-size: 10.5px; color: var(--faint); }
.sp-foot b { color: var(--text); }

.clause { position: relative; border-radius: 10px; border: 1px solid var(--line-soft); border-left: 3px solid var(--accent); background: var(--input-bg); padding: 9px 12px 11px; margin-bottom: 8px; cursor: pointer; transition: border-color .15s, transform .15s; }
.clause:hover { transform: translateY(1px); border-color: var(--accent); }
.cl-head { display: flex; align-items: baseline; gap: 7px; }
.cl-head b { font-size: 12px; color: var(--text); }
.cl-head i { font-style: normal; font-size: 10.5px; color: var(--accent-t); }
.cl-match { margin-left: auto; font-size: 11px; font-weight: 700; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.cl-text { margin: 5px 0 6px; font-size: 11.5px; line-height: 1.7; color: var(--mut); display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.cl-foot { display: flex; justify-content: space-between; gap: 8px; align-items: center; }
.cl-words { font-size: 10px; color: var(--faint); }
.cl-words em { font-style: normal; color: var(--rose, #fb7185); margin-right: 2px; }
.cl-case { font-size: 10px; color: var(--faint); max-width: 46%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.cl-bar { margin-top: 7px; height: 3px; border-radius: 999px; background: var(--panel); overflow: hidden; }
.cl-bar i { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--a40), var(--accent)); }

.sim-grid { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 8px; }
.sim-col { border-radius: 9px; background: var(--input-bg); padding: 8px 10px; min-width: 0; }
.sim-h { font-size: 10.5px; color: var(--faint); margin-bottom: 4px; }
.sim-col p { margin: 0; max-height: 150px; overflow: auto; font-size: 11.5px; line-height: 1.9; color: var(--mut); }
.sim-col p .same { color: var(--faint); }
.sim-col p .diff { color: var(--text); background: rgba(231, 185, 60, .18); border-radius: 2px; padding: 0 1px; }

/* ===== 整改建议 ===== */
.fix-badge {
  display: inline-block; margin-left: 7px; padding: 1px 6px; border-radius: 4px;
  border: 1px solid color-mix(in srgb, var(--accent) 40%, transparent);
  background: color-mix(in srgb, var(--accent) 8%, transparent);
  font-size: 8.5px; font-style: normal; font-weight: 600; letter-spacing: .06em; color: var(--accent-t);
  vertical-align: 1px;
}
.fix-gate {
  display: inline-flex; align-items: center; margin-left: 6px; padding: 1px 6px; border-radius: 4px;
  border: 1px solid var(--line-soft); font-size: 8.5px; font-style: normal; font-weight: 600;
  letter-spacing: .04em; color: var(--faint); vertical-align: 1px;
}
.fix-gate.ok {
  color: var(--accent-t); border-color: color-mix(in srgb, var(--accent) 40%, transparent);
  background: color-mix(in srgb, var(--accent) 8%, transparent);
}
.fix-gate.bad {
  color: var(--rose, #fb7185); border-color: rgba(251, 113, 133, .35);
  background: rgba(251, 113, 133, .08);
}
.fix-loading {
  display: flex; align-items: center; gap: 8px; padding: 12px 14px; border-radius: 9px;
  border: 1px dashed var(--line-soft); background: var(--input-bg); font-size: 11.5px; color: var(--mut);
}
.fix-loading i {
  width: 9px; height: 9px; border-radius: 50%;
  border: 2px solid color-mix(in srgb, var(--accent) 28%, transparent);
  border-top-color: var(--accent); animation: fixSpin .8s linear infinite;
}
.fp-round {
  padding: 0 4px; border-radius: 3px; border: 1px solid var(--line-soft);
  font-family: ui-monospace, Consolas, monospace; font-size: 8.5px; color: var(--faint);
}
.fix-rounds { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
.fr-chip {
  padding: 2px 6px; border-radius: 4px; border: 1px solid var(--line-soft); background: var(--input-bg);
  font-family: ui-monospace, Consolas, monospace; font-size: 9px; color: var(--faint);
}
.fr-chip.ok { color: var(--accent-t); border-color: color-mix(in srgb, var(--accent) 35%, transparent); }
@keyframes fixSpin { to { transform: rotate(360deg); } }
.fix-plans { display: flex; flex-direction: column; gap: 7px; }
.fix-plan {
  display: flex; gap: 10px; padding: 9px 11px; border-radius: 9px;
  border: 1px solid var(--line-soft); background: var(--input-bg);
}
.fix-plan[data-sev='高'] { border-left: 2px solid var(--rose, #fb7185); }
.fix-plan[data-sev='中'] { border-left: 2px solid var(--gold, #e7b93c); }
.fix-plan[data-sev='低'] { border-left: 2px solid var(--emerald, #34d399); }
.fp-sev { flex-shrink: 0; padding-top: 1px; font-size: 10px; font-weight: 700; color: var(--gold, #e7b93c); }
.fix-plan[data-sev='高'] .fp-sev { color: var(--rose, #fb7185); }
.fix-plan[data-sev='低'] .fp-sev { color: var(--emerald, #34d399); }
.fp-body { flex: 1; min-width: 0; }
.fp-head { display: flex; align-items: baseline; gap: 8px; flex-wrap: wrap; }
.fp-head b { font-size: 12px; color: var(--text); }
.fp-action {
  font-size: 9.5px; padding: 1px 6px; border-radius: 4px;
  background: color-mix(in srgb, var(--accent) 10%, transparent); color: var(--accent-t);
}
.fp-clause { margin-left: auto; font-size: 10px; color: var(--faint); }
.fp-change { display: flex; align-items: flex-start; gap: 7px; flex-wrap: wrap; margin-top: 4px; font-size: 11px; line-height: 1.6; }
.fp-old { color: var(--rose, #fb7185); text-decoration: line-through; }
.fp-new { color: var(--emerald, #34d399); }
.fp-change i { font-style: normal; color: var(--faint); }
.fp-reason { margin-top: 3px; font-size: 10.5px; color: var(--mut); }

.fix-empty {
  padding: 12px 14px; border-radius: 9px; border: 1px dashed var(--line-soft);
  background: var(--input-bg); font-size: 12px; line-height: 1.7; color: var(--mut);
}
.fix-empty b { color: var(--accent-t); }

.fix-cols { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 10px; margin-top: 10px; }
.fix-col { border: 1px solid var(--line-soft); border-radius: 9px; background: var(--input-bg); padding: 8px 10px; min-width: 0; }
.fix-col-h { display: flex; justify-content: space-between; gap: 8px; margin-bottom: 5px; font-size: 10px; color: var(--faint); }
.fix-col-h span { font-size: 9.5px; }
.fix-col p { margin: 0; max-height: 150px; overflow: auto; font-size: 11.5px; line-height: 1.9; color: var(--mut); white-space: pre-wrap; word-break: break-word; }
.fix-col .same { color: var(--faint); }
.fix-col.old .diff { color: var(--rose, #fb7185); text-decoration: line-through; background: rgba(251, 113, 133, .12); border-radius: 2px; padding: 0 1px; }
.fix-col.new .diff { color: var(--emerald, #34d399); background: rgba(52, 211, 153, .12); border-radius: 2px; padding: 0 1px; }

.fix-edit { margin-top: 10px; }
.fe-head { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-bottom: 5px; font-size: 11px; color: var(--sub); }
.fix-textarea :deep(textarea) { font-size: 12px; line-height: 1.8; background: var(--input-bg); border-color: var(--input-border); color: var(--text); }
.fix-actions { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; margin-top: 8px; }
.fix-hint { font-size: 10px; color: var(--faint); }
.fix-result {
  display: flex; align-items: center; gap: 10px; flex-wrap: wrap; margin-top: 9px;
  padding: 8px 11px; border-radius: 8px; border: 1px solid var(--line-soft);
  background: var(--input-bg); border-left: 3px solid var(--fsc, var(--accent));
}
.fix-result.stale { opacity: .55; }
.fr-label { font-size: 9.5px; letter-spacing: .14em; color: var(--faint); }
.fr-score { font-size: 14px; font-weight: 800; color: var(--fsc, var(--accent)); }
.fr-note { font-size: 10.5px; color: var(--mut); }
.fr-note.ok { color: var(--accent-t); }
.fr-note.warn { color: var(--gold, #e7b93c); }
.fr-stale { margin-left: auto; font-size: 10px; color: var(--rose, #fb7185); }

.fix-src { margin-left: 6px; font-size: 10px; }

/* 证据链整体字号 +1（用户反馈偏小） */
/* ===== 复核任务链 / 人工判定 / 处置台 ===== */
.wb-flow {
  display: flex; justify-content: space-between; align-items: center; gap: 14px; flex-wrap: wrap; padding: 12px 18px;
}
.flow-left { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; min-width: 0; }
.flow-title { font-size: 11.5px; font-weight: 700; letter-spacing: .08em; color: var(--mut); white-space: nowrap; }
.flow-steps { display: flex; align-items: center; gap: 5px; flex-wrap: wrap; }
.flow-step {
  display: inline-flex; align-items: center; gap: 6px; font-size: 11.5px; color: var(--faint);
  padding: 3px 8px; border-radius: 999px; border: 1px solid transparent; white-space: nowrap;
}
.flow-step i {
  width: 17px; height: 17px; border-radius: 50%; display: grid; place-items: center;
  font-style: normal; font-size: 10px; border: 1px solid var(--line-soft); color: var(--faint);
}
.flow-step.done { color: var(--emerald-t); background: var(--emerald-bg); }
.flow-step.done i { background: var(--emerald, #34d399); color: #04231a; border-color: var(--emerald, #34d399); }
.flow-step.active { color: var(--accent-t); border-color: var(--accent); background: var(--a10); }
.flow-step.active i { border-color: var(--accent); color: var(--accent-t); }
.flow-right { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.flow-task { display: flex; align-items: center; gap: 8px; font-size: 11.5px; color: var(--sub); flex-wrap: wrap; }
.flow-task b { color: var(--text); font-size: 12px; }
.flow-task em { font-style: normal; color: var(--emerald-t); font-size: 11px; }
.flow-task em.warn { color: var(--orange); }
.flow-task.mut { color: var(--faint); }
.human-bar {
  display: flex; align-items: center; gap: 10px; padding: 7px 10px; margin-bottom: 8px;
  border: 1px dashed var(--line-soft); border-radius: 8px; font-size: 11.5px; color: var(--mut); flex-wrap: wrap;
}
.hb-label { font-weight: 700; color: var(--sub); }
.hb-ok { color: var(--rose); }
.hb-bad { color: var(--emerald-t); }
.hb-wait { color: var(--orange); }
.judge { display: flex; gap: 4px; justify-content: center; }
.judge button {
  border: 1px solid var(--line-soft); background: transparent; color: var(--mut);
  font-size: 11px; border-radius: 6px; padding: 2px 7px; cursor: pointer; transition: all .15s;
}
.judge button.on:first-child { background: var(--rose-bg); color: var(--rose); border-color: var(--rose); }
.judge button.on:last-child { background: var(--emerald-bg); color: var(--emerald-t); border-color: var(--emerald, #34d399); }
.handle-badge {
  font-style: normal; font-size: 10px; margin-left: 8px; padding: 1px 7px; border-radius: 999px;
  background: var(--a10); color: var(--accent-t); border: 1px solid var(--accent); vertical-align: 1px;
}
.round-bar {
  display: flex; align-items: center; gap: 7px; flex-wrap: wrap; padding: 8px 10px; margin-bottom: 10px;
  border: 1px solid var(--line-soft); border-radius: 9px; background: var(--panel2, var(--panel));
}
.rb-title { font-size: 10.5px; font-weight: 700; letter-spacing: .08em; color: var(--mut); white-space: nowrap; }
.rb-chip {
  display: inline-flex; align-items: center; gap: 5px; border: 1px solid var(--line-soft);
  background: transparent; color: var(--mut); border-radius: 999px; padding: 3px 9px; font-size: 11px; cursor: pointer;
}
.rb-chip b { color: var(--text); font-weight: 700; }
.rb-chip em { font-style: normal; font-size: 9.5px; color: var(--faint); }
.rb-chip.active { border-color: var(--accent); background: var(--a10); color: var(--accent-t); }
.rb-chip.archive { border-color: var(--emerald, #34d399); background: var(--emerald-bg); color: var(--emerald-t); }
.rb-chip.reject { border-color: var(--rose); background: var(--rose-bg); color: var(--rose); }
.rb-current { margin-left: auto; font-size: 10.5px; color: var(--faint); }
.rb-original { margin-left: 4px; }
.round-dw { padding: 8px 4px; }
.rd-kind { font-size: 10.5px; letter-spacing: .08em; color: var(--mut); }
.round-dw h3 { margin: 8px 0 6px; font-size: 18px; color: var(--text); }
.round-dw h3 small { font-size: 11px; color: var(--mut); margin-left: 6px; }
.rd-meta { display: flex; gap: 12px; flex-wrap: wrap; font-size: 11.5px; color: var(--mut); }
.rd-content { margin-top: 14px; padding: 12px 14px; border: 1px solid var(--line-soft); border-radius: 9px; background: var(--panel2, var(--panel)); font-size: 12.5px; line-height: 1.75; color: var(--sub); white-space: pre-wrap; }
.rd-tip { margin-top: 12px; font-size: 11px; color: var(--faint); }
.hc-current {
  margin-top: 8px; display: inline-flex; align-items: center; gap: 7px; font-size: 10.5px;
  color: var(--accent-t); background: var(--a10); border: 1px solid var(--accent); border-radius: 999px; padding: 2px 9px;
}
.hc-current b { color: var(--text); }
.handle-meta { display: flex; gap: 16px; flex-wrap: wrap; font-size: 11.5px; color: var(--mut); margin-bottom: 10px; }
.handle-meta b { color: var(--text); }
.handle-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 10px; }
.handle-card { border: 1px solid var(--line-soft); border-radius: 10px; background: var(--panel2, var(--panel)); padding: 12px; min-width: 0; }
.hc-head { font-size: 12.5px; font-weight: 700; color: var(--text); display: flex; justify-content: space-between; gap: 8px; flex-wrap: wrap; }
.hc-head em { font-style: normal; font-size: 11px; color: var(--faint); font-weight: 400; }
.hc-sub { margin-top: 6px; font-size: 11px; line-height: 1.55; color: var(--faint); }
.hc-actions { margin-top: 9px; display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.hc-draft {
  margin-top: 8px; font-size: 11.5px; line-height: 1.55; color: var(--sub); max-height: 74px; overflow: auto;
  padding: 7px 9px; border-radius: 7px; background: var(--a10); border-left: 2px solid var(--accent); white-space: pre-wrap;
}
.hc-tip { font-size: 10.5px; color: var(--faint); }
.handle-upload, .handle-upload :deep(.el-upload) { display: inline-flex; }
.handle-comment :deep(textarea) { font-size: 12px; }
.attach-list { margin-top: 8px; display: flex; flex-direction: column; gap: 5px; }
.attach-item { display: flex; align-items: center; gap: 8px; font-size: 11px; color: var(--mut); }
.attach-item a { color: var(--accent-t); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.attach-item span { color: var(--faint); }
.handle-bar { margin-top: 11px; display: flex; align-items: center; gap: 9px; flex-wrap: wrap; }
.handle-gate { font-size: 11px; color: var(--orange); }
.handle-gate.ok { color: var(--emerald-t); }
.handle-spacer { flex: 1; }
.handle-tip { margin-top: 8px; font-size: 11px; color: var(--orange); }
.handle-done { border: 1px solid var(--line-soft); border-radius: 10px; padding: 13px 15px; background: var(--panel2, var(--panel)); }
.handle-done.ok { border-color: var(--emerald, #34d399); background: var(--emerald-bg); }
.handle-done.bad { border-color: var(--rose); background: var(--rose-bg); }
.hd-main { display: flex; gap: 12px; align-items: baseline; flex-wrap: wrap; }
.hd-main b { font-size: 14px; color: var(--text); }
.hd-main span { font-size: 11.5px; color: var(--mut); }
.handle-done p { margin: 7px 0 0; font-size: 12px; line-height: 1.6; color: var(--sub); }
.hd-time { display: block; margin-top: 6px; font-size: 10.5px; color: var(--faint); }
.handle-timeline { margin-top: 12px; border-top: 1px dashed var(--line-soft); padding-top: 10px; }
.tl-title { font-size: 11px; font-weight: 700; color: var(--mut); margin-bottom: 7px; }
.tl-item { display: grid; grid-template-columns: 14px 110px minmax(0, 1fr) 120px; gap: 6px; align-items: baseline; font-size: 11px; color: var(--mut); padding: 3px 0; }
.tl-item i { width: 6px; height: 6px; border-radius: 50%; background: var(--accent); box-shadow: 0 0 6px var(--accent); }
.tl-item b { color: var(--sub); }
.tl-item span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.tl-item em { font-style: normal; font-size: 10.5px; color: var(--faint); text-align: right; }
.queue-head { display: flex; align-items: center; justify-content: space-between; font-size: 12px; color: var(--sub); margin-bottom: 6px; }
.queue-tip { font-size: 11px; line-height: 1.55; color: var(--faint); margin-bottom: 12px; }
.queue-empty { text-align: center; font-size: 12px; color: var(--faint); padding: 36px 0; }
.queue-list { display: flex; flex-direction: column; gap: 10px; }
.queue-card { border: 1px solid var(--line-soft); border-radius: 10px; background: var(--panel2, var(--panel)); padding: 12px 14px; }
.queue-card.mine { border-color: var(--accent); }
.qc-top { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.qc-top b { font-size: 12.5px; color: var(--text); }
.qc-risk { font-size: 10.5px; border-radius: 5px; padding: 1px 7px; background: var(--chip-bg); color: var(--mut); }
.qc-risk.hi { background: var(--rose-bg); color: var(--rose); }
.qc-risk.mid { background: var(--orange-bg); color: var(--orange); }
.qc-risk.lo { background: var(--emerald-bg); color: var(--emerald-t); }
.qc-assignee { margin-left: auto; font-style: normal; font-size: 10.5px; color: var(--emerald-t); }
.qc-assignee.wait { color: var(--faint); }
.qc-content { margin-top: 8px; font-size: 12px; line-height: 1.55; color: var(--sub); display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.qc-meta { margin-top: 7px; display: flex; justify-content: space-between; gap: 10px; font-size: 10.5px; color: var(--faint); flex-wrap: wrap; }
.qc-foot { margin-top: 9px; display: flex; align-items: center; justify-content: space-between; gap: 10px; }
.qc-status { font-size: 10.5px; color: var(--orange); }
.qc-status.done { color: var(--emerald-t); }
@media (max-width: 1100px) { .handle-grid { grid-template-columns: 1fr; } }
@media (max-width: 760px) { .flow-left, .flow-right { width: 100%; } .flow-right { justify-content: space-between; } .tl-item { grid-template-columns: 14px 90px minmax(0, 1fr); } .tl-item em { display: none; } }

.wb-evidence .sec-head .t { font-size: 14.5px; }
.wb-evidence .sec-head .s { font-size: 11px; }
.wb-evidence .vio-table { font-size: 12.5px; }
.wb-evidence .vio-table :deep(.el-table__cell) { font-size: 12.5px; }
.wb-evidence .rule-cell { font-size: 12.5px; }
.wb-evidence .sp-name, .wb-evidence .sp-val { font-size: 12.5px; }
.wb-evidence .sp-detail { font-size: 11px; }
.wb-evidence .sp-foot { font-size: 11.5px; }
.wb-evidence .trace-item, .wb-evidence .trace-step { font-size: 13px; }
.wb-evidence .trace-ms { font-size: 12px; }
.wb-evidence .cl-head b { font-size: 13px; }
.wb-evidence .cl-text { font-size: 12.5px; }
.wb-evidence .cl-head i, .wb-evidence .cl-match { font-size: 11.5px; }
.wb-evidence .cl-words, .wb-evidence .cl-case { font-size: 11px; }
.wb-evidence .sim-h { font-size: 11.5px; }
.wb-evidence .sim-col p { font-size: 12.5px; }
.wb-evidence .fp-head b { font-size: 13px; }
.wb-evidence .fp-change { font-size: 12px; }
.wb-evidence .fp-reason { font-size: 11.5px; }
.wb-evidence .fix-col-h { font-size: 11px; }
.wb-evidence .fix-col p { font-size: 12.5px; }
.wb-evidence .fix-textarea :deep(textarea) { font-size: 13px; }
.wb-evidence .fr-label, .wb-evidence .fr-note, .wb-evidence .fr-stale { font-size: 11px; }
.wb-evidence .fr-score { font-size: 15px; }
.wb-evidence .ai-head b { font-size: 13px; }
.wb-evidence .ai-reason { font-size: 11.5px; }
.wb-evidence .ai-note, .wb-evidence .ai-sim { font-size: 11.5px; }
.wb-evidence .ai-polish-result p { font-size: 12.5px; }
.wb-evidence .hc-head { font-size: 13px; }
.wb-evidence .hc-sub, .wb-evidence .hc-draft { font-size: 11.5px; }
.wb-evidence .handle-comment :deep(textarea) { font-size: 12.5px; }
.wb-evidence .attach-item, .wb-evidence .tl-item { font-size: 11.5px; }
.wb-evidence .handle-meta { font-size: 12px; }

@media (max-width: 900px) { .fix-cols { grid-template-columns: 1fr; } }

/* ===== AI 辅助 ===== */
.wb-engine-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; flex-wrap: wrap; }
.wb-engine-title { min-width: 0; }
.ai-switch { display: flex; align-items: center; gap: 7px; font-size: 10.5px; color: var(--mut); }
.ai-dot { width: 7px; height: 7px; border-radius: 50%; background: var(--line); flex-shrink: 0; }
.ai-dot.ok { background: var(--emerald, #34d399); box-shadow: 0 0 8px color-mix(in srgb, var(--emerald, #34d399) 55%, transparent); }
.ai-dot.bad { background: var(--rose, #fb7185); }
.ai-dot.wait { background: var(--gold, #e7b93c); animation: capPulse 1s ease-in-out infinite; }
.ai-label { white-space: nowrap; }
.ai-model { font-family: ui-monospace, Consolas, monospace; font-size: 9px; color: var(--faint); }
.ai-state { font-size: 9.5px; color: var(--rose, #fb7185); }
.ai-badge {
  display: inline-block; margin-left: 7px; padding: 1px 6px; border-radius: 4px;
  border: 1px solid color-mix(in srgb, var(--purple, #a78bfa) 45%, transparent);
  background: color-mix(in srgb, var(--purple, #a78bfa) 9%, transparent);
  font-size: 8.5px; font-style: normal; font-weight: 600; letter-spacing: .05em; color: var(--purple, #a78bfa);
  vertical-align: 1px;
}
.ai-loading, .ai-error {
  display: flex; align-items: center; gap: 8px; padding: 10px 12px; border-radius: 8px;
  border: 1px dashed var(--line-soft); background: var(--input-bg); font-size: 11.5px; color: var(--mut);
}
.ai-loading i {
  width: 9px; height: 9px; border-radius: 50%; flex-shrink: 0;
  border: 2px solid color-mix(in srgb, var(--purple, #a78bfa) 25%, transparent);
  border-top-color: var(--purple, #a78bfa); animation: fixSpin .8s linear infinite;
}
.ai-error { color: var(--gold, #e7b93c); border-style: solid; }
.ai-hits { display: flex; flex-direction: column; gap: 7px; }
.ai-hit { display: flex; gap: 10px; padding: 9px 11px; border-radius: 9px; border: 1px solid var(--line-soft); background: var(--input-bg); }
.ai-hit[data-sev='高'] { border-left: 2px solid var(--rose, #fb7185); }
.ai-hit[data-sev='中'] { border-left: 2px solid var(--gold, #e7b93c); }
.ai-hit[data-sev='低'] { border-left: 2px solid var(--emerald, #34d399); }
.ai-hit.accepted { border-color: color-mix(in srgb, var(--accent) 40%, var(--line-soft)); background: color-mix(in srgb, var(--accent) 4%, var(--input-bg)); }
.ai-sev { flex-shrink: 0; padding-top: 1px; font-size: 10px; font-weight: 700; color: var(--gold, #e7b93c); }
.ai-hit[data-sev='高'] .ai-sev { color: var(--rose, #fb7185); }
.ai-hit[data-sev='低'] .ai-sev { color: var(--emerald, #34d399); }
.ai-body { flex: 1; min-width: 0; }
.ai-head { display: flex; align-items: baseline; gap: 8px; flex-wrap: wrap; }
.ai-head b { font-size: 12px; color: var(--text); }
.ai-word { font-size: 11px; color: var(--rose, #fb7185); }
.ai-conf { margin-left: auto; font-size: 9.5px; color: var(--faint); }
.ai-reason { margin-top: 3px; font-size: 10.5px; line-height: 1.6; color: var(--mut); }
.ai-empty { padding: 10px 12px; border-radius: 8px; border: 1px dashed var(--line-soft); font-size: 11.5px; color: var(--mut); }
.ai-sim { margin-top: 9px; padding: 8px 11px; border-radius: 8px; background: var(--input-bg); font-size: 11px; color: var(--mut); }
.ai-sim b { color: var(--purple, #a78bfa); }
.ai-sim span { margin-left: 6px; font-size: 9.5px; color: var(--faint); }
.ai-note { margin-top: 6px; font-size: 10.5px; color: var(--faint); }
.ai-polish { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; margin-top: 10px; }
.ai-hint { font-size: 10px; color: var(--faint); }
.ai-polish-error { margin-top: 6px; font-size: 10.5px; color: var(--rose, #fb7185); }
.ai-polish-result { margin-top: 9px; padding: 9px 11px; border-radius: 9px; border: 1px solid var(--line-soft); background: var(--input-bg); }
.apr-head { font-size: 10.5px; color: var(--mut); }
.apr-head b { color: var(--gold, #e7b93c); }
.apr-head b.ok { color: var(--accent-t); }
.ai-polish-result p { margin: 6px 0 0; max-height: 120px; overflow: auto; font-size: 11.5px; line-height: 1.8; color: var(--text); white-space: pre-wrap; }
.apr-actions { margin-top: 8px; display: flex; align-items: center; gap: 8px; }
.apr-fail { font-size: 10.5px; color: var(--rose, #fb7185); }

.empty-hint { text-align: center; padding: 60px 0; color: var(--sub); font-size: 13px; }
.empty-hint .mut { color: var(--faint); font-size: 12px; margin-top: 8px; }

/* ===== 扫描可视化 ===== */
.wb-right { position: relative; }
.score-board.is-scanning { border-left-color: var(--accent); }
.score-scan { display: flex; align-items: flex-end; gap: 4px; height: 38px; align-self: center; }
.score-scan span {
  display: block; width: 6px; height: 100%; border-radius: 2px; transform-origin: bottom;
  background: linear-gradient(180deg, var(--accent-t), color-mix(in srgb, var(--accent-t) 18%, transparent));
  box-shadow: 0 0 8px color-mix(in srgb, var(--accent) 40%, transparent);
  animation: eqPulse .9s ease-in-out infinite;
  animation-delay: calc(var(--i) * 95ms);
}
.score-board.is-scanning .score-num { color: var(--accent); letter-spacing: .08em; animation: scorePulse 1.2s ease-in-out infinite; }
.score-board.is-scanning .score-level { color: var(--accent-t); font-weight: 500; }
.skip-note { white-space: nowrap; }
.mini-link {
  border: none; background: none; padding: 0 0 0 3px; cursor: pointer;
  color: var(--accent-t); font-size: inherit; text-decoration: underline; text-underline-offset: 2px;
}
.mini-link:hover { color: var(--accent); }

.anchors.idle { opacity: .36; pointer-events: none; }

.hit-text { position: relative; }
.hit-text.scanning {
  border: 1px solid color-mix(in srgb, var(--accent) 38%, transparent);
  box-shadow: inset 0 0 26px color-mix(in srgb, var(--accent) 7%, transparent), 0 0 14px color-mix(in srgb, var(--accent) 8%, transparent);
}
.scan-inner { position: relative; min-height: 100%; }
.scan-content { transition: color .2s ease; }
.hit-text.scanning .scan-content { color: color-mix(in srgb, var(--text) 52%, transparent); }
.hit-text.scanning .hit:not(.lit) { background: transparent !important; box-shadow: none !important; }
.hit-text.scanning .hit.lit { color: var(--text); animation: hitPop .38s cubic-bezier(.2, .8, .3, 1.2); }
.scan-layer { position: absolute; inset: 0; pointer-events: none; z-index: 2; overflow: hidden; }
.scan-head {
  position: absolute; left: 0; top: 0; width: 3px; border-radius: 3px;
  background: linear-gradient(180deg, transparent, var(--accent) 16%, var(--accent) 84%, transparent);
  box-shadow: 0 0 0 1px color-mix(in srgb, var(--text) 35%, transparent), 0 0 12px var(--accent), 0 0 30px color-mix(in srgb, var(--accent) 55%, transparent);
  will-change: transform;
}
.scan-head::before {
  content: ''; position: absolute; left: -3px; top: -4px; width: 8px; height: 8px; border-radius: 2px;
  background: var(--accent); box-shadow: 0 0 0 1px color-mix(in srgb, var(--text) 35%, transparent), 0 0 12px var(--accent);
}
.scan-head::after {
  content: ''; position: absolute; left: -2px; bottom: -6px; width: 6px; height: 6px; border-radius: 50%;
  background: var(--accent); opacity: .8; box-shadow: 0 0 8px var(--accent);
}
.scan-head.ping { animation: headPing .26s ease; }
.scan-trail {
  position: absolute; left: 0; top: 0; width: 88px; border-radius: 4px; filter: blur(1.5px); opacity: .82;
  background: linear-gradient(90deg, transparent, color-mix(in srgb, var(--accent) 18%, transparent));
  will-change: transform;
}

.cap-rail {
  position: relative; margin-top: 10px; padding: 9px 11px 8px; border-radius: 10px; overflow: hidden;
  border: 1px solid var(--line-soft);
  background:
    linear-gradient(180deg, color-mix(in srgb, var(--accent) 7%, transparent), transparent 62%),
    var(--input-bg);
  min-height: 68px;
}
.cap-rail.live {
  border-color: color-mix(in srgb, var(--accent) 42%, transparent);
  box-shadow: 0 0 0 1px color-mix(in srgb, var(--accent) 10%, transparent), 0 0 22px color-mix(in srgb, var(--accent) 9%, transparent);
}
.cap-rail.live::after {
  content: ''; position: absolute; inset: 0; pointer-events: none; opacity: .45;
  background: repeating-linear-gradient(0deg, transparent 0 3px, color-mix(in srgb, var(--accent) 6%, transparent) 3px 4px);
}
.cap-head { position: relative; z-index: 1; display: flex; align-items: center; gap: 9px; }
.cap-title { display: inline-flex; align-items: center; gap: 6px; font-size: 10px; letter-spacing: .16em; color: var(--accent-t); white-space: nowrap; }
.cap-title i { width: 6px; height: 6px; border-radius: 50%; background: var(--accent); box-shadow: 0 0 8px var(--accent); animation: capPulse 1s ease-in-out infinite; }
.cap-count { font-family: ui-monospace, SFMono-Regular, Consolas, monospace; font-size: 15px; font-weight: 700; color: var(--text); font-variant-numeric: tabular-nums; }
.cap-count em { font-style: normal; font-size: 10px; color: var(--faint); margin-left: 1px; }
.cap-bar { flex: 1; height: 3px; border-radius: 999px; background: color-mix(in srgb, var(--text) 9%, transparent); overflow: hidden; }
.cap-bar i { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--a40), var(--accent)); box-shadow: 0 0 8px var(--accent); }
.cap-skip {
  border: 1px solid var(--line-soft); background: transparent; color: var(--faint); cursor: pointer;
  font-size: 10px; padding: 2px 8px; border-radius: 999px; white-space: nowrap;
}
.cap-skip:hover { color: var(--accent-t); border-color: var(--accent); }
.cap-list { position: relative; z-index: 1; display: flex; gap: 6px; margin-top: 8px; overflow-x: auto; padding-bottom: 1px; scrollbar-width: none; }
.cap-list::-webkit-scrollbar { display: none; }
.cap-item {
  display: inline-flex; align-items: center; gap: 5px; flex-shrink: 0; padding: 3px 8px; border-radius: 7px;
  border: 1px solid var(--line-soft); background: var(--panel); font-size: 10.5px; color: var(--sub);
  animation: capIn .34s cubic-bezier(.2, .9, .3, 1.2);
}
.cap-item .ci-no { font-family: ui-monospace, Consolas, monospace; font-size: 9px; color: var(--faint); }
.cap-item b { font-weight: 700; color: var(--text); }
.cap-item .ci-rule { max-width: 92px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: var(--mut); }
.cap-item em { font-style: normal; font-size: 9px; color: var(--faint); }
.cap-item[data-sev='高'] { border-color: color-mix(in srgb, var(--rose, #fb7185) 52%, var(--line-soft)); }
.cap-item[data-sev='高'] b { color: var(--rose, #fb7185); }
.cap-item[data-sev='中'] { border-color: color-mix(in srgb, var(--gold, #e7b93c) 50%, var(--line-soft)); }
.cap-item[data-sev='中'] b { color: var(--gold, #e7b93c); }
.cap-item[data-sev='低'] { border-color: color-mix(in srgb, var(--emerald, #34d399) 46%, var(--line-soft)); }
.cap-item[data-sev='低'] b { color: var(--emerald, #34d399); }
.cap-empty { position: relative; z-index: 1; margin-top: 8px; font-size: 10.5px; color: var(--faint); letter-spacing: .02em; }

.scan-log {
  display: flex; align-items: center; gap: 11px; flex-wrap: wrap; margin-top: 8px; padding: 5px 9px;
  border-radius: 7px; background: var(--input-bg);
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 9.5px; letter-spacing: .04em; color: var(--mut); font-variant-numeric: tabular-nums;
}
.scan-log .sl-tag { color: var(--accent-t); letter-spacing: .16em; }
.scan-log .sl-cursor { color: var(--accent); animation: blink .8s steps(1) infinite; }
.scan-badge {
  display: inline-flex; align-items: center; gap: 4px; margin-left: 7px; padding: 1px 6px; border-radius: 4px;
  border: 1px solid color-mix(in srgb, var(--accent) 45%, transparent);
  background: color-mix(in srgb, var(--accent) 8%, transparent);
  font-size: 8.5px; font-style: normal; font-weight: 600; letter-spacing: .14em; color: var(--accent-t);
  vertical-align: 1px;
}
.scan-badge i { width: 4px; height: 4px; border-radius: 50%; background: var(--accent); animation: capPulse 1s ease-in-out infinite; }

.assembly-hint { margin-top: 10px; padding-top: 9px; border-top: 1px dashed var(--line-soft); display: flex; flex-direction: column; gap: 6px; }
.ah-row { display: flex; align-items: center; gap: 8px; font-size: 10px; color: var(--faint); }
.ah-row i { width: 4px; height: 4px; border-radius: 50%; background: var(--accent); opacity: .5; }
.ah-row .ah-bar { flex: 1; height: 3px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.ah-row .ah-bar::after {
  content: ''; display: block; width: 28%; height: 100%;
  background: linear-gradient(90deg, transparent, var(--a40), transparent);
  animation: ahSweep 1.25s linear infinite;
}

.reveal-in { animation: revealIn .42s cubic-bezier(.2, .8, .3, 1) both; }

@keyframes hitPop {
  0% { transform: scale(1); }
  45% { transform: scale(1.09); box-shadow: 0 0 0 2px color-mix(in srgb, var(--accent) 38%, transparent); }
  100% { transform: scale(1); }
}
@keyframes headPing {
  0% { filter: brightness(1); }
  40% { filter: brightness(1.8); box-shadow: 0 0 20px var(--accent), 0 0 46px var(--accent); }
  100% { filter: brightness(1); }
}
@keyframes capIn {
  0% { opacity: 0; transform: translateY(5px) scale(.92); }
  100% { opacity: 1; transform: none; }
}
@keyframes capPulse { 0%, 100% { opacity: 1; } 50% { opacity: .35; } }
@keyframes eqPulse { 0%, 100% { transform: scaleY(.3); opacity: .55; } 50% { transform: scaleY(1); opacity: 1; } }
@keyframes scorePulse { 0%, 100% { opacity: 1; } 50% { opacity: .55; } }
@keyframes revealIn { from { opacity: 0; transform: translateY(9px); } to { opacity: 1; transform: none; } }
@keyframes ahSweep { from { transform: translateX(-100%); } to { transform: translateX(360%); } }
@keyframes blink { 0%, 49% { opacity: 1; } 50%, 100% { opacity: 0; } }

@media (prefers-reduced-motion: reduce) {
  .reveal-in, .cap-item, .hit-text.scanning .hit.lit, .cap-title i, .score-board.is-scanning .score-num { animation: none; }
  .scan-head, .scan-trail { display: none; }
}
</style>

<style>
.wb-law-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.wb-law-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.wb-law-drawer .law-dw { padding: 24px 22px; color: var(--text); }
.wb-law-drawer .law-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t); }
.wb-law-drawer h3 { margin: 8px 0 4px; font-size: 19px; line-height: 1.4; }
.wb-law-drawer h3 small { font-size: 12px; color: var(--accent-t); font-weight: 400; margin-left: 4px; }
.wb-law-drawer .law-cat { font-size: 10.5px; color: var(--faint); margin-bottom: 12px; }
.wb-law-drawer .law-full { font-size: 13px; line-height: 1.9; color: var(--sub); margin: 0 0 14px; padding: 12px; border-radius: 9px; background: var(--input-bg); }
.wb-law-drawer .law-words { font-size: 11.5px; color: var(--mut); margin-bottom: 14px; }
.wb-law-drawer .law-words em { font-style: normal; color: var(--rose, #fb7185); margin-right: 3px; }
.wb-law-drawer .law-case { border-top: 1px dashed var(--line-soft); padding-top: 12px; }
.wb-law-drawer .lc-h { font-size: 11.5px; font-weight: 700; color: var(--gold, #e7b93c); margin-bottom: 6px; }
.wb-law-drawer .law-case p { margin: 0 0 8px; font-size: 12px; line-height: 1.75; color: var(--sub); }
.wb-law-drawer .lc-meta { font-size: 10.5px; color: var(--faint); }

/* 命中卡片飞出（挂到 body，需全局样式） */
.scan-ghost {
  position: fixed; z-index: 3000; pointer-events: none;
  display: flex; flex-direction: column; gap: 1px;
  padding: 5px 9px; border-radius: 7px;
  background: rgba(8, 15, 28, .93);
  border: 1px solid rgba(148, 163, 184, .35);
  border-left: 3px solid #22d3ee;
  color: #e2e8f0; font-size: 11px; line-height: 1.3;
  box-shadow: 0 10px 26px rgba(0, 0, 0, .45), 0 0 0 1px rgba(34, 211, 238, .12);
  backdrop-filter: blur(8px);
  will-change: transform, opacity;
}
.scan-ghost b { font-size: 12px; font-weight: 700; }
.scan-ghost span { font-size: 9.5px; color: #94a3b8; white-space: nowrap; max-width: 220px; overflow: hidden; text-overflow: ellipsis; }
.scan-ghost b { max-width: 220px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.scan-ghost[data-sev='高'] { border-left-color: #fb7185; }
.scan-ghost[data-sev='中'] { border-left-color: #e7b93c; }
.scan-ghost[data-sev='低'] { border-left-color: #34d399; }
</style>
