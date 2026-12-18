<template>
<div class="lg-root">

<div class="floods"><i data-r="admin"></i><i data-r="rechecker"></i><i data-r="operator"></i><i data-r="manager"></i><i data-r="anchor"></i></div>
<div class="aur a1"></div><div class="aur a2"></div>
<div class="blob b1"></div><div class="blob b2"></div>
<div class="grain"></div><div class="vignette"></div>
<svg width="0" height="0" style="position:absolute" aria-hidden="true"><filter id="hazeF"><feTurbulence id="hazeT" type="fractalNoise" baseFrequency="0.012 0.02" numOctaves="2" seed="3" result="n"/><feDisplacementMap id="hazeD" in="SourceGraphic" in2="n" scale="16"/></filter></svg>

<div class="gate" id="gate">
  <div class="gate-in" id="gateIn">
    <div class="glogo"><svg viewBox="0 0 24 24"><path d="M12 3v10.5M12 13.5c-3 0-5.5 1.6-5.5 3.6S9 20.7 12 20.7s5.5-1.6 5.5-3.6S15 13.5 12 13.5z" stroke-linecap="round"/><path d="M7.8 7.6 5.4 9.8M16.2 7.6l2.4 2.2" stroke-linecap="round"/></svg></div>
    <div class="gm"><div class="gt"><span>直播机构</span></div></div>
    <div class="gm g2"><div class="gt"><span>运营管理系统</span></div></div>
    <div class="gsub">LIVE AGENCY OPERATIONS CENTER</div>
    <button class="gbtn" id="gateBtn"><i></i>点击进入运营中枢</button>
    <div class="gload">ENGINE ONLINE · 128 RULES LOADED</div>
  </div>
</div>

    <div class="blurbg" id="blurbg"></div>
    <div class="herobg" id="herobg"><div class="herocam" id="herocam"><img id="herobase" src="/login/proc-hero-base.png" alt=""><img id="heroneb" src="/login/proc-hero-nebula.png" alt=""><canvas id="skycv"></canvas></div></div>
    <div class="herobg" id="admbg"><div class="herocam" id="admcam"><img id="admbase" src="/login/proc-admin1-clean.png" alt=""><canvas id="admcv"></canvas></div></div>
    <div class="herobg" id="rchbg"><div class="herocam" id="rchcam"><img id="rchbase" src="/login/proc-recheck.png" alt=""><img id="rchplume" src="/login/proc-recheck-plume.png" alt=""><canvas id="rchgl"></canvas><canvas id="rchcv"></canvas></div></div>
    <div class="herobg" id="opbg"><div class="herocam" id="opcam"><img id="opbase" src="/login/proc-operator-gl.jpg" alt=""><canvas id="opgl"></canvas></div></div>
    <div class="herobg" id="mgrbg"><div class="herocam" id="mgrcam"><img id="mgrbase" src="/login/proc-manager-gl.jpg" alt=""><canvas id="mgrgl"></canvas></div></div>
    <div class="herobg" id="ancbg"><div class="herocam" id="anccam"><img id="ancbase" src="/login/proc-anchor-gl.jpg" alt=""><canvas id="ancgl"></canvas></div></div>
    <div class="herobg" id="endbg"><div class="herocam" id="endcam"><img id="endbase" src="/login/proc-anchor-gl.jpg" alt=""></div></div>
<main>
  <section class="hero" id="top">

    <div class="brand">
      <div class="kicker"><i></i>LIVE AGENCY OPS · 运营中枢</div>
      <div class="mask m1"><h1><span>直播机构</span></h1></div>
      <div class="mask m2"><h1><span>运营管理系统</span></h1></div>
      <div class="value">让每一场直播，从口播稿到结算单，都走在合规线内。</div>
      <div class="scope"><b>内容审查</b> · <b>排期裁决</b> · <b>预警闭环</b> · <b>主播成长</b></div>
      <div class="roletag"><i></i><span id="roleTag">平台监督者 · 系统自己会体检</span></div>
    </div>
    <div class="cardwrap" id="cardwrap">
      <div class="cardglow"></div>
      <div class="card">
        <div class="head">
          <div class="logo"><svg viewBox="0 0 24 24"><path d="M12 3v10.5M12 13.5c-3 0-5.5 1.6-5.5 3.6S9 20.7 12 20.7s5.5-1.6 5.5-3.6S15 13.5 12 13.5z" stroke-linecap="round"/><path d="M7.8 7.6 5.4 9.8M16.2 7.6l2.4 2.2" stroke-linecap="round"/></svg></div>
          <div><div class="t1">运营中枢 · 登录</div><div class="t2">SELECT YOUR ROLE</div></div>
        </div>
        <div class="alive"><i></i>引擎在线 · 128 条规则已加载</div>
        <div class="field rolefield" id="roleField">
          <svg class="ico" viewBox="0 0 24 24"><circle cx="12" cy="8" r="4"/><path d="M4 21c1.5-4 4.5-6 8-6s6.5 2 8 6"/></svg>
          <button class="rolebtn" id="roleBtn" type="button">
            <span class="rb-dot" id="rbDot"></span>
            <span class="rb-name" id="rbName">系统管理员</span>
            <span class="rb-en" id="rbEn">ADMIN</span>
            <svg class="chev" viewBox="0 0 24 24"><path d="m6 9 6 6 6-6"/></svg>
          </button>
          <div class="rolepop" id="rolePop">
            <button class="ropt on" data-role="admin" style="--oc:#3b82f6;--oc-t:#93c5fd"><i></i><span>系统管理员</span><em>ADMIN</em><b>✓</b></button>
            <button class="ropt" data-role="rechecker" style="--oc:#a855f7;--oc-t:#d8b4fe"><i></i><span>合规复核员</span><em>RECHECKER</em><b>✓</b></button>
            <button class="ropt" data-role="operator" style="--oc:#34d399;--oc-t:#6ee7b7"><i></i><span>内容操作员</span><em>OPERATOR</em><b>✓</b></button>
            <button class="ropt" data-role="manager" style="--oc:#f5b942;--oc-t:#ffd166"><i></i><span>运营经理</span><em>MANAGER</em><b>✓</b></button>
            
          </div>
        </div>
        <div class="field">
          <svg class="ico" viewBox="0 0 24 24"><circle cx="12" cy="8" r="4"/><path d="M4 21c1.5-4 4.5-6 8-6s6.5 2 8 6"/></svg>
          <input type="text" placeholder="账号" v-model="form.username" autocomplete="username" @keyup.enter="submit">
        </div>
        <div class="field">
          <svg class="ico" viewBox="0 0 24 24"><rect x="5" y="10" width="14" height="10" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>
          <input type="password" placeholder="密码" v-model="form.password" autocomplete="current-password" @keyup.enter="submit">
        </div>
        
        <div class="remember"><label><input type="checkbox" v-model="form.rememberMe"> 记住密码</label><span class="lerr" v-if="errMsg">{{ errMsg }}</span></div>
        <button class="login-btn" id="loginBtn" type="button" :disabled="loading" @click="submit"><span v-if="!loading">登 录</span><span v-else>登录中…</span></button>
        <div class="foot">直播机构运营管理系统 · LIVE AGENCY OPERATIONS</div>
      </div>
    </div>
    <div class="hint"><span>向下滚动 · 角色专辑墙</span><div class="chev-d"></div></div>
  </section>

  <section class="wallsec" id="wallsec">
    <div class="wall-prog">ALBUM <b id="wpNow">1</b> / 5</div>
    <div class="wall-head">
      <div class="wk">THE COLLECTION · 角色专辑</div>
      <h2>一套系统 · <em>五个视角</em></h2>
      <div class="wsub">悬停预览角色色 · 点击打开专辑 · 方向键切换 · Esc 回墙</div>
    </div>
    <div class="wall" id="wall">
      <button class="album" data-role="admin" style="--c:#3b82f6;--c-t:#93c5fd;--c-dim:rgba(59,130,246,0.20);--c-dim2:rgba(59,130,246,0.55)">
        <div class="al-box">
          <span class="al-spine">ADMIN · 01</span>
          <span class="al-num">01</span>
          <svg class="al-ico" viewBox="0 0 24 24"><path d="M12 3 4 6v6c0 4.5 3.2 7.8 8 9 4.8-1.2 8-4.5 8-9V6z"/><path d="m9 12 2 2 4-4"/></svg>
          <span class="al-name">系统管理员</span>
          <span class="al-en">ADMIN · GLOBAL VIEW</span>
          <span class="al-tag">8/9 不变量</span>
        </div>
      </button>
      <button class="album" data-role="rechecker" style="--c:#a855f7;--c-t:#d8b4fe;--c-dim:rgba(168,85,247,0.20);--c-dim2:rgba(168,85,247,0.55)">
        <div class="al-box">
          <span class="al-spine">RECHECK · 02</span>
          <span class="al-num">02</span>
          <svg class="al-ico" viewBox="0 0 24 24"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/><path d="M8 11h6M11 8v6"/></svg>
          <span class="al-name">合规复核员</span>
          <span class="al-en">RECHECKER · COMPLIANCE</span>
          <span class="al-tag">128 条规则</span>
        </div>
      </button>
      <button class="album" data-role="operator" style="--c:#34d399;--c-t:#6ee7b7;--c-dim:rgba(52,211,153,0.18);--c-dim2:rgba(52,211,153,0.5)">
        <div class="al-box">
          <span class="al-spine">OPERATE · 03</span>
          <span class="al-num">03</span>
          <svg class="al-ico" viewBox="0 0 24 24"><path d="M4 20h16"/><path d="M6 16l4-6 3 4 5-8"/></svg>
          <span class="al-name">内容操作员</span>
          <span class="al-en">OPERATOR · PRODUCTION</span>
          <span class="al-tag">159 条素材</span>
        </div>
      </button>
      <button class="album" data-role="manager" style="--c:#f5b942;--c-t:#ffd166;--c-dim:rgba(245,185,66,0.18);--c-dim2:rgba(245,185,66,0.5)">
        <div class="al-box">
          <span class="al-spine">MANAGE · 04</span>
          <span class="al-num">04</span>
          <svg class="al-ico" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/></svg>
          <span class="al-name">运营经理</span>
          <span class="al-en">MANAGER · BUSINESS</span>
          <span class="al-tag">46 张商单</span>
        </div>
      </button>
      <button class="album" data-role="anchor" style="--c:#fb7185;--c-t:#fda4af;--c-dim:rgba(251,113,133,0.20);--c-dim2:rgba(251,113,133,0.55)">
        <div class="al-box">
          <span class="al-spine">ANCHOR · 05</span>
          <span class="al-num">05</span>
          <svg class="al-ico" viewBox="0 0 24 24"><rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3"/></svg>
          <span class="al-name">主播本人</span>
          <span class="al-en">ANCHOR · MY STAGE</span>
          <span class="al-tag">闭环终点</span>
        </div>
      </button>
    </div>
    <div class="wall-hint">HOVER 预览 · CLICK 打开 · ← → 切换 · ESC 回墙</div>
  </section>

  <section class="chapter" id="ch-admin" style="--c:#3b82f6;--c-t:#93c5fd;--c-dim:rgba(59,130,246,0.14)">
    <div class="p-idx">01</div>
    <div class="ch-top"><button class="ch-back" data-back>← 回专辑墙</button><span class="ch-count"><b>01</b> / 05</span></div>
    <div class="ch-nav"><button data-prev>‹</button><button data-next>›</button></div>
    <div class="txt">
      <div class="ck rv2">ADMIN · 全局视角</div>
      <h2 class="rv2">系统<em>管理员</em></h2>
      <div class="pos rv2">平台的监督者 · 系统自己会体检</div>
      <p class="desc rv2">四条业务链的关键约束被写成可断言的不变量，由系统自行巡检：批准的上播单必须真绑素材、驳回必须生成整改、画像必须与实算一致。红一条，就说明有一处闭环断了。</p>
      <div class="kws rv2"><span class="kw">治理中枢</span><span class="kw">不变量断言</span><span class="kw">权限三层同源</span></div>
      <div class="nums rv2"><div class="num"><b data-v="9">0</b><span>条不变量</span></div><div class="num"><b data-v="6">0</b><span>个健康节点</span></div></div>
    </div>
    <div class="platewrap"><div class="plate"><div class="inner">
      <div class="face front"><canvas class="platecv" data-scene="admin"></canvas><span class="flipnote">悬停翻面 · 能力清单</span></div>
      <div class="face back"><h3>这一视角能做什么</h3>
        <li>治理中枢一屏看全：健康环、违规分布、审计热力</li>
        <li>主线监督串起一条内容在五张表里的完整留痕</li>
        <li>规则发布与权限治理的最终审批权</li>
        <div class="bnums"><div><b>123</b><span>个业务页面</span></div><div><b>8/9</b><span>不变量当前态</span></div></div>
      </div>
    </div></div></div>
  </section>

  <section class="chapter" id="ch-rechecker" style="--c:#a855f7;--c-t:#d8b4fe;--c-dim:rgba(168,85,247,0.14)">
    <div class="p-idx">02</div>
    <div class="ch-top"><button class="ch-back" data-back>← 回专辑墙</button><span class="ch-count"><b>02</b> / 05</span></div>
    <div class="ch-nav"><button data-prev>‹</button><button data-next>›</button></div>
    <div class="txt">
      <div class="ck rv2">RECHECKER · 合规视角</div>
      <h2 class="rv2">合规<em>复核员</em></h2>
      <div class="pos rv2">合规的把关者 · 每一条判定都能追溯到具体条文</div>
      <p class="desc rv2">五路自研算法逐路扫描：AC 自动机跑违禁词、变体还原识破谐音形近、SimHash 判抄袭、BM25 检索适用法条、加权评分定级。命中必挂法条编号，驳回必生整改任务。</p>
      <div class="kws rv2"><span class="kw">五级扫描</span><span class="kw">法条依据</span><span class="kw">审改分离</span></div>
      <div class="nums rv2"><div class="num"><b data-v="128">0</b><span>条审查规则</span></div><div class="num"><b data-v="24">0</b><span>条法条依据</span></div></div>
    </div>
    <div class="platewrap"><div class="plate"><div class="inner">
      <div class="face front"><canvas class="platecv" data-scene="rechecker"></canvas><span class="flipnote">悬停翻面 · 能力清单</span></div>
      <div class="face back"><h3>这一视角能做什么</h3>
        <li>审查工作台接单，五级扫描逐路亮灯留痕</li>
        <li>处置台驳回 / 整改复审销项，画像两维实时重算</li>
        <li>发现新变体词只能发流程单提议，改规则权在管理员</li>
        <div class="bnums"><div><b>25</b><span>条变体词库</span></div><div><b>5</b><span>路扫描引擎</span></div></div>
      </div>
    </div></div></div>
  </section>

  <section class="chapter" id="ch-operator" style="--c:#34d399;--c-t:#6ee7b7;--c-dim:rgba(52,211,153,0.14)">
    <div class="p-idx">03</div>
    <div class="ch-top"><button class="ch-back" data-back>← 回专辑墙</button><span class="ch-count"><b>03</b> / 05</span></div>
    <div class="ch-nav"><button data-prev>‹</button><button data-next>›</button></div>
    <div class="txt">
      <div class="ck rv2">OPERATOR · 生产视角</div>
      <h2 class="rv2">内容<em>操作员</em></h2>
      <div class="pos rv2">内容的生产者 · 送审之前就知道会踩哪条线</div>
      <p class="desc rv2">作业台右侧的实时合规雷达与审查引擎同源：正文边写边打分，命中即标红带风险分。未自检不能送审是服务端硬门禁；AI 改写只做参考，不自动覆盖正文。</p>
      <div class="kws rv2"><span class="kw">实时雷达</span><span class="kw">送审硬门禁</span><span class="kw">AI 改写参考</span></div>
      <div class="nums rv2"><div class="num"><b data-v="159">0</b><span>条素材在库</span></div><div class="num"><b data-v="5">0</b><span>级实时雷达</span></div></div>
    </div>
    <div class="platewrap"><div class="plate"><div class="inner">
      <div class="face front"><canvas class="platecv" data-scene="operator" data-scrub="1"></canvas><span class="scrubnote">滚动驱动 · 风险爬升</span><span class="flipnote">悬停翻面 · 能力清单</span></div>
      <div class="face back"><h3>这一视角能做什么</h3>
        <li>素材作业台写稿，雷达逐路打分、命中带风险分</li>
        <li>自检通过后送审，任务直接进入复核员队列</li>
        <li>发起上播申请单，文案随单流转、档期留给经理定</li>
        <div class="bnums"><div><b>4</b><span>条链流转</span></div><div><b>0</b><span>绕过门禁的路</span></div></div>
      </div>
    </div></div></div>
  </section>

  <section class="chapter" id="ch-manager" style="--c:#f5b942;--c-t:#ffd166;--c-dim:rgba(245,185,66,0.14)">
    <div class="p-idx">04</div>
    <div class="ch-top"><button class="ch-back" data-back>← 回专辑墙</button><span class="ch-count"><b>04</b> / 05</span></div>
    <div class="ch-nav"><button data-prev>‹</button><button data-next>›</button></div>
    <div class="txt">
      <div class="ck rv2">MANAGER · 经营视角</div>
      <h2 class="rv2">运营<em>经理</em></h2>
      <div class="pos rv2">生意的决策者 · 档期、预警、结算一站式裁决</div>
      <p class="desc rv2">批准上播的同一事务里把文案写进档期；预警中心每条预警有责任人、有去向、不闭环不消失；排期冲突只有经理与超管能裁决；续约登记即回写合同本体并消解到期预警。</p>
      <div class="kws rv2"><span class="kw">批准即定档</span><span class="kw">预警分诊</span><span class="kw">冲突裁决</span></div>
      <div class="nums rv2"><div class="num"><b data-v="4">0</b><span>条链裁决权</span></div><div class="num"><b data-v="31">0</b><span>笔结算台账</span></div></div>
    </div>
    <div class="platewrap"><div class="plate"><div class="inner">
      <div class="face front"><canvas class="platecv" data-scene="manager" data-scrub="1"></canvas><span class="scrubnote">滚动驱动 · 裁决全过程</span><span class="flipnote">悬停翻面 · 能力清单</span></div>
      <div class="face back"><h3>这一视角能做什么</h3>
        <li>流程中心批准上播并当场定档，作战室即时可查</li>
        <li>预警分诊指派闭环，续约登记同一事务回写合同</li>
        <li>排期日历裁决双排冲突，结算中心拆毛利口径</li>
        <div class="bnums"><div><b>46</b><span>张商单在途</span></div><div><b>60</b><span>天预警窗口</span></div></div>
      </div>
    </div></div></div>
  </section>

  <section class="chapter" id="ch-anchor" style="--c:#fb7185;--c-t:#fda4af;--c-dim:rgba(251,113,133,0.16)">
    <div class="p-idx">05</div>
    <div class="ch-top"><button class="ch-back" data-back>← 回专辑墙</button><span class="ch-count"><b>05</b> / 05</span></div>
    <div class="ch-nav"><button data-prev>‹</button><button data-next>›</button></div>
    <div class="txt">
      <div class="ck rv2">ANCHOR · 主播视角</div>
      <h2 class="rv2">主播<em>本人</em></h2>
      <div class="pos rv2">我的分数、我的任务、我的档期</div>
      <p class="desc rv2">后台四位管理者产生的每一个与主播有关的结果，都在这一个视角里回收：合规分两维实时重算、整改任务线上反馈、证照临期主动提醒、未来档期自己可查。闭环的最后一块。</p>
      <div class="kws rv2"><span class="kw">合规分成长</span><span class="kw">整改反馈</span><span class="kw">证照提醒</span></div>
      <div class="nums rv2"><div class="num"><b data-v="2">0</b><span>维合规分</span></div><div class="num"><b data-v="60">0</b><span>天证照提醒</span></div></div>
    </div>
    <div class="platewrap"><div class="plate"><div class="inner">
      <div class="face front"><canvas class="platecv" data-scene="anchor" data-scrub="1"></canvas><span class="scrubnote">滚动驱动 · 成长曲线</span><span class="flipnote">悬停翻面 · 能力清单</span></div>
      <div class="face back"><h3>这一视角能做什么</h3>
        <li>看自己的合规分成长曲线与评分明细口径</li>
        <li>整改任务线上提交反馈，复核员复审销项</li>
        <li>证照临期提醒、未来档期与驳回理由自助可查</li>
        <div class="bnums"><div><b>1</b><span>个闭环终点</span></div><div><b>5</b><span>角色协同</span></div></div>
      </div>
    </div></div></div>
  </section>

  <section class="closing" id="closing">
    <h2 class="crv">一套系统 · 五个视角 · 四条闭环</h2>
    <p class="crv">从一条口播稿的诞生，到一场直播的结算：每个环节有责任人，每一步有留痕，每一处断链都会被系统自己抓出来。</p>
    <a class="crv" href="#top" @click.prevent="toTop">回到顶部 · 登录</a>
    <div class="end">直播机构运营管理系统 · LIVE AGENCY OPERATIONS CENTER</div>
  </section>
</main>

<!-- 画内热点：每章 2 个，钉在背景画里有语义的物件上；只在本章占满视口时淡入（scrollFx 切 .on） -->
<div class="spots" id="spots">
  <div class="spotg" data-ch="ch-admin">
    <button class="spot" style="--x:62%;--y:16%" aria-label="规则星图：不变量自检 8/9"><i></i><span class="spcard"><b>规则星图 · 不变量自检</b><em>8/9</em><s>9 条业务链不变量，8 条当前通过；挂着的那条是「档期冲突未裁决」。</s></span></button>
    <button class="spot" style="--x:62%;--y:88%" aria-label="一键体检：123 个业务页面"><i></i><span class="spcard"><b>一键体检 · 全量扫</b><em>123</em><s>123 个业务页面全量扫，孤儿菜单、越权植入当场点名。</s></span></button>
  </div>
  <div class="spotg" data-ch="ch-rechecker">
    <button class="spot" style="--x:77%;--y:74%" aria-label="五路引擎：并行扫描"><i></i><span class="spcard"><b>五路引擎 · 并行扫</b><em>5</em><s>AC 自动机 / 变体还原 / SimHash / BM25 / 加权评分并行，一路漏了四路兜。</s></span></button>
    <button class="spot" style="--x:70%;--y:15%" aria-label="变体词库：25 条先还原"><i></i><span class="spcard"><b>变体词库 · 先还原</b><em>25</em><s>「史→仕」这类谐音拆字变体，进扫描前先还原回原词。</s></span></button>
  </div>
  <div class="spotg" data-ch="ch-operator">
    <button class="spot fl" style="--x:87%;--y:36%" aria-label="门禁：0 条绕过路"><i></i><span class="spcard"><b>门禁 · 零绕过</b><em>0</em><s>自检不过的素材进不了复核队列，绕过门禁的路是 0 条。</s></span></button>
    <button class="spot" style="--x:55%;--y:85%" aria-label="四条链：全程留痕"><i></i><span class="spcard"><b>四条链 · 全程留痕</b><em>4</em><s>口播稿→审查→整改→结算：每一步留痕，每处断链被系统自己抓出来。</s></span></button>
  </div>
  <div class="spotg" data-ch="ch-manager">
    <button class="spot" style="--x:60%;--y:14%" aria-label="预警窗口：到期前 60 天"><i></i><span class="spcard"><b>预警窗口 · 主动提醒</b><em>60</em><s>证照、合同到期前 60 天进经理作战横幅，不用人盯。</s></span></button>
    <button class="spot fl" style="--x:78%;--y:88%" aria-label="在途商单：46 张三键裁决"><i></i><span class="spcard"><b>在途商单 · 三键裁决</b><em>46</em><s>成本 / 档期 / 主播三键裁决，双档冲突并排摆，不藏规则。</s></span></button>
  </div>
  <div class="spotg" data-ch="ch-anchor">
    <button class="spot" style="--x:28%;--y:84%" aria-label="五角色协同：结果回流"><i></i><span class="spcard"><b>五角色协同 · 结果回流</b><em>5</em><s>后台四个角色产生的每个结果，都回流成主播视角里这片海。</s></span></button>
    <button class="spot fl" style="--x:80%;--y:10%" aria-label="闭环终点：在主播自己手里"><i></i><span class="spcard"><b>闭环终点 · 主播手里</b><em>1</em><s>合规分两维实时重算、整改线上反馈：闭环最后一块是主播自己。</s></span></button>
  </div>
</div>


</div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useUserStore } from '@/store/modules/user';
import { useNoticeStore } from '@/store/modules/notice';
import { to } from 'await-to-js';
import { initPortal } from './portal.js';
import portalCss from './portal.css?inline';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const form = ref<any>({ tenantId: '000000', username: 'admin', password: 'admin123', rememberMe: false });
const loading = ref(false);
const errMsg = ref('');
const redirect = ref('/');

/* 角色快登凭据与样机弹层一一对应；主播账号待批次2 建好后再补第五个 */
const roleCred: Record<string, { username: string; password: string }> = {
  admin: { username: 'admin', password: 'admin123' },
  rechecker: { username: 'rechecker', password: 'admin123' },
  operator: { username: 'operator', password: 'admin123' },
  manager: { username: 'manager', password: 'admin123' }
};

watch(
  () => route.query.redirect,
  (v) => {
    redirect.value = v ? decodeURIComponent(String(v)) : '/';
  },
  { immediate: true }
);

const onPortalRole = (e: Event) => {
  const k = (e as CustomEvent).detail as string;
  const c = roleCred[k];
  if (c) {
    form.value.username = c.username;
    form.value.password = c.password;
  }
};

let destroy: (() => void) | null = null;
let styleEl: HTMLStyleElement | null = null;

/* 记住密码按窗口隔离（沿用旧页规则）；并把弹层选中态还原到同一角色 */
const restore = () => {
  const u = sessionStorage.getItem('username');
  const p = sessionStorage.getItem('password');
  const rm = sessionStorage.getItem('rememberMe');
  if (rm === 'true' && u) {
    form.value.username = u;
    form.value.password = p || '';
    form.value.rememberMe = true;
  }
  const last = sessionStorage.getItem('lastLoginRole');
  let key = last && roleCred[last] && (!u || roleCred[last].username === u) ? last : '';
  if (!key && u) key = Object.keys(roleCred).find((k) => roleCred[k].username === u) || '';
  const pick = (window as any).__portalPickRole;
  if (pick) pick(key || 'admin');
};

onMounted(() => {
  styleEl = document.createElement('style');
  styleEl.id = 'portal-css';
  styleEl.textContent = portalCss;
  document.head.appendChild(styleEl);
  document.documentElement.classList.add('noScroll');
  destroy = initPortal();
  addEventListener('portal:role', onPortalRole);
  restore();
});
onBeforeUnmount(() => {
  removeEventListener('portal:role', onPortalRole);
  if (destroy) destroy();
  destroy = null;
  if (styleEl) {
    styleEl.remove();
    styleEl = null;
  }
});

const submit = () => {
  if (loading.value) return;
  errMsg.value = '';
  if (!form.value.username || !form.value.password) {
    errMsg.value = '请输入账号和密码';
    return;
  }
  loading.value = true;
  if (form.value.rememberMe) {
    sessionStorage.setItem('tenantId', String(form.value.tenantId));
    sessionStorage.setItem('username', String(form.value.username));
    sessionStorage.setItem('password', String(form.value.password));
    sessionStorage.setItem('rememberMe', 'true');
  } else {
    ['tenantId', 'username', 'password', 'rememberMe'].forEach((k) => sessionStorage.removeItem(k));
  }
  (async () => {
    const [err] = await to(userStore.login(form.value));
    if (!err) {
      const key = Object.keys(roleCred).find((k) => roleCred[k].username === form.value.username) || 'admin';
      sessionStorage.setItem('lastLoginRole', key);
      useNoticeStore().clearNotice();
      sessionStorage.setItem('welcomePending', '1');
      await router.push(redirect.value || '/');
    } else {
      errMsg.value = (err as Error).message || '登录失败，请检查账号密码';
    }
    loading.value = false;
  })();
};

const toTop = () => window.scrollTo({ top: 0, behavior: 'smooth' });
</script>
