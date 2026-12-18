/* 移植自 登录页升级-效果样机v7.html 引擎段（v8.16），资源改走 /login/ 静态文件 */
export function initPortal() {
window.__RCH_GL={base:'/login/proc-recheck-gl.jpg',mask:'/login/rch_mask.png',lava:'/login/rch_lava.png'};
window.__OP_GL={base:'/login/proc-operator-gl.jpg',mask:'/login/op_mask.png',dir:'/login/op_dir.jpg'};
window.__MGR_GL={base:'/login/proc-manager-gl.jpg',mask:'/login/mgr_mask.png',dir:'/login/mgr_dir.jpg'};
window.__ANC_GL={base:'/login/proc-anchor-gl.jpg',mask:'/login/anc_mask.png',dir:'/login/anc_dir.jpg'};
const _off=[]; const on=(t,ev,fn,op)=>{ t.addEventListener(ev,fn,op); _off.push([t,ev,fn]); };
let DEAD=false;

/* ===== 主时间线小引擎（rAF 补间，零依赖） ===== */
const TL = [];
function tw(dur, delay, ease, fn, done){ TL.push({ t0: performance.now() + delay, dur, ease, fn, done, dead: false }); }
const EZ = {
  outQuint: u => 1 - Math.pow(1 - u, 5),
  inOutQuint: u => u < .5 ? 16*u*u*u*u*u : 1 - Math.pow(-2*u+2,5)/2,
  outBack: u => { const c = 1.70158*1.2; return 1 + (c+1)*Math.pow(u-1,3) + c*Math.pow(u-1,2); },
  outExpo: u => u === 1 ? 1 : 1 - Math.pow(2, -10*u)
};
function tlTick(now){
  for (const t of TL) {
    if (t.dead) continue;
    if (now < t.t0) continue;
    const u = Math.min(1, (now - t.t0) / t.dur);
    t.fn(t.ease(u));
    if (u >= 1) { t.dead = true; if (t.done) t.done(); }
  }
}

/* ===== 封印门：点击 → 方案A 波前同步绽放（四拍） ===== */
const gate = document.getElementById('gate'), gateIn = document.getElementById('gateIn');
let entered = false;
function bloom(cx, cy){
  if (entered) return; entered = true;
  document.documentElement.classList.remove('noScroll');
  window.scrollTo(0, 0);                                   /* 解锁滚动后浏览器可能补一次滚动恢复：再压一次回顶 */
  const maxR = Math.hypot(Math.max(cx, innerWidth - cx), Math.max(cy, innerHeight - cy)) + 120;
  /* 拍1：门内容被吸进点击点 */
  const gr = gateIn.getBoundingClientRect();
  gateIn.style.transformOrigin = `${cx - gr.left}px ${cy - gr.top}px`;
  tw(340, 0, EZ.outQuint, k => {
    gateIn.style.setProperty('--gs', (1 - 0.85 * k).toFixed(3));
    gateIn.style.setProperty('--go', (1 - k).toFixed(3));
    gateIn.style.filter = `blur(${(8 * k).toFixed(1)}px)`;
  });
  /* 拍4 前置：按波前距离算每个元素的解锁延迟 */
  const distOf = el => { const r = el.getBoundingClientRect(); return Math.hypot(r.left + r.width / 2 - cx, r.top + r.height / 2 - cy); };
  const card = document.querySelector('.card');
  const cw = document.querySelector('.cardwrap');
  const hint = document.querySelector('.hint');
  const targets = [
    [document.querySelector('.kicker'), 0],
    [document.querySelector('.mask.m1 span'), .05],
    [document.querySelector('.mask.m2 span'), .1],
    [document.querySelector('.value'), .12],
    [document.querySelector('.scope'), .14],
    [document.querySelector('.roletag'), .16]
  ];
  let maxDist = 1;
  targets.forEach(t => { maxDist = Math.max(maxDist, distOf(t[0])); });
  maxDist = Math.max(maxDist, distOf(card), distOf(cw), distOf(hint));
  const cardDelay = distOf(card) / maxDist * 1.05;
  targets.forEach(([el, extra]) => { el.style.animationDelay = (distOf(el) / maxDist * 1.05 + extra).toFixed(2) + 's'; });
  card.style.animationDelay = cardDelay.toFixed(2) + 's';
  [...card.children].forEach((el, i) => { el.style.animationDelay = (cardDelay + 0.14 + i * 0.06).toFixed(2) + 's'; });
  cw.style.transitionDelay = cardDelay.toFixed(2) + 's';
  hint.style.animationDelay = (cardDelay + 0.5).toFixed(2) + 's';
  /* 拍2+3：燃烧front——不规则火线扩开，黑幕即画布本身，烧到哪透到哪 */
  startBurn(cx, cy);
  tw(1, 300, EZ.outQuint, () => { gate.style.display = 'none'; });
  /* 色染落定一次 */
  const wash = document.createElement('div'); wash.className = 'wash';
  wash.style.background = `radial-gradient(circle at ${cx}px ${cy}px, ${ROLES.admin.acc}55 0%, transparent 62%)`;
  wash.style.opacity = '0.5';
  document.body.appendChild(wash);
  tw(900, 500, EZ.outQuint, k => { wash.style.opacity = (0.5 * (1 - k)).toFixed(3); }, () => wash.remove());
  /* 热浪扭曲 + 整页落定 */
  const hazeD = document.getElementById('hazeD'), hazeT = document.getElementById('hazeT');
  const mainEl = document.querySelector('main');
  mainEl.style.filter = 'url(#hazeF)';
  mainEl.style.transformOrigin = `${cx}px ${cy}px`;
  tw(1250, 120, EZ.outQuint, k => {
    hazeD.setAttribute('scale', (16 * (1 - k)).toFixed(1));
    hazeT.setAttribute('seed', String(Math.floor(k * 40)));
    mainEl.style.transform = `scale(${(1.045 - 0.045 * k).toFixed(4)})`;
  }, () => { mainEl.style.filter = ''; mainEl.style.transform = ''; });
  tw(1, 140, EZ.outQuint, () => document.body.classList.add('entered'));
}
gate.addEventListener('click', e => bloom(e.clientX, e.clientY));

/* ===== 燃烧引擎：噪声火线 + 白热核 + 余烬 + 点火闪 ===== */
let burn = null, burnForce = null;
function startBurn(cx, cy){
  const cv = document.createElement('canvas'); cv.id = 'burncv';
  const dpr = Math.min(1.5, window.devicePixelRatio || 1);
  cv.width = Math.round(innerWidth * dpr); cv.height = Math.round(innerHeight * dpr);
  cv.style.width = innerWidth + 'px'; cv.style.height = innerHeight + 'px';
  document.body.appendChild(cv);
  const [r, g, b] = rgb(ROLES.admin.acc);
  burn = { cv, c: cv.getContext('2d'), dpr, w: innerWidth, h: innerHeight, cx, cy,
    maxR: Math.hypot(Math.max(cx, innerWidth - cx), Math.max(cy, innerHeight - cy)) + 140,
    t0: performance.now() + 250, p1: Math.random() * 7, p2: Math.random() * 7, p3: Math.random() * 7,
    accRGB: `${r},${g},${b}`, embers: [], fade: 0 };
}
function burnRadius(b, a, t, R){
  const n = 1 + 0.06 * Math.sin(3 * a + b.p1 + t * 2.1) + 0.045 * Math.sin(5 * a - b.p2 + t * 3.3)
          + 0.03 * Math.sin(8 * a + b.p3 + t * 4.7) + 0.02 * Math.sin(13 * a - t * 6.1);
  return R * n;
}
function burnPath(c, b, t, R, extra){
  c.beginPath();
  for (let i = 0; i <= 96; i++) {
    const a = i / 96 * Math.PI * 2;
    const r = burnRadius(b, a, t, R) + extra;
    const x = b.cx + Math.cos(a) * r, y = b.cy + Math.sin(a) * r;
    i ? c.lineTo(x, y) : c.moveTo(x, y);
  }
  c.closePath();
}
function burnFrame(now){
  if (!burn) return;
  const b = burn;
  const u = burnForce != null ? burnForce : Math.max(0, Math.min(1, (now - b.t0) / 1300));
  const c = b.c;
  c.setTransform(b.dpr, 0, 0, b.dpr, 0, 0);
  c.globalCompositeOperation = 'source-over';
  c.clearRect(0, 0, b.w, b.h);
  c.fillStyle = '#05070d'; c.fillRect(0, 0, b.w, b.h);
  const t = now / 1000;
  const R = EZ.outExpo(u) * b.maxR;
  if (R > 2) {
    /* 烧出羽化洞 */
    c.globalCompositeOperation = 'destination-out';
    burnPath(c, b, t, R, 34); c.fillStyle = 'rgba(0,0,0,0.35)'; c.fill();
    burnPath(c, b, t, R, 16); c.fillStyle = 'rgba(0,0,0,0.6)'; c.fill();
    burnPath(c, b, t, R, 0);  c.fillStyle = '#000'; c.fill();
    /* 火线三层：外辉光 / 角色色 / 白热核 */
    c.globalCompositeOperation = 'lighter';
    burnPath(c, b, t, R, 0); c.strokeStyle = `rgba(${b.accRGB},0.16)`; c.lineWidth = 26; c.stroke();
    burnPath(c, b, t, R, 0); c.strokeStyle = `rgba(${b.accRGB},0.8)`; c.lineWidth = 7; c.stroke();
    burnPath(c, b, t, R, 0); c.strokeStyle = 'rgba(255,255,255,0.85)'; c.lineWidth = 2; c.stroke();
    /* 余烬：火线脱落、上飘淡出 */
    if (burnForce == null && u < 0.95) {
      for (let i = 0; i < 3; i++) {
        const a = Math.random() * Math.PI * 2;
        const r = burnRadius(b, a, t, R);
        b.embers.push({ x: b.cx + Math.cos(a) * r, y: b.cy + Math.sin(a) * r,
          vx: Math.cos(a) * 0.4 + (Math.random() - 0.5) * 0.6, vy: -0.6 - Math.random() * 0.9,
          life: 1, s: 1 + Math.random() * 2 });
      }
    }
    for (let i = b.embers.length - 1; i >= 0; i--) {
      const e = b.embers[i];
      if (burnForce == null) { e.x += e.vx; e.y += e.vy; e.vy -= 0.012; e.life -= 0.028; if (e.life <= 0) { b.embers.splice(i, 1); continue; } }
      c.fillStyle = `rgba(${b.accRGB},${(e.life * 0.7).toFixed(3)})`;
      c.beginPath(); c.arc(e.x, e.y, Math.max(0.4, e.s * e.life), 0, 7); c.fill();
    }
    c.globalCompositeOperation = 'source-over';
  }
  /* 点火闪 */
  if (u < 0.12) {
    const f = 1 - u / 0.12;
    c.globalCompositeOperation = 'lighter';
    const g = c.createRadialGradient(b.cx, b.cy, 0, b.cx, b.cy, 150);
    g.addColorStop(0, `rgba(255,255,255,${(0.5 * f).toFixed(3)})`);
    g.addColorStop(0.4, `rgba(${b.accRGB},${(0.4 * f).toFixed(3)})`);
    g.addColorStop(1, 'rgba(0,0,0,0)');
    c.fillStyle = g; c.fillRect(b.cx - 160, b.cy - 160, 320, 320);
    c.globalCompositeOperation = 'source-over';
  }
  if (u >= 1 && burnForce == null) {
    b.fade += 1;
    b.cv.style.opacity = Math.max(0, 1 - b.fade / 10).toFixed(2);
    if (b.fade > 10) { b.cv.remove(); burn = null; }
  }
}

/* v7.5 的等高线线条层（#dustcv：24 条横向波纹线 + 鼠标排斥 + 扫描波纹）已整体移除。
   移除原因：它垫在所有章节背景图下面，平时被盖住，全页只有收尾屏没图盖它 → 整屏露出，
   读作"底色上糊一层线条"的兜底纹理；而且每帧整屏重画 24 条折线是纯帧率开销。
   FREEZE / ACC / ACC_T 被角色色切换与图版系统共用，声明保留。 */
let FREEZE = false;
let ACC = [59, 130, 246], ACC_T = [147, 197, 253];

/* ===== 首屏画面活层 v8.9：场景化(首屏/管理员首屏/管理员章节/复核员火山) + 性能重构 + 滚动无缝衔接 =====
   性能：dpr 封顶 1.0；遮罩初始化时预缩放到画布尺寸；渐变全部初始化缓存(单位渐变+缩放)，每帧只改 globalAlpha；
   入场动画期间不画活层；透明度全走每帧插值，滚轮步进不跳变。
   v8.9：复核员火山改成"画面级流动"——WebGL 流动层让原画像素自己动（烟卷/火闪/岩浆爬/冲击波），2D 层只管抛射与闪电。 */
const skycv = document.getElementById('skycv'), skc = skycv.getContext('2d');
const admcv = document.getElementById('admcv'), adc = admcv.getContext('2d');
const rchcv = document.getElementById('rchcv'), rcc = rchcv.getContext('2d');
function mkImg(p) { const i = new Image(); i.src = '/login/' + p; (window.__IMGS = window.__IMGS || {})[p] = i; return i; }
const IMG = {
  heroFine: mkImg('proc-hero-mask.png'), heroWin: mkImg('proc-hero-maskwin.png'),
  rchPlume: mkImg('proc-recheck-plume.png'),
};
/* 确定性伪随机（结构动画参数不靠 Math.random，保证每次刷新一致） */
const rnd = (k) => { const x = Math.sin(k * 12.9898) * 43758.5453; return x - Math.floor(x); };
const AG = {"cx":1443.6,"cy":573.4,"R":333.3,"W":2560,"H":1440,"n":[[1334.0,337.3,86,94,123,4.6,255,0.625],[1326.8,292.4,80,87,108,4.6,254,0.408],[1326.1,425.5,122,126,141,4.6,255,-0.824],[1710.4,771.2,86,95,119,4.6,250,-0.082],[1336.6,505.2,90,94,107,4.6,252,-0.925],[1283.2,822.5,116,119,133,4.6,255,0.458],[1713.3,380.7,90,98,119,4.6,245,-0.105],[1761.3,602.5,137,135,140,4.6,255,0.289],[1731.2,529.8,95,104,125,4.6,255,-0.488],[1320.5,264.9,135,133,142,4.6,255,-0.083],[1224.3,766.5,133,128,137,4.6,255,0.481],[1298.6,856.7,118,118,128,4.6,255,-0.298],[1719.8,744.6,72,76,93,4.6,233,0.223],[1369.5,862.6,175,161,159,4.6,255,-0.444],[1272.6,400.0,134,130,135,4.6,249,-0.683],[1230.5,653.3,100,100,113,4.6,254,-0.731],[1667.8,508.8,100,106,128,4.6,253,-0.714],[1304.7,797.3,113,119,139,4.6,255,-0.613],[1732.0,683.4,88,93,107,4.6,241,-0.378],[1329.2,286.3,165,176,197,4.6,255,-0.374],[1643.6,724.1,152,154,160,4.6,255,0.66],[1484.3,495.5,110,123,146,4.6,254,-0.965],[1402.3,256.9,182,186,189,4.6,255,0.288],[1443.2,808.3,164,185,214,4.6,255,0.709],[1235.3,317.2,140,148,164,4.6,255,-0.135],[1609.0,843.4,164,162,173,4.6,255,-0.312],[1133.2,683.9,202,211,227,4.6,255,-0.151],[1381.2,504.2,152,157,171,4.6,255,0.96],[1120.5,597.8,210,207,203,4.6,254,0.234],[1701.4,481.0,99,104,122,4.6,252,0.57],[1283.2,856.6,135,139,154,4.6,255,0.215],[1235.0,466.9,143,155,171,4.6,255,0.712],[1432.4,240.8,201,196,199,4.6,255,-0.056],[1661.8,819.1,126,153,187,4.6,242,0.168],[1270.2,336.7,104,110,125,4.6,254,-0.474],[1178.0,375.8,182,189,207,4.6,255,-0.116],[1202.7,369.4,109,115,127,4.6,255,0.321],[1222.2,815.1,130,142,165,4.6,249,-0.181],[1741.8,679.7,95,90,113,4.6,237,0.313],[1263.7,698.7,169,164,174,4.6,255,0.753],[1381.3,858.1,87,95,115,4.6,238,0.485],[1772.7,621.6,74,85,108,4.6,225,-0.063],[1622.4,649.8,114,127,153,4.6,251,-0.812],[1627.8,319.4,133,146,172,4.6,245,0.337],[1187.5,561.5,138,126,135,4.6,253,0.639],[1421.2,333.7,86,91,105,4.6,232,0.692],[1328.8,734.5,97,105,123,4.6,242,0.805],[1414.3,905.3,196,207,222,4.6,255,0.024],[1216.1,392.0,112,126,149,4.6,248,-0.488],[1766.6,524.0,86,90,106,4.6,227,0.198],[1201.0,542.0,126,139,165,4.6,249,-0.679],[1404.4,443.5,130,141,161,4.6,255,-0.913],[1340.5,585.3,119,134,156,4.6,252,-0.95],[1696.8,669.7,202,210,224,4.6,255,0.583],[1477.7,409.0,159,152,156,4.6,253,-0.864],[1479.6,590.4,102,107,126,4.6,250,-0.993],[1424.1,731.1,190,200,211,4.6,255,0.879],[1684.9,662.4,199,194,201,4.6,255,-0.636],[1670.6,401.9,81,95,120,4.6,234,-0.521],[1750.2,699.8,77,89,112,4.6,221,-0.1],[1211.0,411.7,219,213,217,4.6,255,0.527],[1534.2,875.3,182,191,205,4.6,255,0.325],[1519.1,267.0,151,165,187,4.6,255,0.322],[1657.6,327.4,83,111,152,4.6,217,-0.208],[1611.3,362.1,132,138,158,4.6,255,0.587],[1538.4,365.8,175,169,180,4.6,255,0.729],[1559.7,402.0,170,167,180,4.6,255,-0.784],[1474.1,674.4,108,115,142,4.6,249,0.949],[1378.7,426.6,96,95,114,4.6,234,0.876],[1159.8,434.4,128,120,127,4.6,255,-0.318],[1595.8,276.9,189,191,200,4.6,255,-0.014],[1460.6,319.5,99,106,127,4.6,237,-0.646],[1406.5,362.8,98,108,128,4.6,241,-0.767],[1147.2,433.8,139,151,169,4.6,252,0.183],[1676.2,790.0,114,113,121,4.6,237,-0.301],[1724.4,564.2,122,125,143,4.6,253,0.538],[1536.7,439.2,104,106,127,4.6,240,0.872],[1286.4,392.2,93,91,114,4.6,227,0.694],[1246.7,615.6,150,158,174,4.6,255,0.797],[1482.6,294.9,99,111,132,4.6,245,0.537],[1133.1,683.6,154,165,186,4.6,247,0.152],[1202.7,802.5,108,107,120,4.6,247,0.071],[1149.3,574.8,122,119,122,4.6,234,-0.469],[1423.2,265.8,108,123,148,4.6,252,-0.38],[1197.3,688.3,213,219,226,4.6,255,0.579],[1678.2,582.9,127,122,129,4.6,244,-0.71],[1732.0,443.3,209,220,234,4.6,255,0.315],[1488.8,596.8,147,146,157,4.6,250,0.988],[1599.1,754.2,149,144,147,4.6,255,-0.698],[1529.9,734.7,141,145,165,4.6,251,-0.836],[1719.8,447.8,128,138,156,4.6,235,-0.414],[1250.4,478.0,66,74,93,4.6,215,-0.763],[1299.4,657.1,136,144,164,4.6,253,-0.866],[1541.7,524.3,142,140,158,4.6,255,0.944],[1260.8,543.2,169,177,195,4.6,255,0.831],[1568.9,723.4,124,122,139,4.6,249,0.81],[1173.8,481.8,117,125,140,4.6,244,-0.519],[1453.2,398.5,135,129,136,4.6,243,0.851],[1308.5,467.9,82,89,107,4.6,233,0.858],[1383.2,667.1,133,128,135,4.6,248,-0.942],[1165.7,719.3,216,221,228,4.6,255,-0.337],[1675.9,600.9,146,154,178,4.6,245,0.712],[1539.9,853.5,173,180,204,4.6,255,-0.459],[1257.0,310.2,168,178,196,4.6,255,0.25],[1175.3,650.7,124,137,156,4.6,245,-0.546],[1259.5,733.1,144,141,155,4.6,243,-0.682],[1522.2,254.8,132,147,168,4.6,238,-0.175],[1362.8,667.6,129,138,161,4.6,245,0.928],[1547.5,640.3,136,141,159,4.6,255,-0.929],[1651.5,436.0,215,214,222,4.6,255,0.664],[1157.5,627.8,80,88,106,4.6,231,0.487],[1663.0,749.9,204,209,218,4.6,254,-0.535],[1577.8,832.4,143,152,174,4.6,243,0.484],[1363.8,745.9,114,119,136,4.6,246,-0.822],[1627.8,441.1,98,112,134,4.6,245,-0.733],[1754.5,459.5,225,220,225,4.6,255,-0.113],[1462.7,688.3,156,156,170,4.6,251,-0.937],[1652.6,783.0,165,183,199,4.6,255,0.459],[1343.4,802.9,211,226,244,4.6,255,0.66],[1588.7,565.2,132,133,148,4.6,248,-0.9],[1412.6,804.6,151,149,161,4.6,250,-0.714],[1166.0,499.3,133,138,156,4.6,247,0.507],[1125.5,515.8,95,103,125,4.6,231,0.244],[1562.3,491.1,87,93,121,4.6,232,-0.901],[1117.0,588.0,73,80,93,4.6,214,-0.195],[1331.1,886.9,204,203,213,4.6,255,0.033],[1121.1,503.5,229,221,216,4.6,255,-0.141],[1359.6,321.9,99,113,133,4.6,220,-0.606],[1551.8,335.8,109,130,151,4.6,228,-0.622],[1223.8,774.5,117,118,129,4.6,229,-0.449],[1698.6,371.5,78,95,116,4.6,201,0.218],[1615.4,581.1,144,144,162,4.6,254,0.857],[1259.3,563.7,185,204,225,4.6,255,-0.833],[1466.5,505.7,84,87,108,4.6,225,0.977],[1615.5,494.6,105,104,113,4.6,229,0.823],[1512.2,282.5,104,107,118,4.6,233,-0.443],[1172.8,748.4,177,179,188,4.6,255,0.253],[1610.3,324.5,117,119,130,4.6,227,-0.438],[1749.8,597.3,164,181,201,4.6,247,-0.389],[1569.5,648.2,193,188,199,4.6,254,0.898],[1772.8,540.4,103,103,115,4.6,217,-0.12],[1513.4,795.8,131,140,151,4.6,253,0.715],[1528.5,895.1,196,199,213,4.6,254,-0.061],[1492.2,817.2,161,162,173,4.6,255,-0.666],[1416.4,546.1,151,149,160,4.6,253,-0.993],[1326.9,590.7,116,118,129,4.6,237,0.935],[1608.7,862.9,139,149,174,4.6,241,0.001],[1448.8,887.3,136,144,164,4.6,255,-0.335],[1401.2,588.2,111,128,157,4.6,233,0.991],[1436.7,886.9,164,156,156,4.6,246,0.339]],"e":[[0,77],[0,1],[0,45],[1,103],[1,22],[2,14],[2,51],[2,4],[3,59],[3,74],[3,12],[4,52],[4,51],[5,10],[5,30],[5,118],[6,63],[6,115],[6,130],[7,38],[7,49],[7,75],[8,138],[8,90],[8,16],[9,19],[9,24],[9,32],[10,84],[10,136],[11,13],[11,37],[11,125],[12,38],[12,33],[13,147],[13,17],[14,91],[14,48],[15,92],[15,104],[15,105],[16,85],[16,114],[17,105],[17,129],[17,113],[18,138],[18,59],[18,57],[19,34],[19,127],[19,83],[20,53],[20,117],[20,95],[21,123],[21,144],[21,54],[22,62],[22,32],[23,141],[23,56],[23,118],[24,35],[24,34],[25,102],[25,74],[25,146],[26,100],[26,124],[26,80],[27,68],[27,133],[27,148],[28,122],[28,80],[28,110],[29,109],[29,75],[29,86],[30,125],[30,81],[31,60],[31,98],[31,94],[32,106],[32,83],[33,146],[33,117],[34,48],[14,34],[35,69],[35,73],[36,60],[36,103],[36,73],[37,81],[37,129],[38,53],[39,46],[39,78],[39,84],[40,149],[40,118],[5,40],[41,59],[41,140],[41,138],[42,108],[42,57],[42,85],[43,64],[43,130],[43,62],[44,121],[44,110],[44,78],[45,79],[45,97],[46,118],[46,107],[47,125],[47,149],[47,142],[48,69],[49,86],[49,140],[50,132],[50,96],[50,91],[51,54],[52,144],[52,92],[53,101],[54,66],[54,72],[55,144],[55,108],[21,55],[56,67],[56,107],[57,85],[57,111],[58,90],[58,114],[58,137],[60,77],[61,112],[61,149],[61,142],[62,79],[63,137],[63,70],[64,65],[64,109],[65,76],[65,97],[66,114],[66,128],[67,87],[67,139],[68,97],[68,98],[69,96],[70,106],[43,70],[71,72],[71,135],[71,128],[72,127],[73,122],[74,111],[75,101],[76,93],[76,97],[31,77],[77,98],[78,94],[78,145],[65,79],[80,136],[81,136],[82,104],[50,82],[82,96],[83,135],[71,83],[84,110],[86,130],[87,148],[87,93],[88,111],[88,89],[42,88],[89,116],[89,108],[90,115],[91,132],[92,99],[93,133],[93,134],[94,145],[94,98],[95,139],[95,141],[27,98],[99,116],[99,113],[100,129],[100,104],[101,131],[102,143],[102,147],[24,103],[105,129],[106,135],[107,145],[108,119],[109,134],[112,117],[112,141],[113,120],[115,140],[108,116],[119,123],[42,119],[120,143],[17,120],[121,122],[60,121],[66,123],[124,126],[82,124],[69,126],[122,126],[34,127],[128,137],[128,135],[131,139],[131,134],[52,132],[87,133],[138,140],[87,139],[142,146],[142,147],[89,143],[145,148],[0,122],[2,9],[18,58],[40,148],[1,43],[47,100],[59,131],[62,75],[72,92],[86,114],[73,94],[109,140],[111,113],[88,114],[57,120],[118,133],[84,141],[65,145]],"sp":[[0,22],[1,60],[2,34],[3,41],[4,92],[5,125],[6,140],[7,59],[8,18],[9,35],[10,110],[11,30],[12,20],[13,102],[14,51],[15,100],[16,66],[15,17],[18,85],[14,19],[20,131],[21,108],[22,106],[23,67],[24,73],[25,143],[26,37],[27,93],[28,136],[29,131],[30,149],[0,31],[1,32],[25,33],[9,34],[35,96],[31,36],[37,136],[38,49],[39,94],[40,141],[41,115],[42,55],[6,43]]};
/* 单位渐变缓存：径向(1,0.5,0) 与 线性(沿x/沿y)，画时 translate+scale+globalAlpha */
const UG = {};
function unitRadial(ctx, stops) { const g = ctx.createRadialGradient(0, 0, 0, 0, 0, 1); stops.forEach(s => g.addColorStop(s[0], s[1])); return g; }
function unitLinX(ctx, stops) { const g = ctx.createLinearGradient(0, 0, 1, 0); stops.forEach(s => g.addColorStop(s[0], s[1])); return g; }
function unitLinY(ctx, stops) { const g = ctx.createLinearGradient(0, 0, 0, 1); stops.forEach(s => g.addColorStop(s[0], s[1])); return g; }
UG.warm = unitRadial(skc, [[0, 'rgba(255,228,194,1)'], [0.55, 'rgba(255,216,180,0.55)'], [1, 'rgba(255,210,170,0)']]);
UG.cool = unitRadial(skc, [[0, 'rgba(214,232,255,1)'], [0.5, 'rgba(190,216,255,0.5)'], [1, 'rgba(180,210,255,0)']]);
UG.glare = unitRadial(skc, [[0, 'rgba(255,208,142,1)'], [0.35, 'rgba(255,178,98,0.28)'], [1, 'rgba(255,170,90,0)']]);
UG.band = unitLinX(skc, [[0, 'rgba(255,190,120,0)'], [0.5, 'rgba(255,216,162,1)'], [1, 'rgba(255,190,120,0)']]);
UG.ray = unitLinX(skc, [[0, 'rgba(255,198,130,1)'], [0.45, 'rgba(255,188,122,0.62)'], [1, 'rgba(255,180,110,0)']]);
UG.magma = unitRadial(skc, [[0, 'rgba(255,232,255,1)'], [0.30, 'rgba(255,120,225,0.55)'], [1, 'rgba(230,70,190,0)']]);
UG.smoke = unitRadial(skc, [[0, 'rgba(214,186,232,1)'], [0.55, 'rgba(190,160,214,0.45)'], [1, 'rgba(170,140,200,0)']]);
UG.beam = unitLinY(skc, [[0, 'rgba(190,224,255,0)'], [0.25, 'rgba(200,230,255,0.8)'], [0.75, 'rgba(190,224,255,0.5)'], [1, 'rgba(180,220,255,0)']]);

/* ===== 复核员火山：WebGL 流动层（#rchgl）——让原画本身的像素动起来 =====
   烟往上卷（两相位流场）、火柱闪动、岩浆沿亮线往下爬、喷发时冲击波把画面推开。
   WebGL 读不了 file:// 图片（跨源污染），纹理必须内嵌 data URL（window.__RCH_GL）；
   拿不到 WebGL / 纹理没加载完时自动退回"静态原画 + 2D 叠加层"，不影响页面。 */
const RCHGL = (function () {
  const cv = document.getElementById('rchgl'), D = window.__RCH_GL;
  if (!cv || !D) return null;
  const opt = { alpha: false, antialias: false, depth: false, stencil: false, powerPreference: 'high-performance' };
  let gl = null;
  try { gl = cv.getContext('webgl2', opt) || cv.getContext('webgl', opt); } catch (e) { gl = null; }
  if (!gl) return null;
  const gl2 = (typeof WebGL2RenderingContext !== 'undefined') && gl instanceof WebGL2RenderingContext;
  const VS = 'attribute vec2 p; varying vec2 vUv; void main(){ vUv = vec2(p.x*0.5+0.5, 0.5-p.y*0.5); gl_Position = vec4(p,0.,1.); }';
  const FS = `
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
varying vec2 vUv;
uniform sampler2D uBase, uMask, uLava;
uniform float uTime, uEnv, uShockR, uShockA, uFlash, uAsp;
uniform vec2 uCrater;
float hash(vec2 p){ vec3 q = fract(vec3(p.xyx) * .1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
float vn(vec2 p){ vec2 i = floor(p), f = fract(p); f = f*f*(3.-2.*f);
  return mix(mix(hash(i), hash(i+vec2(1.,0.)), f.x), mix(hash(i+vec2(0.,1.)), hash(i+vec2(1.,1.)), f.x), f.y); }
float fbm(vec2 p){ float s = 0., a = .5; for (int i = 0; i < 3; i++) { s += a * vn(p); p = p * 2.03 + vec2(13.7, 7.9); a *= .5; } return s; }
float fbm2(vec2 p){ return .62 * vn(p) + .38 * vn(p * 2.03 + vec2(13.7, 7.9)); }
void main(){
  vec2 uv = vUv;
  vec2 asp = vec2(uAsp, 1.);                       /* 屏幕等比坐标：噪声不被画面压扁 */
  float m  = texture2D(uMask, uv).r;               /* 烟罩（已膨胀羽化）：位移权重，罩外位移为 0 → 山体天空锁死 */
  float lv = texture2D(uLava, uv).r;               /* 熔岩亮线 */
  vec2 dc = (uv - uCrater) * asp;
  float dist = length(dc);
  vec2 dir = dc / max(dist, 1e-4);
  float sky = 1. - smoothstep(uCrater.y + 0.015, uCrater.y + 0.085, uv.y);   /* 山体不参与冲击波 */
  /* 烟：静态流场（向上为主 + 卷动），两相位推进 → 画面内容真的在往上走；相位归零那一侧权重为 0，不跳变
     流场用低频两倍频，场越平滑，两相位叠化时的重影越像"拉伸"而不是"双影" */
  vec2 q = uv * asp * 1.9;
  float n1 = fbm2(q + vec2(0., -uTime * 0.05));
  float n2 = fbm2(q * 1.8 + vec2(5.2, -uTime * 0.08) + 3.7);
  vec2 flow = vec2((n1 - .5) * 1.6, -(0.5 + 1.2 * n2));
  float amp = m * (0.026 + 0.018 * uEnv);
  float p0 = fract(uTime * 0.28), p1 = fract(uTime * 0.28 + .5);
  /* 细碎翻卷（两相位共用 → 不产生重影）：大块缓慢翻滚 + 细碎快速抖动
     大块幅度刻意压小：幅度一大就成了"液化滤镜"，烟的团块结构会被抹平 */
  vec2 roll = vec2(fbm(q * 1.6 + vec2(uTime * 0.11, -uTime * 0.33)) - .5, fbm(q * 1.6 + vec2(4.4, -uTime * 0.31)) - .5) * 0.012 * m * (1. + 0.6 * uEnv);
  vec2 wob = vec2(fbm(q * 4.2 + vec2(0., -uTime * 0.55)) - .5, fbm(q * 4.2 + vec2(9.1, -uTime * 0.55)) - .5) * 0.022 * m * (1. + 1.0 * uEnv);
  /* 喷发：火山口把烟往外顶 + 向外扩散的冲击波 + 火山口热浪折射 */
  float push = uEnv * exp(-dist * 4.2) * 0.034 * (0.7 + 0.3 * sin(dist * 26. - uTime * 5.)) * sky;   /* 只顶火山口以上的烟，不推山体 */
  vec2 ring = dir / asp * exp(-pow((dist - uShockR) / 0.045, 2.)) * uShockA * 0.018 * sky;
  float hz = 1. - smoothstep(uCrater.y - 0.01, uCrater.y + 0.09, uv.y);   /* 热浪只作用在火山口及上方，山体岩面保持锁死 */
  vec2 hs = vec2(vn(uv * asp * 34. + vec2(0., -uTime * 2.6)) - .5, vn(uv * asp * 34. + vec2(7.3, -uTime * 2.6)) - .5) * exp(-dist * 5.5) * (0.003 + 0.005 * uEnv) * hz;
  vec2 off = roll + wob + dir / asp * push + ring + hs;
  vec3 cA = texture2D(uBase, uv - flow * (p0 * amp) + off).rgb;
  vec3 cB = texture2D(uBase, uv - flow * (p1 * amp) + off).rgb;
  vec3 col = mix(cA, cB, abs(1. - 2. * p0));
  /* 火柱闪动：亮且偏暖的像素按噪声明暗起伏（一直有，喷发时更猛） */
  float lum = dot(col, vec3(.299, .587, .114));
  float warm = clamp((col.r - col.b) * 2.2, 0., 1.);
  float fire = smoothstep(.42, .80, lum) * (0.35 + 0.65 * warm);
  float fl = fbm(vec2(uv.x * 9., uv.y * 5.5 - uTime * 1.5));
  col *= 1. + fire * (fl - .5) * (0.80 + 1.2 * uEnv);
  col += vec3(1., .42, .78) * fire * uEnv * 0.16;
  /* 岩浆：亮带沿山坡往下爬 */
  vec2 ldir = vec2(-0.391, 0.921);
  float crawl = fbm(vec2(dot(uv, ldir) * 16. - uTime * 0.55, 3.3 + dot(uv, vec2(ldir.y, -ldir.x)) * 5.));
  col *= 1. + lv * (crawl - .5) * 1.5;
  col += vec3(1., .35, .72) * lv * crawl * crawl * (0.20 + 0.35 * uEnv);
  /* 烟体被火光照亮 + 闪电照亮云体 */
  col += vec3(1., .38, .76) * exp(-dist * 3.4) * uEnv * 0.16 * (0.3 + 0.7 * m);
  col += vec3(.62, .58, 1.) * m * uFlash * (0.25 + 0.75 * fbm(uv * asp * 4.5 + uTime * 1.3)) * 0.72;   /* 闪电照亮云体：幅度压到七成，避免大面积高频闪烁 */
  gl_FragColor = vec4(col, 1.);
}`;
  function mk(type, src) {
    const s = gl.createShader(type); gl.shaderSource(s, src); gl.compileShader(s);
    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) { console.warn('[rchgl] shader', gl.getShaderInfoLog(s)); return null; }
    return s;
  }
  const vs = mk(gl.VERTEX_SHADER, VS), fs = mk(gl.FRAGMENT_SHADER, FS);
  if (!vs || !fs) return null;
  const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs);
  gl.bindAttribLocation(pr, 0, 'p'); gl.linkProgram(pr);
  if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) { console.warn('[rchgl] link', gl.getProgramInfoLog(pr)); return null; }
  gl.useProgram(pr);
  const buf = gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER, buf);
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
  gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
  const U = {};
  ['uBase', 'uMask', 'uLava', 'uTime', 'uEnv', 'uShockR', 'uShockA', 'uFlash', 'uAsp', 'uCrater'].forEach(k => { U[k] = gl.getUniformLocation(pr, k); });
  gl.uniform1i(U.uBase, 0); gl.uniform1i(U.uMask, 1); gl.uniform1i(U.uLava, 2);
  const tex = [null, null, null]; let ready = 0;
  function load(i, url, mip) {
    const im = new Image();
    im.onload = function () {
      const t = gl.createTexture(); gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, t);
      gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, false);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, im);
      if (mip && gl2) { gl.generateMipmap(gl.TEXTURE_2D); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR); }
      else gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
      tex[i] = t; ready++;
    };
    im.onerror = function () { console.warn('[rchgl] texture fail', i); };
    im.src = url;
  }
  load(0, D.base, true); load(1, D.mask, false); load(2, D.lava, false);
  return {
    cv, ok: true, get ready() { return ready === 3; },
    resize(w, h) {                                    /* 内部分辨率封顶 2048 宽，着色器开销与屏幕尺寸解耦 */
      const W = Math.max(2, Math.min(2048, Math.round(w))), H = Math.max(2, Math.round(W * h / Math.max(1, w)));
      if (cv.width !== W || cv.height !== H) { cv.width = W; cv.height = H; }
    },
    draw(t, env, sr, sa, flash, crater) {
      if (ready < 3) return false;
      gl.viewport(0, 0, cv.width, cv.height);
      gl.uniform1f(U.uTime, Math.min(t, 86400)); gl.uniform1f(U.uEnv, env);
      gl.uniform1f(U.uShockR, sr); gl.uniform1f(U.uShockA, sa); gl.uniform1f(U.uFlash, flash);
      gl.uniform1f(U.uAsp, cv.width / cv.height); gl.uniform2f(U.uCrater, crater[0], crater[1]);
      for (let i = 0; i < 3; i++) { gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, tex[i]); }
      gl.drawArrays(gl.TRIANGLES, 0, 3);
      return true;
    }
  };
})();

/* ===== 内容操作员：光河 WebGL 流动层（#opgl）——原画的光河沿笔触方向流进光门 =====
   流场不是手画的：流向图 op_dir 由原画笔触方向（结构张量）算出，符号统一朝光门；
   河道遮罩 op_mask 之外位移严格为 0 → 天空、远海、光门全部锁死，只有河在流。
   摄像机：以光门为锚点推近 + 地平面视差（近处水面位移大，远处海面与天空几乎不动）。 */
const OPGL = (function () {
  const cv = document.getElementById('opgl'), D = window.__OP_GL;
  if (!cv || !D) return null;
  const opt = { alpha: false, antialias: false, depth: false, stencil: false, powerPreference: 'high-performance' };
  let gl = null;
  try { gl = cv.getContext('webgl2', opt) || cv.getContext('webgl', opt); } catch (e) { gl = null; }
  if (!gl) return null;
  const gl2 = (typeof WebGL2RenderingContext !== 'undefined') && gl instanceof WebGL2RenderingContext;
  const VS = 'attribute vec2 p; varying vec2 vUv; void main(){ vUv = vec2(p.x*0.5+0.5, 0.5-p.y*0.5); gl_Position = vec4(p,0.,1.); }';
  const FS = `
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
varying vec2 vUv;
uniform sampler2D uBase, uMask, uDir;
uniform float uTime, uAsp, uHorizon, uZoom, uScanR, uScanA, uGlow, uAmp, uSpd;
uniform vec2 uPortal, uShift;
float hash(vec2 p){ vec3 q = fract(vec3(p.xyx) * .1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
float vn(vec2 p){ vec2 i = floor(p), f = fract(p); f = f*f*(3.-2.*f);
  return mix(mix(hash(i), hash(i+vec2(1.,0.)), f.x), mix(hash(i+vec2(0.,1.)), hash(i+vec2(1.,1.)), f.x), f.y); }
float fbm(vec2 p){ float s = 0., a = .5; for (int i = 0; i < 3; i++) { s += a * vn(p); p = p * 2.03 + vec2(13.7, 7.9); a *= .5; } return s; }
/* 稀疏亮点：格子内随机落点 + 各自闪烁（只有两成格子有亮点） */
float glint(vec2 p, float t){
  vec2 g = floor(p), f = fract(p);
  float h = hash(g);
  vec2 c = vec2(hash(g + 7.13), hash(g + 3.71)) * .6 + .2;
  float dd = length(f - c);
  float tw = .5 + .5 * sin(t * (1.6 + 2.6 * h) + h * 40.);
  return smoothstep(.11, 0., dd) * step(.80, h) * tw;
}
void main(){
  vec2 uv = vUv;
  vec2 asp = vec2(uAsp, 1.);                        /* 屏幕等比坐标 */
  /* 摄像机：以光门为锚点推近；地平面视差——越近的水面位移越大，天空/远海几乎不动 */
  float depth = clamp((uv.y - uHorizon) / (1. - uHorizon), 0., 1.);
  vec2 uvS = uPortal + (uv - uPortal) / uZoom + uShift * (.22 + .78 * depth * depth);
  uvS = clamp(uvS, vec2(.002), vec2(.998));
  float m = texture2D(uMask, uvS).r;                /* 河道权重：罩外位移严格 0 */
  vec2 d  = texture2D(uDir, uvS).rg * 2. - 1.;      /* 笔触方向（像素空间单位向量，符号朝光门） */
  vec2 fl = vec2(d.x / uAsp, d.y) * m * uAmp;      /* 换成 uv 位移：x 要除以宽高比，否则方向被拉横 */
  /* 河：两相位流场把原画像素沿笔触方向往光门推；相位归零那一侧权重为 0，不跳变。
     笔触本身沿流向拉长，所以两相位叠化时的"错位"是顺着笔触方向糊开，看不出重影 */
  float p0 = fract(uTime * uSpd), p1 = fract(uTime * uSpd + .5);
  float w = abs(1. - 2. * p0);
  vec2 q = uvS * asp * 2.3;
  vec2 off = (vec2(fbm(q * 1.5 + vec2(uTime * .09, -uTime * .22)), fbm(q * 1.5 + vec2(4.4, -uTime * .20))) - .5) * .028 * m
           + (vec2(fbm(q * 4.2 + vec2(0., -uTime * .46)), fbm(q * 4.2 + vec2(9.1, -uTime * .46))) - .5) * .032 * m;
  vec3 cA = texture2D(uBase, uvS - fl * p0 + off).rgb;
  vec3 cB = texture2D(uBase, uvS - fl * p1 + off).rgb;
  vec3 col = mix(cA, cB, w);
  /* 河面碎光：亮点格子跟着流场走（同样两相位），所以光点是顺流而上而不是原地闪 */
  vec2 sq = uvS * asp, fo = fl * asp;
  float gA = glint((sq - fo * p0) * 46., uTime), gB = glint((sq - fo * p1) * 46., uTime);
  col += vec3(.55, 1., .86) * mix(gA, gB, w) * m * .85;
  /* 光门呼吸 + 雷达脉冲（从光门沿河道扫出去，扫到的地方河水被点亮） */
  float pd = length((uv - uPortal) * asp);
  col += vec3(.42, .82, 1.) * exp(-pd * 5.2) * (.10 + .05 * sin(uTime * .8)) * uGlow;
  float ring = exp(-pow((pd - uScanR) / .034, 2.)) * uScanA;
  col += vec3(.28, 1., .76) * ring * (.16 + .84 * m) * .50;
  col *= 1. + m * .05;
  gl_FragColor = vec4(col, 1.);
}`;
  function mk(type, src) {
    const s = gl.createShader(type); gl.shaderSource(s, src); gl.compileShader(s);
    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) { console.warn('[opgl] shader', gl.getShaderInfoLog(s)); return null; }
    return s;
  }
  const vs = mk(gl.VERTEX_SHADER, VS), fs = mk(gl.FRAGMENT_SHADER, FS);
  if (!vs || !fs) return null;
  const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs);
  gl.bindAttribLocation(pr, 0, 'p'); gl.linkProgram(pr);
  if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) { console.warn('[opgl] link', gl.getProgramInfoLog(pr)); return null; }
  gl.useProgram(pr);
  const buf = gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER, buf);
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
  gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
  const U = {};
  ['uBase', 'uMask', 'uDir', 'uTime', 'uAsp', 'uHorizon', 'uZoom', 'uScanR', 'uScanA', 'uGlow', 'uAmp', 'uSpd', 'uPortal', 'uShift'].forEach(k => { U[k] = gl.getUniformLocation(pr, k); });
  gl.uniform1i(U.uBase, 0); gl.uniform1i(U.uMask, 1); gl.uniform1i(U.uDir, 2);
  /* 可调参数：amp=流向位移幅度（占画面高的比例，两相位叠化的糊宽≈amp/2），spd=流速（每秒走多少个周期） */
  const tune = { amp: 0.060, spd: 0.30 };
  const tex = [null, null, null]; let ready = 0;
  function load(i, url, mip) {
    const im = new Image();
    im.onload = function () {
      const t = gl.createTexture(); gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, t);
      gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, false);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, im);
      if (mip && gl2) { gl.generateMipmap(gl.TEXTURE_2D); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR); }
      else gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
      tex[i] = t; ready++;
    };
    im.onerror = function () { console.warn('[opgl] texture fail', i); };
    im.src = url;
  }
  load(0, D.base, true); load(1, D.mask, false); load(2, D.dir, false);
  return {
    cv, ok: true, tune: tune, get ready() { return ready === 3; },
    resize(w, h) {
      const W = Math.max(2, Math.min(2048, Math.round(w))), H = Math.max(2, Math.round(W * h / Math.max(1, w)));
      if (cv.width !== W || cv.height !== H) { cv.width = W; cv.height = H; }
    },
    draw(t, o) {
      if (ready < 3) return false;
      gl.viewport(0, 0, cv.width, cv.height);
      gl.uniform1f(U.uTime, Math.min(t, 86400)); gl.uniform1f(U.uAsp, cv.width / cv.height);
      gl.uniform1f(U.uHorizon, OP.horizon); gl.uniform1f(U.uZoom, o.zoom);
      gl.uniform1f(U.uScanR, o.scanR); gl.uniform1f(U.uScanA, o.scanA); gl.uniform1f(U.uGlow, o.glow);
      gl.uniform1f(U.uAmp, o.amp != null ? o.amp : tune.amp); gl.uniform1f(U.uSpd, o.spd != null ? o.spd : tune.spd);
      gl.uniform2f(U.uPortal, OP.portal[0], OP.portal[1]); gl.uniform2f(U.uShift, o.sx, o.sy);
      for (let i = 0; i < 3; i++) { gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, tex[i]); }
      gl.drawArrays(gl.TRIANGLES, 0, 3);
      return true;
    }
  };
})();
/* 光河结构常量：由 make_op_gl_assets.py 从原画量出来（地平线 y / 光门中心） */
const OP = { horizon: 0.3465, portal: [0.8213, 0.2725] };

/* ===== 运营经理：金色星盘 WebGL 活层（#mgrgl）——轮盘绕光核刚性转动 + 裁决指针 + 光柱金尘 + 地面涟漪 =====
   位移场不是手画的：mgr_dir = A·J·A⁻¹·(p−光核)，A 是从原画外圈拟合出来的椭圆（轴比 / 倾角），
   模长随半径线性增长 → 内圈慢、外圈快；换到盘面坐标里它就是纯旋转，所以两相位叠化读作"整盘在转"而不是"贴图在滑"。
   轮盘遮罩 mgr_mask 之外位移严格为 0 → 大厅、剪影、控制台、地面全部锁死；
   光柱（下落金尘）与地面涟漪不做像素位移，按同一套常量在着色器里程序化生成，免得把剪影和控制台一起拖动。
   摄像机：以光核为锚点推近 + 视差（地面更近 → 吃得多），全部在着色器里做。 */
const MGRGL = (function () {
  const cv = document.getElementById('mgrgl'), D = window.__MGR_GL;
  if (!cv || !D) return null;
  const opt = { alpha: false, antialias: false, depth: false, stencil: false, powerPreference: 'high-performance' };
  let gl = null;
  try { gl = cv.getContext('webgl2', opt) || cv.getContext('webgl', opt); } catch (e) { gl = null; }
  if (!gl) return null;
  const gl2 = (typeof WebGL2RenderingContext !== 'undefined') && gl instanceof WebGL2RenderingContext;
  const VS = 'attribute vec2 p; varying vec2 vUv; void main(){ vUv = vec2(p.x*0.5+0.5, 0.5-p.y*0.5); gl_Position = vec4(p,0.,1.); }';
  const FS = `
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
varying vec2 vUv;
uniform sampler2D uBase, uMask, uDir;
uniform float uTime, uAsp, uZoom, uAmp, uSpd, uGlow, uHandSpd, uHandA;
uniform vec2 uCore, uShift;
uniform vec4 uAinv, uBeam, uFloor;
float hash(vec2 p){ vec3 q = fract(vec3(p.xyx) * .1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
/* 光柱金尘：格子内随机落点，整格下移 → 粒子连续下落（格子跟着粒子走，不会在边界跳变），各自闪烁 */
float dust(vec2 p, float t){
  vec2 g = floor(p), f = fract(p);
  float h = hash(g);
  vec2 c = vec2(.18 + .64 * hash(g + 7.13), .16 + .68 * hash(g + 3.71));
  float dd = length(f - c);
  float tw = .45 + .55 * sin(t * (1.3 + 2.5 * h) + h * 40.);
  return smoothstep(.14, 0., dd) * step(.52, h) * tw;
}
void main(){
  vec2 uv = vUv;
  vec2 asp = vec2(uAsp, 1.);
  /* 摄像机：以光核为锚点推近；地面更近 → 视差吃得多 */
  float depth = clamp((uv.y - uFloor.z) / (1. - uFloor.z), 0., 1.);
  vec2 uvS = uCore + (uv - uCore) / uZoom + uShift * (.42 + .58 * depth);
  uvS = clamp(uvS, vec2(.002), vec2(.998));
  float m = texture2D(uMask, uvS).r;                /* 轮盘权重：罩外位移严格 0 */
  vec2 d  = texture2D(uDir, uvS).rg * 2. - 1.;      /* 旋转速度场（非单位向量：模长随半径线性增长） */
  vec2 fl = vec2(d.x / uAsp, d.y) * m * uAmp;       /* 换成 uv 位移：x 要除以宽高比，否则方向被拉横 */
  float p0 = fract(uTime * uSpd), p1 = fract(uTime * uSpd + .5);
  float w = abs(1. - 2. * p0);
  vec3 col = mix(texture2D(uBase, uvS - fl * p0).rgb, texture2D(uBase, uvS - fl * p1).rgb, w);
  /* 盘面坐标 q = A⁻¹·rel：|q| = 1 是外圈，轮盘在盘面里是刚性旋转（角速度处处相同） */
  vec2 rel = (uvS - uCore) * asp;
  vec2 q = vec2(uAinv.x * rel.x + uAinv.y * rel.y, uAinv.z * rel.x + uAinv.w * rel.y);
  float rn = length(q);
  /* 裁决指针：跟着轮盘转的扫针（盘面角度 = ω·t），身后拖一条渐隐光尾，扫到的地方金漆被点亮 */
  float da = atan(q.y, q.x) - (uTime * uHandSpd + 2.1);
  da = atan(sin(da), cos(da));
  float hand = (da < 0. ? exp(da * 4.4) : exp(-da * 44.)) * smoothstep(.07, .24, rn);
  col += vec3(1., .80, .40) * hand * m * .52 * uHandA;
  /* 光核呼吸 */
  float cd = length(rel);
  col += vec3(1., .76, .34) * exp(-cd * 8.5) * (.13 + .08 * sin(uTime * 1.15)) * uGlow;
  col += vec3(1., .90, .62) * exp(-cd * 32.) * (.20 + .12 * sin(uTime * 2.3 + 1.)) * uGlow;
  /* 光柱里下落的金尘（光柱越往下越宽） */
  float by = clamp((uvS.y - uBeam.z) / (uBeam.w - uBeam.z), 0., 1.);
  float bx = (uvS.x - uBeam.x) / (uBeam.y * (1. + 1.3 * by));
  float beamM = exp(-bx * bx * 1.3) * smoothstep(uBeam.z - .01, uBeam.z + .08, uvS.y) * (1. - smoothstep(uBeam.w - .02, uBeam.w + .05, uvS.y));
  vec2 dq = vec2((uvS.x - uBeam.x) * uAsp * 34., uvS.y * 15.);
  dq.y -= uTime * 1.5;
  col += vec3(1., .85, .52) * dust(dq, uTime) * beamM * .60;
  /* 地面涟漪：从光柱落点向外扩散（纵向压扁 = 透视） */
  vec2 fp = (uvS - uFloor.xy) * asp; fp.y /= uFloor.w;
  float fr = length(fp);
  float rip = 0.;
  for (int i = 0; i < 3; i++) {
    float ph = fract(uTime * .13 + float(i) * .3333);
    rip += exp(-pow((fr - ph * .78) / .020, 2.)) * (1. - ph) * smoothstep(0., .08, ph);
  }
  col += vec3(1., .74, .32) * rip * .20 * smoothstep(uFloor.z - .005, uFloor.z + .03, uvS.y);
  col *= 1. + m * .04;
  gl_FragColor = vec4(col, 1.);
}`;
  function mk(type, src) {
    const s = gl.createShader(type); gl.shaderSource(s, src); gl.compileShader(s);
    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) { console.warn('[mgrgl] shader', gl.getShaderInfoLog(s)); return null; }
    return s;
  }
  const vs = mk(gl.VERTEX_SHADER, VS), fs = mk(gl.FRAGMENT_SHADER, FS);
  if (!vs || !fs) return null;
  const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs);
  gl.bindAttribLocation(pr, 0, 'p'); gl.linkProgram(pr);
  if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) { console.warn('[mgrgl] link', gl.getProgramInfoLog(pr)); return null; }
  gl.useProgram(pr);
  const buf = gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER, buf);
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
  gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
  const U = {};
  ['uBase', 'uMask', 'uDir', 'uTime', 'uAsp', 'uZoom', 'uAmp', 'uSpd', 'uGlow', 'uHandSpd', 'uHandA', 'uCore', 'uShift', 'uAinv', 'uBeam', 'uFloor'].forEach(k => { U[k] = gl.getUniformLocation(pr, k); });
  gl.uniform1i(U.uBase, 0); gl.uniform1i(U.uMask, 1); gl.uniform1i(U.uDir, 2);
  /* 可调参数：amp=外圈每相位位移（占画面高的比例），spd=相位频率（每秒几个周期），hand=裁决指针亮度 */
  const tune = { amp: 0.050, spd: 0.18, hand: 1 };
  const tex = [null, null, null]; let ready = 0;
  function load(i, url, mip) {
    const im = new Image();
    im.onload = function () {
      const t = gl.createTexture(); gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, t);
      gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, false);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, im);
      if (mip && gl2) { gl.generateMipmap(gl.TEXTURE_2D); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR); }
      else gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
      tex[i] = t; ready++;
    };
    im.onerror = function () { console.warn('[mgrgl] texture fail', i); };
    im.src = url;
  }
  load(0, D.base, true); load(1, D.mask, false); load(2, D.dir, false);
  return {
    cv, ok: true, tune: tune, get ready() { return ready === 3; },
    resize(w, h) {
      const W = Math.max(2, Math.min(2048, Math.round(w))), H = Math.max(2, Math.round(W * h / Math.max(1, w)));
      if (cv.width !== W || cv.height !== H) { cv.width = W; cv.height = H; }
    },
    draw(t, o) {
      if (ready < 3) return false;
      const amp = o.amp != null ? o.amp : tune.amp, spd = o.spd != null ? o.spd : tune.spd;
      gl.viewport(0, 0, cv.width, cv.height);
      gl.uniform1f(U.uTime, Math.min(t, 86400)); gl.uniform1f(U.uAsp, cv.width / cv.height);
      gl.uniform1f(U.uZoom, o.zoom);
      gl.uniform1f(U.uAmp, amp); gl.uniform1f(U.uSpd, spd); gl.uniform1f(U.uGlow, o.glow);
      gl.uniform1f(U.uHandA, o.hand != null ? o.hand : tune.hand);
      gl.uniform1f(U.uHandSpd, amp / MGR.ref * spd);   /* 盘面角速度 = 每相位转角 × 相位频率 → 指针和轮盘同速 */
      gl.uniform2f(U.uCore, MGR.core[0], MGR.core[1]); gl.uniform2f(U.uShift, o.sx, o.sy);
      gl.uniform4f(U.uAinv, MGR.ainv[0], MGR.ainv[1], MGR.ainv[2], MGR.ainv[3]);
      gl.uniform4f(U.uBeam, MGR.beam[0], MGR.beam[1], MGR.beam[2], MGR.beam[3]);
      gl.uniform4f(U.uFloor, MGR.floor[0], MGR.floor[1], MGR.floor[2], MGR.floor[3]);
      for (let i = 0; i < 3; i++) { gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, tex[i]); }
      gl.drawArrays(gl.TRIANGLES, 0, 3);
      return true;
    }
  };
})();
/* 星盘结构常量：由 make_mgr_gl_assets.py 从原画量出来（光核 / 外圈椭圆 A⁻¹ / 归一半径 / 光柱 / 地面） */
const MGR = { core: [0.6840, 0.4118], ainv: [1.3061, 1.7712, -1.5134, 1.1160], ref: 0.6269,
              beam: [0.6943, 0.0158, 0.4118, 0.8450], floor: [0.6214, 0.9242, 0.8450, 0.22] };

/* ===== 主播：舞台灯海 WebGL 活层（#ancgl）——人浪摇动 + 荧光棒闪烁/浪峰提亮 + 追光脉冲 =====
   位移场是"人浪"：整片观众席沿左右方向做正弦摆动，相位沿看台走向传播（所以读作一道人浪扫过全场，而不是整张图在平移）；
   幅度随远近线性增长（近处那排人摇得多，远处看台几乎不动），观众席下沿之外（护栏 / 舞台 / 音箱 / 麦克风架）位移严格为 0。
   摇动用单次采样（正弦位移本身是周期运动，不需要两相位叠化），浪峰处把荧光棒提亮 → 亮带跟着人浪走。
   追光不做像素位移（会把看台一起拖动），只做呼吸 + 沿光束下行的光脉冲 + 雾气漂移。 */
const ANCGL = (function () {
  const cv = document.getElementById('ancgl'), D = window.__ANC_GL;
  if (!cv || !D) return null;
  const opt = { alpha: false, antialias: false, depth: false, stencil: false, powerPreference: 'high-performance' };
  let gl = null;
  try { gl = cv.getContext('webgl2', opt) || cv.getContext('webgl', opt); } catch (e) { gl = null; }
  if (!gl) return null;
  const gl2 = (typeof WebGL2RenderingContext !== 'undefined') && gl instanceof WebGL2RenderingContext;
  const VS = 'attribute vec2 p; varying vec2 vUv; void main(){ vUv = vec2(p.x*0.5+0.5, 0.5-p.y*0.5); gl_Position = vec4(p,0.,1.); }';
  const FS = `
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
varying vec2 vUv;
uniform sampler2D uBase, uMask, uDir;
uniform float uTime, uAsp, uZoom, uAmp, uSpd, uTw, uSurge, uBeam, uGlow;
uniform vec2 uCore, uShift, uWave;
float hash(vec2 p){ vec3 q = fract(vec3(p.xyx) * .1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
float vnoise(vec2 p){
  vec2 i = floor(p), f = fract(p);
  f = f * f * (3. - 2. * f);
  return mix(mix(hash(i), hash(i + vec2(1., 0.)), f.x), mix(hash(i + vec2(0., 1.)), hash(i + vec2(1., 1.)), f.x), f.y);
}
void main(){
  vec2 uv = vUv;
  /* 摄像机：以图版中心为锚点推近；景深权重取屏幕位置那张图（麦克风整根同深度，竖直物体不会被剪切） */
  float dw = texture2D(uDir, uv).b;
  vec2 uvS = uCore + (uv - uCore) / uZoom + uShift * dw;
  uvS = clamp(uvS, vec2(.002), vec2(.998));
  vec3 mk = texture2D(uMask, uvS).rgb;            /* r=摇动权重 g=荧光棒 b=追光光束 */
  vec2 f  = texture2D(uDir, uvS).rg * 2. - 1.;    /* 摇动方向 × 远近幅度（非单位向量） */
  vec2 fl = vec2(f.x / uAsp, f.y) * mk.r * uAmp;  /* 换成 uv 位移：x 要除以宽高比 */
  vec2 p  = vec2(uvS.x * uAsp, uvS.y);            /* 宽高比校正后的画面坐标（单位：画面高） */
  float ph1 = uTime * uSpd - 6.2832 * dot(uWave, p);
  float ph2 = uTime * uSpd * .61 + 6.2832 * (uWave.y * p.x * 1.7 - uWave.x * p.y * .6) + 2.1;
  float s1 = sin(ph1), s2 = sin(ph2);
  vec3 col = texture2D(uBase, uvS - fl * (s1 * .72 + s2 * .28)).rgb;
  /* 浪峰：摇到最高点的那一排棒子被点亮 → 一道亮带顺着人浪扫过全场；再叠一层各点相位不同的闪烁 */
  float crest = pow(max(s1, 0.), 4.) * (.6 + .4 * s2);
  float tph = 6.2832 * vnoise(uvS * vec2(150., 84.));
  float tw = sin(uTime * 2.6 + tph) * .6 + sin(uTime * 4.1 + tph * 1.7) * .4;
  col *= 1. + mk.g * (uSurge * crest + uTw * tw) * uGlow;
  /* 追光：呼吸 + 沿光束自上而下的两道脉冲 + 雾气漂移（不做像素位移，看台不会被拖动） */
  float u1 = fract(uTime * .11 + .15), u2 = fract(uTime * .07 + .55);
  float q1 = (uvS.y - u1) / .16, q2 = (uvS.y - u2) / .22;
  float pulse = exp(-q1 * q1) + .7 * exp(-q2 * q2);
  float haze = vnoise(uvS * vec2(9., 5.) + vec2(uTime * .05, -uTime * .11));
  col += vec3(1., .88, .80) * mk.b * (uBeam * (.45 * pulse + .20 * (.5 + .5 * sin(uTime * .55))) + .10 * (haze - .5)) * uGlow;
  gl_FragColor = vec4(col, 1.);
}`;
  function mk(type, src) {
    const s = gl.createShader(type); gl.shaderSource(s, src); gl.compileShader(s);
    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) { console.warn('[ancgl] shader', gl.getShaderInfoLog(s)); return null; }
    return s;
  }
  const vs = mk(gl.VERTEX_SHADER, VS), fs = mk(gl.FRAGMENT_SHADER, FS);
  if (!vs || !fs) return null;
  const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs);
  gl.bindAttribLocation(pr, 0, 'p'); gl.linkProgram(pr);
  if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) { console.warn('[ancgl] link', gl.getProgramInfoLog(pr)); return null; }
  gl.useProgram(pr);
  const buf = gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER, buf);
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
  gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
  const U = {};
  ['uBase', 'uMask', 'uDir', 'uTime', 'uAsp', 'uZoom', 'uAmp', 'uSpd', 'uTw', 'uSurge', 'uBeam', 'uGlow', 'uCore', 'uShift', 'uWave'].forEach(k => { U[k] = gl.getUniformLocation(pr, k); });
  gl.uniform1i(U.uBase, 0); gl.uniform1i(U.uMask, 1); gl.uniform1i(U.uDir, 2);
  /* 可调参数：amp=最近一排每相位摆幅（占画面高的比例），spd=摆动角频率（弧度/秒），
     tw=荧光棒闪烁幅度，surge=浪峰提亮幅度，beam=追光脉冲亮度 */
  const tune = { amp: 0.0105, spd: 1.70, tw: 0.16, surge: 0.34, beam: 0.13, wave: [1.05, -0.42] };
  const tex = [null, null, null]; let ready = 0;
  function load(i, url, mip) {
    const im = new Image();
    im.onload = function () {
      const t = gl.createTexture(); gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, t);
      gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, false);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, im);
      if (mip && gl2) { gl.generateMipmap(gl.TEXTURE_2D); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR); }
      else gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
      tex[i] = t; ready++;
    };
    im.onerror = function () { console.warn('[ancgl] texture fail', i); };
    im.src = url;
  }
  load(0, D.base, true); load(1, D.mask, false); load(2, D.dir, false);
  return {
    cv, ok: true, tune: tune, get ready() { return ready === 3; },
    resize(w, h) {
      const W = Math.max(2, Math.min(2048, Math.round(w))), H = Math.max(2, Math.round(W * h / Math.max(1, w)));
      if (cv.width !== W || cv.height !== H) { cv.width = W; cv.height = H; }
    },
    draw(t, o) {
      if (ready < 3) return false;
      gl.viewport(0, 0, cv.width, cv.height);
      gl.uniform1f(U.uTime, Math.min(t, 86400)); gl.uniform1f(U.uAsp, cv.width / cv.height);
      gl.uniform1f(U.uZoom, o.zoom);
      gl.uniform1f(U.uAmp, o.amp != null ? o.amp : tune.amp);
      gl.uniform1f(U.uSpd, o.spd != null ? o.spd : tune.spd);
      gl.uniform1f(U.uTw, o.tw != null ? o.tw : tune.tw);
      gl.uniform1f(U.uSurge, o.surge != null ? o.surge : tune.surge);
      gl.uniform1f(U.uBeam, o.beam != null ? o.beam : tune.beam);
      gl.uniform1f(U.uGlow, o.glow);
      gl.uniform2f(U.uCore, ANC.core[0], ANC.core[1]); gl.uniform2f(U.uShift, o.sx, o.sy);
      gl.uniform2f(U.uWave, o.wave ? o.wave[0] : tune.wave[0], o.wave ? o.wave[1] : tune.wave[1]);
      for (let i = 0; i < 3; i++) { gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, tex[i]); }
      gl.drawArrays(gl.TRIANGLES, 0, 3);
      return true;
    }
  };
})();
/* 摄像机锚点：图版中心（x .50~.83 / y .31~.69 的中点）——图版背后那一块在推近时几乎不动，毛玻璃后面不会闪 */
const ANC = { core: [0.665, 0.500] };



let SKY = null, skyReady = false, enterAt = 0;
skycv.style.opacity = '0'; admcv.style.opacity = '0'; rchcv.style.opacity = '0';

function sceneState(kind) {
  const R = Math.random;
  const base = {
    kind, stars: [], sats: [], city: [], cars: [], motes: [], darks: [], nodes: [], orbits: [], candles: [],
    birds: [], nextBird: 2500, shoot: null, next: 1800, op: 0, maskCv: {}
  };
  if (kind === 'hero') {
    base.stars = Array.from({ length: 110 }, () => ({ x: 0.44 + R() * 0.56, y: R() * 0.58, ph: R() * 7, s: 0.9 + R() * 1.7, sp: 1.6 + R() * 1.8 }));
    base.city = Array.from({ length: 80 }, () => ({ x: 0.50 + R() * 0.50, y: 0.795 + R() * 0.08, ph: R() * 7, s: 1.4 + R() * 1.8 }));
    base.cars = Array.from({ length: 10 }, (_, i) => ({ x: R(), y: 0.800 + R() * 0.07, v: (i % 2 ? 1 : -1) * (22 + R() * 26), a: 0.5 + R() * 0.35 }));
    base.sats = Array.from({ length: 6 }, (_, i) => ({ x: R(), y: 0.04 + (i % 3) * 0.09 + R() * 0.05, v: -(20 + R() * 16), a: 0.6 + R() * 0.3 }));
    base.motes = Array.from({ length: 70 }, () => ({ x: 0.30 + R() * 0.70, y: 0.50 + R() * 0.48, vx: (R() - 0.5) * 14, vy: -(6 + R() * 13), ph: R() * 7, s: 1.1 + R() * 1.6 }));
  }
  if (kind === 'recheck') {
    /* 复核员火山：烟团体内翻卷 + 周期喷发抛射 + 熔岩流光 + 余烬 */
    base.puffs = Array.from({ length: 30 }, (_, i) => ({
      u: rnd(i * 5 + 1), ox: (rnd(i * 7 + 2) - 0.5) * 0.13, r: 0.030 + rnd(i * 11 + 3) * 0.052,
      sp: 0.016 + rnd(i * 13 + 4) * 0.030, ph: rnd(i * 17 + 5) * 6.283, a: 0.09 + rnd(i * 19 + 6) * 0.15 }));
    base.bombs = Array.from({ length: 14 }, (_, i) => ({
      ang: -1.95 + rnd(i * 23 + 1) * 1.5, sp: 0.15 + rnd(i * 29 + 2) * 0.17,
      dly: rnd(i * 31 + 3) * 2.4, life: 2.8 + rnd(i * 37 + 4) * 1.8, s: 2.4 + rnd(i * 41 + 5) * 3.0 }));
    base.embers = Array.from({ length: 18 }, (_, i) => ({
      u: rnd(i * 43 + 1), ox: (rnd(i * 47 + 2) - 0.5) * 0.05, sp: 0.05 + rnd(i * 53 + 3) * 0.07,
      ph: rnd(i * 59 + 4) * 6.283, s: 0.9 + rnd(i * 61 + 5) * 1.5 }));
    /* 灰烬：整幅缓慢飘落，给静默期一个持续的慢运动（不抢文字区，起点在右侧 62%） */
    base.ash = Array.from({ length: 54 }, (_, i) => ({
      u: rnd(i * 67 + 1), x0: 0.36 + rnd(i * 71 + 2) * 0.72, y0: -0.06 + rnd(i * 73 + 3) * 0.9,
      sp: 0.011 + rnd(i * 79 + 4) * 0.020, ph: rnd(i * 83 + 5) * 6.283,
      s: 1.0 + rnd(i * 89 + 6) * 1.7, a: 0.10 + rnd(i * 97 + 7) * 0.16 }));
    base.waves = [{ T: 7.5, off: 0 }, { T: 11.5, off: 0.45 }];
    base.period = 32;
    return base;
  }
  if (kind === 'admin1') {
    /* 星图 = 从原画检测出的节点+连线，重建到单位球上：每条线独立呼吸/脉冲/换线 */
    base.holo = { cx: AG.cx / AG.W, cy: AG.cy / AG.H, r: AG.R / AG.W };
    base.gn = AG.n.map((nd, i) => {
      const dx = (nd[0] - AG.cx) / AG.R, dy = (nd[1] - AG.cy) / AG.R;
      return { x: dx, y: dy, z: nd[7],
               s: nd[5], lum: nd[6], col: 'rgb(' + nd[2] + ',' + nd[3] + ',' + nd[4] + ')', warm: nd[2] > nd[4],
               ph: rnd(i * 13 + 1) * 6.283, sp: 0.8 + rnd(i * 17 + 5) * 1.9 };
    });
    base.ge = AG.e.map((e, i) => ({ a: e[0], b: e[1], ph: rnd(i * 29 + 7) * 6.283, sp: 0.4 + rnd(i * 31 + 11) * 1.0,
                                    pv: 0.07 + rnd(i * 37 + 13) * 0.16, pp: rnd(i * 41 + 17),
                                    pulse: (i % 3 === 0), warm: (i % 3 === 0),
                                    ev: (i % 13 === 0 ? (i / 13) | 0 : -1), P: 9 + (i % 13) * 1.7 }));
    base.gsp = AG.sp;
    base.proj = new Float32Array(base.gn.length * 3);
    /* 球内尘埃（体积感）：单位球内均匀撒点，随球一起转 */
    base.dust = Array.from({ length: 132 }, (_, i) => {
      const u = rnd(i * 91 + 17), v = rnd(i * 97 + 23), rw = Math.cbrt(rnd(i * 101 + 29));
      const th = 6.283 * u, pz = Math.acos(2 * v - 1);
      return { x: rw * Math.sin(pz) * Math.cos(th), y: rw * Math.sin(pz) * Math.sin(th), z: rw * Math.cos(pz),
               s: 0.5 + rnd(i * 107 + 31) * 0.95, ph: rnd(i * 109 + 37) * 6.283, sp: 0.6 + rnd(i * 113 + 41) * 1.5 };
    });
    base.dproj = new Float32Array(base.dust.length * 3);
    base.rings = [{ rk: 1.34, ik: 0.42, ak: -0.32, v: 0.055, ph: rnd(3) * 6.283, vq: 0.34 },
                  { rk: 1.55, ik: -0.55, ak: 0.52, v: -0.041, ph: rnd(5) * 6.283, vq: 0.28 },
                  { rk: 1.76, ik: 0.95, ak: 1.25, v: 0.030, ph: rnd(7) * 6.283, vq: 0.22 }];
    base.beam = { x0: 0.02, y0: -0.02, x1: 0.44, y1: 0.66, w: 0.055 };
    base.candles = Array.from({ length: 10 }, () => ({ x: 0.46 + R() * 0.24, y: 0.70 + R() * 0.075, ph: R() * 7, sp: 5 + R() * 5, s: 1.0 + R() * 1.1 }));
    base.motes = Array.from({ length: 40 }, () => ({ x: 0.05 + R() * 0.55, y: 0.10 + R() * 0.60, vx: 6 + R() * 8, vy: -(4 + R() * 8), ph: R() * 7, s: 1.0 + R() * 1.4 }));
  } else {
    const cx = 0.563, cy = 0.44, cr = 0.145;
    base.holo = { cx, cy, cr };
    base.nodes = Array.from({ length: 54 }, () => { const a = R() * 6.283, rr = cr * (0.2 + 0.8 * Math.sqrt(R())); return { x: cx + Math.cos(a) * rr, y: cy + Math.sin(a) * rr * 0.86, ph: R() * 7, sp: 1.2 + R() * 2.2, s: 0.9 + R() * 1.5 }; });
    base.beam = { x0: 0.583, y0: 0.10, x1: 0.583, y1: 0.62, w: 0.030 };
    base.moon = { x: 0.778, y: 0.300, r: 0.045 };
    base.motes = Array.from({ length: 40 }, () => ({ x: 0.35 + R() * 0.5, y: 0.15 + R() * 0.55, vx: (R() - 0.5) * 8, vy: -(3 + R() * 7), ph: R() * 7, s: 1.0 + R() * 1.4 }));
  }
  return base;
}
const SCN = { hero: sceneState('hero'), admin1: sceneState('admin1'), admin2: sceneState('admin2'), recheck: sceneState('recheck') };


function skyInit() {
  const r = skycv.getBoundingClientRect();
  if (r.width < 4) { SKY = null; return; }
  const dpr = 0.75;                                 /* 内部渲染分辨率：柔光层 0.75x 足够，放大交给 GPU，像素量再降 44% */
  const W = Math.round(r.width * dpr), H = Math.round(r.height * dpr);
  for (const cv of [skycv, admcv, rchcv]) { cv.width = W; cv.height = H; cv.getContext('2d').setTransform(dpr, 0, 0, dpr, 0, 0); }
  const r2 = admcv.getBoundingClientRect();
  SKY = { w: r.width, h: r.height, w2: r2.width, h2: r2.height, off: {} };
  for (const k of ['hero', 'admin1', 'admin2', 'recheck']) {
    const S = SCN[k]; S.w = r.width; S.h = r.height;
    S.offA = document.createElement('canvas'); S.offA.width = W; S.offA.height = H;
    S.oa = S.offA.getContext('2d'); S.oa.setTransform(dpr, 0, 0, dpr, 0, 0);
    S.offB = document.createElement('canvas'); S.offB.width = W; S.offB.height = H;
    S.ob = S.offB.getContext('2d'); S.ob.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  /* 遮罩预缩放到画布尺寸，之后每帧只做同尺寸 destination-in */
  const pre = (img, w, h) => { const c = document.createElement('canvas'); c.width = W; c.height = H; const x = c.getContext('2d'); x.drawImage(img, 0, 0, w, h); return c; };
  SCN.hero.maskCv = { fine: pre(IMG.heroFine, r.width, r.height), win: pre(IMG.heroWin, r.width, r.height) };
  SCN.recheck.maskCv = { plume: pre(IMG.rchPlume, r.width, r.height) };
  if (RCHGL) RCHGL.resize(r.width, r.height);
  if (OPGL) OPGL.resize(r.width, r.height);
  if (MGRGL) MGRGL.resize(r.width, r.height);
  if (ANCGL) ANCGL.resize(r.width, r.height);
  /* 卫星尾迹渐变（局部坐标，缓存） */
  for (const sa of SCN.hero.sats) { const g = SCN.hero.oa.createLinearGradient(0, 0, -sa.v * 2.4, 0); g.addColorStop(0, 'rgba(210,225,255,1)'); g.addColorStop(1, 'rgba(210,225,255,0)'); sa.g = g; sa.L = -sa.v * 2.4; }
}
skyInit();
addEventListener('resize', skyInit);

const smooth = (a, b, x) => { const t = Math.max(0, Math.min(1, (x - a) / (b - a))); return t * t * (3 - 2 * t); };
/* smootherstep：两端更软、中段更平。过渡带拉长后用它，滚轮一格不会再让画面跳一档 */
const smoother = (a, b, x) => { const t = Math.max(0, Math.min(1, (x - a) / (b - a))); return t * t * t * (t * (t * 6 - 15) + 10); };
let spS = 0, admS = 0, sharpS = 1;

/* ===== 章节背景转场：焦点转移 + 推镜（替换原来的纯透明度叠化） =====
   原来的做法：进场层盖在上层淡入，退场层等被盖住才开始淡 → 视觉上就是一张纯叠化。三个毛病：
     ① 过渡带只有 0.55vh，smoothstep 把变化压在中间三分之一，滚两三格就换完（太快）
     ② 中点是两张不相干的实拍各 50% 叠在一起 = 脏重影（生硬、突兀）
     ③ 各层原画饱和度不一样，中点会掉色发灰
   现在的做法：
     · 过渡带 0.55vh → 0.88vh，曲线换 smootherstep
     · 退场层先失焦（0 → 12px）再被盖住；进场层从失焦里显出来（12px → 0）
       → 中点永远是两张糊图，读作"焦点从上一场转到下一场"，不再是两张清晰照片对半叠
     · 两层同时往前推：退场 1.000 → 1.085，进场 1.085 → 1.000，像镜头一直在走
     · 退场层等进场层完全不透明了才收（u 1.00 → 1.12），任何时刻都不露底色
   收尾屏有自己的散场镜头层（#endbg），主播 → 收尾和别的交界走同一套语言。 */
const BAND = 0.88;                 /* 过渡带占视口高度的比例 */
const PUSH = 0.085;                /* 推镜幅度 */
const BLUR_K = 0.0125;             /* 最大失焦半径 = 视口高 × 该系数（985px → 12.3px） */

/* 背景层链。mode：x = 与下一层叠化（首屏 → 模糊垫底）；under = 垫底图本身；cover = 有下一层盖住。
   inBand：进场带折算系数。收尾段只有 70vh，交界最多走到 0.8vh 就到页面底了，
   所以散场层的进场带按 0.8 折算，保证滚到底时它正好铺满、不卡在半透明。 */
const LAYERS = [
  { key: 'hero',  sec: 'top',          bg: 'herobg', cam: 'herocam', mode: 'x' },
  { key: 'wall',  sec: 'wallsec',      bg: 'blurbg', cam: null,      mode: 'under', zoomBase: 1.06 },
  { key: 'admin', sec: 'ch-admin',     bg: 'admbg',  cam: 'admcam',  mode: 'cover' },
  { key: 'rch',   sec: 'ch-rechecker', bg: 'rchbg',  cam: 'rchcam',  mode: 'cover' },
  { key: 'op',    sec: 'ch-operator',  bg: 'opbg',   cam: 'opcam',   mode: 'cover', camStatic: true, outSat: 0.48 },
  { key: 'mgr',   sec: 'ch-manager',   bg: 'mgrbg',  cam: 'mgrcam',  mode: 'cover', camStatic: true, inSat: 0.48 },
  { key: 'anc',   sec: 'ch-anchor',    bg: 'ancbg',  cam: 'anccam',  mode: 'cover', camStatic: true },
  { key: 'end',   sec: 'closing',      bg: 'endbg',  cam: 'endcam',  mode: 'cover', inBand: 0.8 }
];
const LAYER = { hero: 0, wall: 0, admin: 0, rch: 0, op: 0, mgr: 0, anc: 0, end: 0 };
const LZ = { hero: 1, wall: 1, admin: 1, rch: 1, op: 1, mgr: 1, anc: 1, end: 1 };   /* 各层推镜倍率，供摄像机 transform 追加 */
function layerState(L, vh, heroOn) {
  const st = L.st || (L.st = { op: 0, blur: 0, zoom: 1, sat: 1, uIn: 0, uOut: 0 });
  st.op = 0; st.blur = 0; st.zoom = 1; st.sat = 1; st.uIn = 0; st.uOut = 0;
  if ((L.key === 'hero' || L.key === 'wall') && !heroOn) return st;   /* 章节隔离模式：首屏被藏，这两层跟着藏 */
  const el = document.getElementById(L.sec);
  if (!el) return st;
  const r = el.getBoundingClientRect();
  if (r.height <= 0 || r.top >= vh || r.bottom <= 0) return st;
  const uIn = (vh - r.top) / (vh * BAND * (L.inBand || 1)), uOut = (vh - r.bottom) / (vh * BAND);
  st.uIn = uIn; st.uOut = uOut;
  if (L.mode === 'under') {                       /* 模糊垫底：首屏在它上面淡出，它自己等管理员层盖住才收 */
    const h = document.getElementById('top');      /* 首屏还满不透明时不必合成这层（省一块全屏层） */
    const heroFading = !!h && (vh - h.getBoundingClientRect().bottom) > 0;
    st.op = (heroFading ? 1 : 0) * (1 - smooth(1.0, 1.12, uOut));
    st.zoom = 1 + PUSH * smooth(0, 0.92, uOut);
    return st;
  }
  const maxB = Math.max(8, Math.min(16, vh * BLUR_K));
  const pin = smoother(0, 1, uIn);
  const pout = L.mode === 'cover' ? 1 - smooth(1.0, 1.12, uOut) : 1 - smoother(0, 1, uOut);
  st.op = pin * pout;
  /* 失焦：进场层从糊到清，退场层从清到糊 —— 中点两层都是糊的 */
  st.blur = maxB * Math.max(1 - smooth(0.22, 1.0, uIn), smooth(0, 0.62, uOut));
  /* 推镜：进场层从 1.085 落到 1.000，退场层从 1.000 推到 1.085 —— 两层都在往前走 */
  st.zoom = 1 + PUSH * Math.max(1 - smooth(0.08, 1.0, uIn), smooth(0, 0.92, uOut));
  /* 中点补色：两层各 50% 叠在一起时，互补色会互相吃掉饱和度（中点发灰）。
     实测只有"操作员（青绿）→ 经理（金）"这条掉得明显（右侧饱和度 0.42/0.52 → 中点 0.34），
     所以只给这一对补 36%，其余交界实测不掉，不补。 */
  const bell = x => smooth(0.12, 0.5, x) * (1 - smooth(0.5, 0.88, x));
  st.sat = 1 + (L.inSat || 0) * bell(uIn) + (L.outSat || 0) * bell(uOut);
  return st;
}
/* 只在值变化时写 style：避免每帧触发重绘。透明度为 0 时顺手 visibility:hidden，整层不进合成 */
function applyLayer(L, st) {
  const el = L.el || (L.el = document.getElementById(L.bg));
  if (!el) return;
  const vis = st.op > 0.004;
  const o = vis ? st.op.toFixed(3) : '0';
  if (el.__op !== o) { el.style.opacity = o; el.__op = o; }
  const v = vis ? 'visible' : 'hidden';
  if (el.__vis !== v) { el.style.visibility = v; el.__vis = v; }
  /* filter 只在过渡带里挂：静止态必须是空串，否则每帧都多一次全屏滤镜合成 */
  const parts = [];
  if (vis && st.sat > 1.01) parts.push('saturate(' + st.sat.toFixed(3) + ')');
  if (vis && st.blur > 0.35) parts.push('blur(' + st.blur.toFixed(1) + 'px)');
  const f = parts.join(' ');
  if (el.__f !== f) { el.style.filter = f; el.__f = f; }
  LZ[L.key] = st.zoom;
  if (L.camStatic || !L.cam) {                    /* 着色器里推镜的层（CSS 原本是 identity）和垫底图：推镜直接写 transform */
    const tgt = L.cam ? (L.camEl || (L.camEl = document.getElementById(L.cam))) : el;
    const t = 'scale(' + ((L.zoomBase || 1) * st.zoom).toFixed(4) + ')';
    if (el.__t !== t && tgt) { tgt.style.transform = t; el.__t = t; }
  }
}

function skyFrame(now) {
  const cam = document.getElementById('herocam'), hb = document.getElementById('herobg');
  const acam = document.getElementById('admcam'), ab = document.getElementById('admbg');
  const blur = document.getElementById('blurbg');
  if (!cam || !hb || !ab) return;
  const heroEl = document.getElementById('top');
  const heroOn = !(heroEl && heroEl.offsetParent === null);    /* 章节隔离模式下首屏被藏起：首屏层要跟着藏，但章节层照常要画 */
  if (!SKY) { hb.style.opacity = 0; return; }
  const t = now / 1000;
  const sp = Math.max(0, Math.min(1.4, scrollY / innerHeight));
  spS += (sp - spS) * 0.10;                                    /* 滚动进度插值：滚轮步进不跳 */
  if (!enterAt && document.body.classList.contains('entered')) enterAt = now;
  if (!skyReady) {
    skyReady = Object.values(IMG).every(i => i.complete && i.naturalWidth > 0);
    if (skyReady) { skycv.style.opacity = '1'; admcv.style.opacity = '1'; rchcv.style.opacity = '1'; }
  }
  /* 背景层链：透明度 / 失焦 / 推镜全部由滚动位置驱动（不走 CSS transition，避免和每帧插值打架）。
     先把所有层的几何读完再统一写样式：读 rect 和写 style 交错会每帧强制同步布局。 */
  const vh = innerHeight;
  for (const L of LAYERS) LAYER[L.key] = layerState(L, vh, heroOn).op;
  for (const L of LAYERS) applyLayer(L, L.st);
  sharpS = LAYER.hero;                                   /* 首屏活层的绘制闸门沿用这个值 */
  /* 散场镜头的 idle 漂移：滚到底停住时画面也不能死（极慢的呼吸推近 + 上下浮 5px）。
     这层的摄像机不归 applyLayer 写（camStatic 没开），所以在这里写，两边不打架。 */
  if (LAYER.end > 0.004) {
    const ecam = document.getElementById('endcam');
    if (ecam) ecam.style.transform = `translate3d(0,${(Math.sin(t * 0.07) * 5).toFixed(1)}px,0) scale(${(LZ.end * (1 + 0.010 * Math.sin(t * 0.11 + 1.7))).toFixed(4)})`;
  }
  const rb = document.getElementById('rchbg'), ob = document.getElementById('opbg'), mb = document.getElementById('mgrbg'), nb = document.getElementById('ancbg');
  /* 摄像机：首屏慢横移+视差；章节层反向慢移，形成无缝视差接力。退场那层顺手再推近一点，叠化时两层都在往前走 */
  const mx = parseFloat(document.body.style.getPropertyValue('--mx')) || 0;
  const my = parseFloat(document.body.style.getPropertyValue('--my')) || 0;
  const s = 1.05 + 0.012 * Math.sin(t * 0.21);
  const tx = Math.max(-22, Math.min(22, mx * 12 + 18 * Math.sin(t * 0.19)));
  const ty = Math.max(-16, Math.min(16, -spS * 22 + my * 7 + 9 * Math.sin(t * 0.23)));
  cam.style.transform = `translate3d(${tx.toFixed(1)}px,${ty.toFixed(1)}px,0) scale(${s.toFixed(4)}) scale(${LZ.hero.toFixed(4)})`;
  acam.style.transform = `translate3d(${(-tx * 0.5).toFixed(1)}px,${(spS * 26 + my * 5).toFixed(1)}px,0) scale(${(1.08 - 0.02 * admS + 0.04 * (1 - LAYER.admin)).toFixed(4)}) scale(${LZ.admin.toFixed(4)})`;
  const neb = document.getElementById('heroneb');
  if (neb) neb.style.transform = `translate3d(${(12 * Math.sin(t * 0.045)).toFixed(1)}px,${(7 * Math.sin(t * 0.032 + 1.2)).toFixed(1)}px,0)`;
  if (!skyReady || !enterAt || now - enterAt < 700) return;     /* 入场动画期间不画活层 */
  if (heroOn && sharpS > 0.02) drawScene(SCN.hero, skc, t, now, 'hero');  /* 登录首屏永远是指挥厅那张 */
  if (LAYER.admin > 0.01) drawScene(SCN.admin1, adc, t, now, 'admin1');   /* 章节第一拍：星图观测厅 = 三维活星图 */
  /* 章节第二拍：复核员火山——原画像素流动（WebGL）+ 喷发抛射/闪电/余烬/灰烬（2D） */
  if (rb) {
    const rcam = document.getElementById('rchcam'), rpl = document.getElementById('rchplume'), rbase = document.getElementById('rchbase');
    const R = rchEnv(SCN.recheck, t);
    const bolts = rchBolts(SCN.recheck, R);
    let flash = 0;
    for (const b of bolts) if (b.I > flash) flash = b.I;
    const on = skyReady && enterAt && now - enterAt > 700 && LAYER.rch > 0.01;
    const shk = R.lt < 3.2 ? 4.2 * Math.exp(-R.lt * 1.5) : 0;          /* 起爆瞬间镜头震一下，2 秒内衰减完 */
    const rs = 1.06 + 0.014 * Math.sin(t * 0.17) + 0.04 * (1 - LAYER.rch);
    rcam.style.transform = `translate3d(${(tx * 0.42 + shk * Math.sin(t * 53)).toFixed(1)}px,${(spS * 18 + my * 4 + shk * Math.cos(t * 41)).toFixed(1)}px,0) scale(${rs.toFixed(4)}) scale(${LZ.rch.toFixed(4)})`;
    if (on && RCHGL && RCHGL.ready && RCHGL.draw(t, R.env, R.lt < 2.6 ? R.lt * 0.40 : 0, R.lt < 2.6 ? 1 - R.lt / 2.6 : 0, flash, RCH.crater)) {
      if (!skyFrame._gl) { skyFrame._gl = true; RCHGL.cv.style.opacity = '1'; if (rbase) rbase.style.visibility = 'hidden'; if (rpl) rpl.style.display = 'none'; }
    } else if (rpl && !skyFrame._gl) {
      rpl.style.transform = `translate3d(${(7 * Math.sin(t * 0.052)).toFixed(1)}px,${(-5 + 6 * Math.sin(t * 0.041 + 1.4)).toFixed(1)}px,0) scale(${(1 + 0.012 * Math.sin(t * 0.033)).toFixed(4)})`;
    }
    if (on) drawRecheck(SCN.recheck, rcc, t, now, R, bolts);
  }
  /* 章节第三拍：内容操作员——光河沿笔触流进光门（WebGL 像素流）+ 推近摄像机 + 地平面视差。
     摄像机全部在着色器里做（CSS 只留 identity），这样推近和视差才带景深，不会把整张图一起放大 */
  if (ob) {
    const osec = document.getElementById('ch-operator');
    let pr = 0.5;
    if (osec) { const r = osec.getBoundingClientRect(); pr = Math.max(0, Math.min(1, (innerHeight - r.top) / (innerHeight + r.height))); }
    const on = skyReady && enterAt && now - enterAt > 700 && LAYER.op > 0.01;
    const zoom = 1.045 + 0.110 * smooth(0.05, 0.95, pr) + 0.006 * Math.sin(t * 0.19);   /* 整章从 1.045 推到 1.155，以光门为锚点 */
    const sx = -(mx * 0.016 + 0.005 * Math.sin(t * 0.17));                              /* 鼠标横向视差：近水面吃得多 */
    const sy = (pr - 0.5) * 0.014 - my * 0.008;                                         /* 往下滚时画面整体上移，像镜头下摇 */
    const per = 6.5, lt = t % per, age = lt / 4.4;                                      /* 雷达脉冲：每 6.5s 从光门扫出去一次 */
    const scanR = age < 1 ? age * 1.5 : 0, scanA = age < 1 ? Math.pow(1 - age, 1.3) * smooth(0, 0.06, age) : 0;
    if (on && OPGL && OPGL.ready && OPGL.draw(t, { zoom: zoom, sx: sx, sy: sy, scanR: scanR, scanA: scanA, glow: 1 })) {
      if (!skyFrame._opgl) { skyFrame._opgl = true; OPGL.cv.style.opacity = '1'; const obase = document.getElementById('opbase'); if (obase) obase.style.visibility = 'hidden'; }
    }
  }

  /* 章节第四拍：运营经理——金色星盘绕光核转动（WebGL 像素流）+ 裁决指针 + 光柱金尘 + 地面涟漪。
     摄像机全部在着色器里做（CSS 只留 identity），推近和视差才带景深，不会把整张图一起放大 */
  if (mb) {
    const msec = document.getElementById('ch-manager');
    let pr = 0.5;
    if (msec) { const r = msec.getBoundingClientRect(); pr = Math.max(0, Math.min(1, (innerHeight - r.top) / (innerHeight + r.height))); }
    const on = skyReady && enterAt && now - enterAt > 700 && LAYER.mgr > 0.01;
    const zoom = 1.040 + 0.085 * smooth(0.05, 0.95, pr) + 0.006 * Math.sin(t * 0.19);   /* 整章从 1.040 推到 1.125，以光核为锚点 */
    const sx = -(mx * 0.014 + 0.005 * Math.sin(t * 0.17));                              /* 鼠标横向视差：地面吃得多 */
    const sy = (pr - 0.5) * 0.012 - my * 0.007;                                         /* 往下滚时画面整体上移，像镜头下摇 */
    if (on && MGRGL && MGRGL.ready && MGRGL.draw(t, { zoom: zoom, sx: sx, sy: sy, glow: 1 })) {
      if (!skyFrame._mgrgl) { skyFrame._mgrgl = true; MGRGL.cv.style.opacity = '1'; const mbase = document.getElementById('mgrbase'); if (mbase) mbase.style.visibility = 'hidden'; }
    }
  }

  /* 章节第五拍：主播——灯海人浪（WebGL 像素流）+ 荧光棒闪烁/浪峰提亮 + 追光脉冲。
     摄像机全部在着色器里做（CSS 只留 identity），推近和视差才带景深，不会把整张图一起放大 */
  if (nb) {
    const asec = document.getElementById('ch-anchor');
    let pr = 0.5;
    if (asec) { const r = asec.getBoundingClientRect(); pr = Math.max(0, Math.min(1, (innerHeight - r.top) / (innerHeight + r.height))); }
    const on = skyReady && enterAt && now - enterAt > 700 && LAYER.anc > 0.01;
    const zoom = 1.035 + 0.080 * smooth(0.05, 0.95, pr) + 0.006 * Math.sin(t * 0.19);   /* 整章从 1.035 推到 1.115，以图版中心为锚点 */
    const sx = -(mx * 0.012 + 0.004 * Math.sin(t * 0.17));                              /* 鼠标横向视差：近处那排人吃得多 */
    const sy = (pr - 0.5) * 0.012 - my * 0.006;                                         /* 往下滚时画面整体上移，像镜头下摇 */
    if (on && ANCGL && ANCGL.ready && ANCGL.draw(t, { zoom: zoom, sx: sx, sy: sy, glow: 1 })) {
      if (!skyFrame._ancgl) { skyFrame._ancgl = true; ANCGL.cv.style.opacity = '1'; const abase = document.getElementById('ancbase'); if (abase) abase.style.visibility = 'hidden'; }
    }
  }
}

function drawScene(S, c, t, now, kind) {
  const w = S.w, h = S.h, oa = S.oa, ob = S.ob;
  if (kind === 'admin1') { drawHolo(S, c, t); return; }        /* 星图走三维重建渲染，不用遮罩合成 */
  /* ---- offA：亮层（星闪/卫星/流星 或 全息节点/轨道） ---- */
  oa.clearRect(0, 0, w, h);
  oa.globalCompositeOperation = 'lighter';
  if (kind === 'hero') {
    oa.fillStyle = 'rgb(226,236,255)';
    for (const st of S.stars) {
      const tw2 = 0.5 + 0.5 * Math.sin(t * st.sp + st.ph);
      oa.globalAlpha = 0.35 + 0.65 * tw2 * tw2;
      oa.beginPath(); oa.arc(st.x * w, st.y * h, st.s * (1.15 + 0.75 * tw2), 0, 7); oa.fill();
    }
    oa.lineWidth = 2.0; oa.strokeStyle = '#d2e1ff';
    for (const sa of S.sats) {
      const u = ((sa.x + t * sa.v / w) % 1.2 + 1.2) % 1.2;
      oa.save(); oa.translate((u - 0.1) * w, sa.y * h); oa.globalAlpha = Math.min(1, sa.a + 0.25);
      oa.strokeStyle = sa.g; oa.beginPath(); oa.moveTo(0, 0); oa.lineTo(sa.L, 0); oa.stroke();
      oa.fillStyle = 'rgb(240,246,255)'; oa.beginPath(); oa.arc(0, 0, 2.3, 0, 7); oa.fill(); oa.restore();
    }
    if (FREEZE) { S.shoot = { x: 0.80 * w, y: 0.09 * h, vx: -6.5, vy: 2.6, life: 0.8 }; }
    else if (!S.shoot && now > S.next) S.shoot = { x: (0.62 + Math.random() * 0.36) * w, y: (0.03 + Math.random() * 0.18) * h, vx: -(5.5 + Math.random() * 3.5), vy: 2.2 + Math.random() * 1.6, life: 1 };
    if (S.shoot) {
      const sh = S.shoot;
      if (!FREEZE) { sh.x += sh.vx; sh.y += sh.vy; sh.life -= 0.016; if (sh.life <= 0) { S.shoot = null; S.next = now + 1500 + Math.random() * 1800; } }
      if (S.shoot) {
        const g = oa.createLinearGradient(sh.x, sh.y, sh.x - sh.vx * 16, sh.y - sh.vy * 16);
        g.addColorStop(0, `rgba(255,255,255,${(0.85 * sh.life).toFixed(3)})`); g.addColorStop(1, 'rgba(255,255,255,0)');
        oa.globalAlpha = 1; oa.strokeStyle = g; oa.lineWidth = 1.8;
        oa.beginPath(); oa.moveTo(sh.x, sh.y); oa.lineTo(sh.x - sh.vx * 16, sh.y - sh.vy * 16); oa.stroke();
        oa.fillStyle = 'rgb(255,255,255)'; oa.beginPath(); oa.arc(sh.x, sh.y, 1.6, 0, 7); oa.fill();
      }
    }
    /* 日辉呼吸 + 横向光带（单位渐变+缩放） */
    const SUNX = 0.772 * w, SUNY = 0.712 * h;
    const sp2 = 0.5 + 0.5 * Math.sin(t * 0.9);
    oa.save(); oa.translate(SUNX, SUNY); oa.scale(w * 0.17 * (1 + 0.25 * sp2), w * 0.17 * (1 + 0.25 * sp2));
    oa.globalAlpha = 0.30 + 0.20 * sp2; oa.fillStyle = UG.glare; oa.beginPath(); oa.arc(0, 0, 1, 0, 7); oa.fill(); oa.restore();
    oa.save(); oa.translate(SUNX - w * 0.18, SUNY - h * 0.011);
    oa.scale(w * (0.30 + 0.14 * sp2), h * 0.022); oa.globalAlpha = 0.22 + 0.16 * sp2; oa.fillStyle = UG.band;
    oa.fillRect(0, 0, 1, 1); oa.restore();
    oa.globalCompositeOperation = 'destination-in';
    oa.drawImage(S.maskCv.fine, 0, 0, w, h);
    /* ---- offB：飞鸟 ---- */
    ob.clearRect(0, 0, w, h);
    ob.globalCompositeOperation = 'source-over';
    if (!S.birds.length && now > S.nextBird) {
      const dir = Math.random() < 0.8 ? -1 : 1;
      const by = (0.705 + Math.random() * 0.075) * h, bx = dir < 0 ? w * 1.03 : -0.03 * w;
      for (let i = 0; i < 9; i++) S.birds.push({ x0: bx - dir * (i * 30 + Math.random() * 22), y0: by + ((i % 3) - 1) * 16 + Math.random() * 10, v: 88 + Math.random() * 46, ph: Math.random() * 7, s: 9 + Math.random() * 6, dir: dir, t0: now });
      S.nextBird = now + 6000 + Math.random() * 4500;
    }
    if (S.birds.length) {
      const el = (now - S.birds[0].t0) / 1000;
      ob.lineCap = 'round'; ob.strokeStyle = 'rgba(8,10,18,0.78)'; ob.globalAlpha = 1;
      for (let i = S.birds.length - 1; i >= 0; i--) {
        const b = S.birds[i];
        const x = b.x0 + b.dir * b.v * el, y = b.y0 + Math.sin(el * 0.9 + b.ph) * 5;
        if (x < -0.06 * w || x > 1.06 * w) { S.birds.splice(i, 1); continue; }
        const flap = Math.sin(t * 8.5 + b.ph);
        const ax = b.s * (1.0 + 0.22 * flap), ay = b.s * 0.55 * flap;
        ob.lineWidth = 1.7; ob.beginPath();
        ob.moveTo(x - ax, y - ay);
        ob.quadraticCurveTo(x - ax * 0.4, y - ay * 0.25 - b.s * 0.18, x, y);
        ob.quadraticCurveTo(x + ax * 0.4, y - ay * 0.25 - b.s * 0.18, x + ax, y - ay);
        ob.stroke();
      }
    }
    ob.globalCompositeOperation = 'destination-in';
    ob.drawImage(S.maskCv.win, 0, 0, w, h);
  } else {
    /* 管理员场景 offA：全息节点闪烁 + 轨道流光 + 光柱/月辉 */
    oa.fillStyle = 'rgb(214,236,255)';
    for (const nd of S.nodes) {
      const tw = 0.5 + 0.5 * Math.sin(t * nd.sp + nd.ph);
      oa.globalAlpha = 0.18 + 0.82 * tw * tw;
      oa.beginPath(); oa.arc(nd.x * w, nd.y * h, nd.s * (0.7 + 0.6 * tw), 0, 7); oa.fill();
    }
    if (S.orbits) for (const o of S.orbits) {
      for (let k = 0; k < 2; k++) {
        const a = o.ph + k * 3.1416 + t * o.v;
        const lx = Math.cos(a) * o.rx, ly = Math.sin(a) * o.ry;
        const px = S.holo.cx * w + (lx * Math.cos(o.rot) - ly * Math.sin(o.rot)) * w;
        const py = S.holo.cy * h + (lx * Math.sin(o.rot) + ly * Math.cos(o.rot)) * w;
        oa.globalAlpha = 0.70 + 0.30 * Math.sin(t * 2 + k);
        oa.save(); oa.translate(px, py); oa.scale(9, 9); oa.fillStyle = UG.cool; oa.beginPath(); oa.arc(0, 0, 1, 0, 7); oa.fill(); oa.restore();
      }
    }
    if (S.beam) {
      const b = S.beam, br = 0.5 + 0.5 * Math.sin(t * 0.7);
      oa.save();
      oa.translate(b.x0 * w, b.y0 * h);
      oa.rotate(Math.atan2((b.y1 - b.y0) * h, (b.x1 - b.x0) * w));
      const L = Math.hypot((b.x1 - b.x0) * w, (b.y1 - b.y0) * h);
      oa.scale(L, b.w * w * (0.8 + 0.3 * br)); oa.globalAlpha = 0.16 + 0.12 * br; oa.fillStyle = UG.beam;
      oa.fillRect(0, -0.5, 1, 1); oa.restore();
    }
    if (S.moon) {
      const mp = 0.5 + 0.5 * Math.sin(t * 0.5 + 2);
      oa.save(); oa.translate(S.moon.x * w, S.moon.y * h); oa.scale(S.moon.r * w * (1.6 + 0.3 * mp), S.moon.r * w * (1.6 + 0.3 * mp));
      oa.globalAlpha = 0.16 + 0.10 * mp; oa.fillStyle = UG.cool; oa.beginPath(); oa.arc(0, 0, 1, 0, 7); oa.fill(); oa.restore();
    }
    oa.globalCompositeOperation = 'destination-in';
    oa.drawImage(S.maskCv.fine, 0, 0, w, h);
    ob.clearRect(0, 0, w, h);
    ob.globalCompositeOperation = 'destination-in';
    ob.drawImage(S.maskCv.reg, 0, 0, w, h);
  }
  /* ---- 合成 + 直绘层 ---- */
  c.clearRect(0, 0, w, h);
  c.drawImage(S.offA, 0, 0, w, h);
  c.drawImage(S.offB, 0, 0, w, h);
  c.globalCompositeOperation = 'lighter';
  if (kind === 'hero') {
    const SUNX = 0.772 * w, SUNY = 0.712 * h;
    c.fillStyle = 'rgb(255,202,142)';
    for (const ct of S.city) { const tw2 = 0.5 + 0.5 * Math.sin(t * 2.6 + ct.ph); c.globalAlpha = 0.30 + 0.65 * tw2 * tw2; c.fillRect(ct.x * w, ct.y * h, ct.s + 0.8, ct.s + 0.8); }
    c.fillStyle = 'rgb(255,222,174)';
    for (const v of S.cars) { const u = ((v.x + t * v.v / w) % 1 + 1) % 1; c.globalAlpha = Math.min(1, v.a + 0.2); c.fillRect((0.5 + u * 0.5) * w, v.y * h, 4.2, 2.3); }
    for (let i = 0; i < 5; i++) {
      const ang = 1.95 + i * 0.16 + 0.05 * Math.sin(t * 0.5 + i * 1.7);
      const len = w * 0.95, wid = w * (0.046 + 0.016 * Math.sin(t * 0.7 + i));
      c.save(); c.translate(SUNX, SUNY); c.rotate(ang); c.scale(len, wid);
      c.globalAlpha = 0.22 + 0.10 * Math.sin(t * 0.8 + i * 2.1); c.fillStyle = UG.ray;
      c.beginPath(); c.moveTo(0, 0); c.lineTo(1, 1); c.lineTo(1, -1); c.closePath(); c.fill(); c.restore();
    }
    c.fillStyle = 'rgb(255,214,170)';
    for (const m of S.motes) {
      const px = (0.30 + ((m.x - 0.30 + t * m.vx / w) % 0.70 + 0.70) % 0.70) * w;
      const py = (0.50 + ((m.y - 0.50 + t * m.vy / h) % 0.48 + 0.48) % 0.48) * h;
      const tw = 0.5 + 0.5 * Math.sin(t * 1.7 + m.ph);
      c.globalAlpha = 0.28 + 0.45 * tw * tw; c.beginPath(); c.arc(px, py, m.s * 1.35, 0, 7); c.fill();
    }
  } else {
    c.fillStyle = 'rgb(255,196,132)';
    for (const cd of (S.candles || [])) { const f = 0.5 + 0.5 * Math.sin(t * cd.sp + cd.ph) * Math.sin(t * cd.sp * 0.37 + cd.ph * 2); c.globalAlpha = 0.35 + 0.60 * f * f; c.beginPath(); c.arc(cd.x * w, cd.y * h, cd.s * 1.25, 0, 7); c.fill(); }
    c.fillStyle = 'rgb(206,230,255)';
    for (const m of S.motes) {
      const px = ((m.x + t * m.vx / w) % 1 + 1) % 1 * w;
      const py = ((m.y + t * m.vy / h) % 1 + 1) % 1 * h;
      const tw = 0.5 + 0.5 * Math.sin(t * 1.5 + m.ph);
      c.globalAlpha = 0.14 + 0.40 * tw * tw; c.beginPath(); c.arc(px, py, m.s, 0, 7); c.fill();
    }
  }
  c.globalAlpha = 1;
  c.globalCompositeOperation = 'source-over';
}

/* ---- 三维星图渲染：节点/连线由原画检测重建；每条线独立呼吸 + 沿线光脉冲 + 周期性换线 ---- */
function holoEdge(c, P, a, b, al, warm, dep) {
  if (al <= 0.005) return;
  c.globalAlpha = al; c.lineWidth = 0.9 + 1.2 * dep;
  c.strokeStyle = warm ? 'rgb(255,206,150)' : 'rgb(196,224,255)';
  c.beginPath(); c.moveTo(P[a * 3], P[a * 3 + 1]); c.lineTo(P[b * 3], P[b * 3 + 1]); c.stroke();
}
function drawHolo(S, c, t) {
  const w = S.w, h = S.h, P = S.proj, N = S.gn, E = S.ge, SP = S.gsp;
  const X = AG.cx / AG.W * w, Y = AG.cy / AG.H * h, Rw = AG.R / AG.W * w, Ry = AG.R / AG.H * h, ks = Rw / AG.R;
  c.clearRect(0, 0, w, h);
  c.globalCompositeOperation = 'lighter';
  const br = 0.5 + 0.5 * Math.sin(t * 0.55);
  /* 球体本身：外层冷辉 + 内层暖核 + 轮廓边缘微亮（让它先读成“一个球”） */
  c.save(); c.translate(X, Y); c.scale(Rw * (1.42 + 0.08 * br), Ry * (1.42 + 0.08 * br));
  c.globalAlpha = 0.10 + 0.05 * br; c.fillStyle = UG.cool; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
  c.save(); c.translate(X, Y); c.scale(Rw * (0.80 + 0.05 * br), Ry * (0.80 + 0.05 * br));
  c.globalAlpha = 0.09 + 0.05 * br; c.fillStyle = UG.cool; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
  c.save(); c.translate(X, Y); c.scale(Rw * (0.46 + 0.04 * br), Ry * (0.46 + 0.04 * br));
  c.globalAlpha = 0.09 + 0.06 * br; c.fillStyle = UG.warm; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
  c.globalAlpha = 0.10 + 0.05 * br; c.lineWidth = 2.4; c.strokeStyle = 'rgb(186,216,255)';
  c.beginPath(); c.ellipse(X, Y, Rw * 0.985, Ry * 0.985, 0, 0, 6.2832); c.stroke();
  /* 全局姿态：匀速偏航 + 缓慢俯仰/翻滚，使每条线的投影各自变化 */
  const yaw = t * 0.085, pit = 0.17 * Math.sin(t * 0.031), rol = 0.11 * Math.sin(t * 0.021);
  const cY = Math.cos(yaw), sY = Math.sin(yaw), cP = Math.cos(pit), sP = Math.sin(pit), cR = Math.cos(rol), sR = Math.sin(rol);
  for (let i = 0; i < N.length; i++) {
    const nd = N[i];
    const x1 = nd.x * cY + nd.z * sY, z1 = -nd.x * sY + nd.z * cY;
    const y2 = nd.y * cP - z1 * sP, z2 = nd.y * sP + z1 * cP;
    const ps = 1 / (1 - 0.13 * z2);
    P[i * 3] = X + (x1 * cR - y2 * sR) * Rw * ps;
    P[i * 3 + 1] = Y + (x1 * sR + y2 * cR) * Ry * ps;
    P[i * 3 + 2] = z2;
  }
  const DU = S.dust, DP = S.dproj;
  for (let i = 0; i < DU.length; i++) {
    const nd = DU[i];
    const x1 = nd.x * cY + nd.z * sY, z1 = -nd.x * sY + nd.z * cY;
    const y2 = nd.y * cP - z1 * sP, z2 = nd.y * sP + z1 * cP;
    DP[i * 3] = X + (x1 * cR - y2 * sR) * Rw;
    DP[i * 3 + 1] = Y + (x1 * sR + y2 * cR) * Ry;
    DP[i * 3 + 2] = z2;
  }
  for (let i = 0; i < E.length; i++) {
    const e = E[i];
    const dep = 0.5 + 0.25 * (P[e.a * 3 + 2] + P[e.b * 3 + 2]);
    const breath = 0.55 + 0.45 * Math.sin(t * e.sp + e.ph);
    const al = (0.22 + 0.30 * dep) * breath;      /* 深度线索放轻：背面也看得见，转起来才始终是整颗球 */
    if (e.ev >= 0 && SP && SP.length) {
      const cyc = ((t / e.P) + e.ph * 0.159) % 1;
      if (cyc < 0.5) holoEdge(c, P, e.a, e.b, al * (1 - smooth(0.40, 0.50, cyc)), e.warm, dep);
      else { const sb = SP[e.ev % SP.length]; holoEdge(c, P, sb[0], sb[1], al * smooth(0.50, 0.60, cyc), e.warm, dep); }
    } else holoEdge(c, P, e.a, e.b, al, e.warm, dep);
    if (e.pulse) {
      const u = ((t * e.pv + e.pp) % 1 + 1) % 1;
      const ax = P[e.a * 3], ay = P[e.a * 3 + 1];
      const rr = (4.5 + 3 * dep) * ks;
      c.save(); c.translate(ax + (P[e.b * 3] - ax) * u, ay + (P[e.b * 3 + 1] - ay) * u); c.scale(rr, rr);
      c.globalAlpha = (0.26 + 0.34 * dep) * (0.55 + 0.45 * Math.sin(t * 3 + e.ph));
      c.fillStyle = e.warm ? UG.warm : UG.cool; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
    }
  }
  for (let i = 0; i < N.length; i++) {
    const nd = N[i], dep = 0.5 + 0.5 * P[i * 3 + 2];
    const tw = 0.5 + 0.5 * Math.sin(t * nd.sp + nd.ph);
    const r = nd.s * (0.85 + 0.55 * tw) * (0.72 + 0.42 * dep) * ks * 1.18;
    c.globalAlpha = (0.42 + 0.58 * tw * tw) * (0.60 + 0.40 * dep);
    c.fillStyle = nd.col;
    c.beginPath(); c.arc(P[i * 3], P[i * 3 + 1], r, 0, 7); c.fill();
    if (nd.lum > 202) {          /* 只给最亮的几颗上光晕，免得糊成一团失焦斑 */
      c.save(); c.translate(P[i * 3], P[i * 3 + 1]); const gr = r * 4.6; c.scale(gr, gr);
      c.globalAlpha = (0.14 + 0.16 * tw) * (0.5 + 0.5 * dep);
      c.fillStyle = nd.warm ? UG.warm : UG.cool; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
    }
  }
  /* 球内尘埃：随球整体转动，密度决定“星系体积感” */
  c.fillStyle = 'rgb(214,232,255)';
  for (let i = 0; i < DU.length; i++) {
    const dd = DU[i], dep = 0.5 + 0.5 * DP[i * 3 + 2];
    const tw = 0.5 + 0.5 * Math.sin(t * dd.sp + dd.ph);
    c.globalAlpha = (0.12 + 0.30 * tw) * (0.45 + 0.55 * dep);
    c.beginPath(); c.arc(DP[i * 3], DP[i * 3 + 1], dd.s * (0.55 + 0.6 * dep) * ks, 0, 7); c.fill();
  }
  /* 三条轨道环：各自倾角与进动速度，深度定明暗，环上两粒流光 */
  for (let k = 0; k < S.rings.length; k++) {
    const o = S.rings[k];
    const ca = Math.cos(o.ik), sa = Math.sin(o.ik), az = o.ak + t * o.v, cz = Math.cos(az), sz = Math.sin(az);
    let qx = 0, qy = 0, started = false;
    for (let s = 0; s <= 64; s++) {
      const a = s / 64 * 6.2832, lx = Math.cos(a) * o.rk, ly = Math.sin(a) * o.rk;
      const y1 = ly * ca, z1 = ly * sa;
      const x2 = lx * cz + z1 * sz, z2 = -lx * sz + z1 * cz;
      const x3 = x2 * cY + z2 * sY, z3 = -x2 * sY + z2 * cY;
      const y4 = y1 * cP - z3 * sP, z4 = y1 * sP + z3 * cP;
      const ps = 1 / (1 - 0.10 * z4);
      const px = X + (x3 * cR - y4 * sR) * Rw * ps, py = Y + (x3 * sR + y4 * cR) * Ry * ps;
      if (started) {
        const dep = 0.5 + 0.5 * z4;
        c.globalAlpha = 0.10 + 0.26 * dep; c.lineWidth = 1.0 + 1.0 * dep;
        c.strokeStyle = (k === 1) ? 'rgb(255,206,150)' : 'rgb(196,224,255)';
        c.beginPath(); c.moveTo(qx, qy); c.lineTo(px, py); c.stroke();
      }
      qx = px; qy = py; started = true;
    }
    for (let q = 0; q < 2; q++) {
      const a = o.ph + q * 3.1416 + t * o.vq, lx = Math.cos(a) * o.rk, ly = Math.sin(a) * o.rk;
      const y1 = ly * ca, z1 = ly * sa;
      const x2 = lx * cz + z1 * sz, z2 = -lx * sz + z1 * cz;
      const x3 = x2 * cY + z2 * sY, z3 = -x2 * sY + z2 * cY;
      const y4 = y1 * cP - z3 * sP, z4 = y1 * sP + z3 * cP;
      const ps = 1 / (1 - 0.10 * z4), rr = (7 + 4 * (0.5 + 0.5 * z4)) * ks;
      c.save(); c.translate(X + (x3 * cR - y4 * sR) * Rw * ps, Y + (x3 * sR + y4 * cR) * Ry * ps); c.scale(rr, rr);
      c.globalAlpha = 0.45 + 0.35 * Math.sin(t * 2 + q); c.fillStyle = UG.cool;
      c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
    }
  }
  if (S.beam) {
    const b = S.beam, bv = 0.5 + 0.5 * Math.sin(t * 0.7);
    c.save(); c.translate(b.x0 * w, b.y0 * h);
    c.rotate(Math.atan2((b.y1 - b.y0) * h, (b.x1 - b.x0) * w));
    const L = Math.hypot((b.x1 - b.x0) * w, (b.y1 - b.y0) * h);
    c.scale(L, b.w * w * (0.8 + 0.3 * bv)); c.globalAlpha = 0.10 + 0.07 * bv; c.fillStyle = UG.beam;
    c.fillRect(0, -0.5, 1, 1); c.restore();
  }
  c.fillStyle = 'rgb(255,196,132)';
  for (const cd of (S.candles || [])) { const f = 0.5 + 0.5 * Math.sin(t * cd.sp + cd.ph) * Math.sin(t * cd.sp * 0.37 + cd.ph * 2); c.globalAlpha = 0.35 + 0.60 * f * f; c.beginPath(); c.arc(cd.x * w, cd.y * h, cd.s * 1.25, 0, 7); c.fill(); }
  c.fillStyle = 'rgb(206,230,255)';
  for (const m of S.motes) {
    const px = ((m.x + t * m.vx / w) % 1 + 1) % 1 * w;
    const py = ((m.y + t * m.vy / h) % 1 + 1) % 1 * h;
    const tw = 0.5 + 0.5 * Math.sin(t * 1.5 + m.ph);
    c.globalAlpha = 0.14 + 0.40 * tw * tw; c.beginPath(); c.arc(px, py, m.s, 0, 7); c.fill();
  }
  c.globalAlpha = 1; c.globalCompositeOperation = 'source-over';
}

/* ===== 复核员火山章：喷发包络 + 抛射火球 + 火山闪电 + 熔岩流光 + 余烬 + 灰烬（2D 叠加层） ===== */
const RCH = {"crater":[0.662,0.522],"lava":[[0.6509,0.5283],[0.6344,0.5411],[0.6222,0.5669],[0.6403,0.572],[0.6241,0.5877],[0.6434,0.6],[0.6543,0.6293],[0.6417,0.6572],[0.629,0.6835],[0.6147,0.7242],[0.598,0.7474],[0.5761,0.7867],[0.5456,0.8173],[0.5241,0.8268]]};
/* 喷发包络：起爆 2s → 主喷 5s → 9s 余辉 → 静默（约 16s，静默期靠流动层+灰烬+熔岩保持画面活着） */
function rchEnv(S, t) {
  const per = S.period, lt = t % per, cyc = lt / per;
  const env = cyc < 0.06 ? smooth(0, 0.06, cyc) : (cyc < 0.22 ? 1 : 1 - smooth(0.22, 0.50, cyc));
  return { per, lt, cyc, env, idx: Math.floor(t / per) };
}
/* 火山闪电：每次喷发 3 道，时间表与形状都是确定的（同一周期刷新结果一致） */
function rchBolts(S, R) {
  const out = [];
  for (let i = 0; i < 3; i++) {
    const k = R.idx * 7 + i * 13, t0 = 0.9 + i * 1.7 + rnd(k + 1) * 0.6, dt = R.lt - t0;
    if (dt <= 0 || dt >= 0.46) continue;
    const I = (0.5 + 0.5 * Math.sin(dt * 62 + i)) * (1 - dt / 0.46);
    const x0 = 0.585 + rnd(k + 2) * 0.15, y0 = 0.13 + rnd(k + 3) * 0.15;
    const x1 = 0.620 + rnd(k + 4) * 0.10, y1 = 0.40 + rnd(k + 5) * 0.10;
    const pts = [];
    for (let s = 0; s <= 7; s++) {
      const f = s / 7, j = (s === 0 || s === 7) ? 0 : (rnd(k + 10 + s) - 0.5) * 0.045;
      pts.push([x0 + (x1 - x0) * f + j, y0 + (y1 - y0) * f + (rnd(k + 20 + s) - 0.5) * 0.02]);
    }
    out.push({ I, pts });
  }
  return out;
}
function drawRecheck(S, c, t, now, R, bolts) {
  const w = S.w, h = S.h, oa = S.oa;
  const cx = RCH.crater[0] * w, cy = RCH.crater[1] * h;
  const env = R.env, lt = R.lt;
  const breathe = 0.5 + 0.5 * Math.sin(t * 0.5);
  const boom = lt < 2.5 ? Math.exp(-lt * 2.6) : 0;                      /* 起爆瞬间的爆亮 */
  c.clearRect(0, 0, w, h);
  /* 烟泡：先画进离屏，再用烟罩 destination-in 裁形（流动层负责让原画烟体翻卷，这里只补体积光） */
  oa.clearRect(0, 0, w, h);
  oa.globalCompositeOperation = 'lighter';
  for (const p of S.puffs) {
    const rise = (p.u + t * p.sp * (1 + 1.8 * env)) % 1;
    const px = (0.655 + 0.16 * Math.pow(rise, 1.25) + p.ox + 0.02 * Math.sin(t * 0.3 + p.ph)) * w;
    const py = (0.545 - 0.50 * rise + 0.012 * Math.sin(t * 0.23 + p.ph * 1.7)) * h;
    const rr = p.r * (0.55 + 1.5 * rise) * w;
    oa.globalAlpha = p.a * (0.55 + 0.45 * Math.sin(t * 0.7 + p.ph)) * (0.75 + 0.55 * env) * (1 - 0.35 * rise);
    oa.save(); oa.translate(px, py); oa.scale(rr, rr * 0.82); oa.fillStyle = UG.smoke;
    oa.beginPath(); oa.arc(0, 0, 1, 0, 7); oa.fill(); oa.restore();
  }
  oa.globalCompositeOperation = 'destination-in';
  oa.drawImage(S.maskCv.plume, 0, 0, w, h);
  c.globalCompositeOperation = 'lighter';
  c.drawImage(S.offA, 0, 0, w, h);
  /* 火山口辉光：常呼吸 + 喷发爆亮 */
  c.save(); c.translate(cx, cy);
  const fr = w * (0.055 + 0.05 * env + 0.008 * breathe + 0.06 * boom); c.scale(fr, fr * 0.72);
  c.globalAlpha = (0.15 + 0.06 * breathe) + 0.40 * env + 0.30 * boom; c.fillStyle = UG.magma;
  c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
  /* 山体反光：喷发时火光照亮火山口下方的山坡 */
  c.save(); c.translate((RCH.crater[0] - 0.02) * w, (RCH.crater[1] + 0.13) * h);
  const gr = w * 0.27; c.scale(gr, gr * 0.46);
  c.globalAlpha = 0.15 * env + 0.10 * boom; c.fillStyle = UG.magma;
  c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
  /* 火山闪电：宽而淡的辉光 + 细而亮的芯 */
  for (const b of bolts) {
    c.lineJoin = 'round'; c.lineCap = 'round';
    c.beginPath();
    for (let i = 0; i < b.pts.length; i++) { const p = b.pts[i]; if (i) c.lineTo(p[0] * w, p[1] * h); else c.moveTo(p[0] * w, p[1] * h); }
    c.globalAlpha = 0.26 * b.I; c.strokeStyle = 'rgb(186,168,255)'; c.lineWidth = 7.5 * w / 1920; c.stroke();
    c.globalAlpha = 0.95 * b.I; c.strokeStyle = 'rgb(246,242,255)'; c.lineWidth = 1.9 * w / 1920; c.stroke();
  }
  /* 抛射火球：真抛物线 + 拖尾，落点超出画面即弃 */
  for (const b of S.bombs) {
    const bt = lt - b.dly;
    if (bt <= 0 || bt >= b.life) continue;
    const sp = b.sp * w * (0.75 + 0.5 * env), vx = Math.cos(b.ang) * sp, vy = Math.sin(b.ang) * sp, g = 0.16 * h;
    const x = cx + vx * bt, y = cy + vy * bt + 0.5 * g * bt * bt;
    if (y > h * 0.92 || x < 0 || x > w) continue;
    const al = 1 - bt / b.life;
    for (let k = 3; k >= 1; k--) {
      const tl = Math.max(0, bt - k * 0.09);
      c.globalAlpha = 0.28 * al / k; c.fillStyle = 'rgb(255,150,225)';
      c.beginPath(); c.arc(cx + vx * tl, cy + vy * tl + 0.5 * g * tl * tl, b.s * (1 - k * 0.2) * 1.5, 0, 7); c.fill();
    }
    c.save(); c.translate(x, y); const hr = b.s * 4.2; c.scale(hr, hr);
    c.globalAlpha = 0.52 * al; c.fillStyle = UG.magma; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
    c.globalAlpha = 0.88 * al; c.fillStyle = 'rgb(255,236,250)';
    c.beginPath(); c.arc(x, y, b.s * 0.62, 0, 7); c.fill();
  }
  /* 熔岩流光：沿检测出的亮线折线跑两枚不同周期的光 */
  const LP = RCH.lava;
  for (const wv of S.waves) {
    const u = (t / wv.T + wv.off) % 1, seg = u * (LP.length - 1), i0 = Math.floor(seg), f = seg - i0;
    const a0 = LP[Math.min(i0, LP.length - 1)], b0 = LP[Math.min(i0 + 1, LP.length - 1)];
    const rr = w * 0.026;
    c.save(); c.translate((a0[0] + (b0[0] - a0[0]) * f) * w, (a0[1] + (b0[1] - a0[1]) * f) * h); c.scale(rr, rr);
    c.globalAlpha = 0.20 + 0.12 * Math.sin(t * 1.6 + wv.off * 6) + 0.20 * env;
    c.fillStyle = UG.magma; c.beginPath(); c.arc(0, 0, 1, 0, 7); c.fill(); c.restore();
  }
  /* 余烬上浮 */
  for (const em of S.embers) {
    const rise = (em.u + t * em.sp) % 1;
    c.globalAlpha = (0.15 + 0.30 * (0.5 + 0.5 * Math.sin(t * 2.4 + em.ph))) * (1 - rise * 0.7);
    c.fillStyle = 'rgb(255,178,120)';
    c.beginPath(); c.arc((0.60 + em.ox + 0.05 * Math.sin(t * 0.6 + em.ph)) * w, (0.80 - 0.34 * rise) * h, em.s * 0.9, 0, 7); c.fill();
  }
  /* 灰烬飘落：整幅慢速斜落，静默期也有持续的慢运动 */
  for (const p of S.ash) {
    const ph = (p.y0 + t * p.sp) % 1;
    const x = (p.x0 - 0.11 * ph + 0.014 * Math.sin(t * 0.45 + p.ph)) * w, y = ph * h;
    c.globalAlpha = p.a * (0.45 + 0.55 * Math.sin(t * 0.9 + p.ph) ** 2) * smooth(0, 0.08, ph) * (1 - smooth(0.92, 1, ph));
    c.fillStyle = 'rgb(210,196,226)';
    c.beginPath(); c.arc(x, y, p.s, 0, 7); c.fill();
  }
  c.globalAlpha = 1; c.globalCompositeOperation = 'source-over';
}
/* ===== 角色换色 ===== */
const ROLES = {
  admin:     { acc:'#3b82f6', accT:'#93c5fd', dim:'rgba(59,130,246,0.16)',  tag:'平台监督者 · 系统自己会体检', en:'ADMIN' },
  rechecker: { acc:'#a855f7', accT:'#d8b4fe', dim:'rgba(168,85,247,0.16)',  tag:'合规把关者 · 每一条判定都能追溯到具体条文', en:'RECHECKER' },
  operator:  { acc:'#34d399', accT:'#6ee7b7', dim:'rgba(52,211,153,0.16)',  tag:'内容生产者 · 送审之前就知道会踩哪条线', en:'OPERATOR' },
  manager:   { acc:'#f5b942', accT:'#ffd166', dim:'rgba(245,185,66,0.16)',  tag:'生意决策者 · 档期、预警、结算一站式裁决', en:'MANAGER' },
  anchor:    { acc:'#fb7185', accT:'#fda4af', dim:'rgba(251,113,133,0.18)', tag:'主播本人 · 我的分数、我的任务、我的档期', en:'ANCHOR' }
};
const ROLE_KEYS = ['admin','rechecker','operator','manager','anchor'];
const rs = document.documentElement.style;
function applyRole(k){ const r = ROLES[k]; rs.setProperty('--acc', r.acc); rs.setProperty('--acc-t', r.accT); rs.setProperty('--acc-dim', r.dim); ACC = rgb(r.acc); ACC_T = rgb(r.accT); document.getElementById('roleTag').textContent = r.tag; document.getElementById('rbName').textContent = document.querySelector(`.ropt[data-role="${k}"] span`).textContent; document.getElementById('rbEn').textContent = r.en;
}
applyRole(((document.querySelector('.ropt.on')||{}).dataset||{}).role || 'admin');   /* 初始化也走一次：默认角色的画与色场要落位 */
const roleField = document.getElementById('roleField');
document.getElementById('roleBtn').addEventListener('click', e => { e.stopPropagation(); roleField.classList.toggle('open'); });
on(document,'click', e => { if (!roleField.contains(e.target)) roleField.classList.remove('open'); });
function pickRoleKey(k){
  applyRole(k);
  document.querySelectorAll('.ropt').forEach(x => x.classList.toggle('on', x.dataset.role === k));
  roleField.classList.remove('open');
  dispatchEvent(new CustomEvent('portal:role', { detail: k }));
}
document.querySelectorAll('.ropt').forEach(o => o.addEventListener('click', () => pickRoleKey(o.dataset.role)));
window.__portalPickRole = pickRoleKey;
function setFlood(k){ document.body.dataset.flood = k; if (ROLES[k]) { ACC = rgb(ROLES[k].acc); ACC_T = rgb(ROLES[k].accT); } }

/* 按钮涟漪 */
document.getElementById('loginBtn').addEventListener('click', function(e){
  const r = this.getBoundingClientRect(), d = Math.max(r.width, r.height);
  const s = document.createElement('span'); s.className = 'rip';
  s.style.width = s.style.height = d + 'px';
  s.style.left = (e.clientX - r.left - d/2) + 'px'; s.style.top = (e.clientY - r.top - d/2) + 'px';
  this.appendChild(s); setTimeout(() => s.remove(), 650);
});

/* 首屏鼠标视差 */
const hero = document.querySelector('.hero');
hero.addEventListener('mousemove', e => {
  const r = hero.getBoundingClientRect();
  document.body.style.setProperty('--mx', (((e.clientX - r.left) / r.width - .5) * 2).toFixed(3));
  document.body.style.setProperty('--my', (((e.clientY - r.top) / r.height - .5) * 2).toFixed(3));
});
hero.addEventListener('mouseleave', () => { document.body.style.setProperty('--mx', 0); document.body.style.setProperty('--my', 0); });
const wallsec = document.getElementById('wallsec');
wallsec.addEventListener('mousemove', e => {
  const r = wallsec.getBoundingClientRect();
  document.body.style.setProperty('--mx', (((e.clientX - r.left) / r.width - .5) * 2).toFixed(3));
  document.body.style.setProperty('--my', (((e.clientY - r.top) / r.height - .5) * 2).toFixed(3));
});
wallsec.addEventListener('mouseleave', () => { document.body.style.setProperty('--mx', 0); document.body.style.setProperty('--my', 0); });
/* 章节里的鼠标视差：首屏/专辑墙之外没有专门监听，章节层拿到的 --mx/--my 一直是死值 */
on(window,'mousemove', e => {
  if (e.target && e.target.closest && e.target.closest('#top,#wallsec')) return;
  document.body.style.setProperty('--mx', ((e.clientX / innerWidth - .5) * 2).toFixed(3));
  document.body.style.setProperty('--my', ((e.clientY / innerHeight - .5) * 2).toFixed(3));
}, { passive: true });

/* ===== 专辑墙 ===== */
const wall = document.getElementById('wall');
const albums = [...wall.querySelectorAll('.album')];
const wpNow = document.getElementById('wpNow');
let selIdx = -1;
albums.forEach((al, i) => {
  al.addEventListener('mouseenter', () => { setFlood(al.dataset.role); wpNow.textContent = i + 1; });
  al.addEventListener('focus', () => { setFlood(al.dataset.role); wpNow.textContent = i + 1; });
  al.addEventListener('click', () => openAlbum(i));
});
wall.addEventListener('mouseleave', () => { if (selIdx < 0) setFlood('admin'); });
function selectAlbum(i){
  selIdx = i;
  albums.forEach((al, j) => { al.classList.toggle('sel', j === i); al.classList.toggle('dim', j !== i); });
  setFlood(ROLE_KEYS[i]); wpNow.textContent = i + 1;
}
function clearSelect(){ selIdx = -1; albums.forEach(al => al.classList.remove('sel', 'dim')); }
function openAlbum(i){
  selectAlbum(i);
  setTimeout(() => {
    document.getElementById('ch-' + ROLE_KEYS[i]).scrollIntoView({ behavior: 'smooth', block: 'start' });
  }, 340);
  setTimeout(clearSelect, 1400);
}
/* 键盘：墙上 ←→ 切换预览，Enter 打开；章节内 Esc 回墙 */
on(window,'keydown', e => {
  const inWall = wall.getBoundingClientRect().top < innerHeight * .6 && wall.getBoundingClientRect().bottom > innerHeight * .4;
  if (inWall) {
    if (e.key === 'ArrowRight') selectAlbum(Math.min(4, selIdx + 1));
    if (e.key === 'ArrowLeft') selectAlbum(Math.max(0, selIdx < 0 ? 4 : selIdx - 1));
    if (e.key === 'Enter' && selIdx >= 0 && document.activeElement === document.body) openAlbum(selIdx);
  }
  if (e.key === 'Escape') { if (roleField.classList.contains('open')) { roleField.classList.remove('open'); return; } clearSelect(); document.getElementById('wallsec').scrollIntoView({ behavior: 'smooth' }); }
});
/* 章节导航 */
document.querySelectorAll('.ch-back').forEach(b => b.addEventListener('click', () => document.getElementById('wallsec').scrollIntoView({ behavior: 'smooth' })));
document.querySelectorAll('.chapter').forEach((ch, i) => {
  ch.querySelector('[data-prev]').addEventListener('click', () => document.querySelectorAll('.chapter')[Math.max(0, i-1)].scrollIntoView({ behavior: 'smooth' }));
  ch.querySelector('[data-next]').addEventListener('click', () => document.querySelectorAll('.chapter')[Math.min(4, i+1)].scrollIntoView({ behavior: 'smooth' }));
});

/* ===== 大字号图版引擎（每帧先清屏——v6 鬼影事故的修复点） ===== */
function rr(c,x,y,w,h,r){ c.beginPath(); c.moveTo(x+r,y); c.arcTo(x+w,y,x+w,y+h,r); c.arcTo(x+w,y+h,x,y+h,r); c.arcTo(x,y+h,x,y,r); c.arcTo(x,y,x+w,y,r); c.closePath(); }
function accOf(cv){ return getComputedStyle(cv.closest('.chapter')).getPropertyValue('--c').trim(); }
function rgb(hex){ const n=parseInt(hex.slice(1),16); return [(n>>16)&255,(n>>8)&255,n&255]; }
const YH='"Microsoft YaHei", sans-serif';
let ISO_T=null, scrubForce=null;

function sceneAdmin(c,w,h,t){
  const [ar,ag,ab]=rgb(accOf(c.canvas));
  const cx=w*0.30, cy=h*0.48, R=Math.min(w*0.21,h*0.34);
  c.beginPath(); c.arc(cx,cy,R,0,7); c.strokeStyle='rgba(90,120,160,0.18)'; c.lineWidth=13; c.stroke();
  const sweep=Math.PI*2*(8/9), rot=t/2600;
  c.save(); c.translate(cx,cy); c.rotate(rot);
  c.beginPath(); c.arc(0,0,R,-Math.PI/2,-Math.PI/2+sweep);
  c.strokeStyle=`rgba(${ar},${ag},${ab},0.16)`; c.lineWidth=26; c.lineCap='round'; c.stroke();
  c.beginPath(); c.arc(0,0,R,-Math.PI/2,-Math.PI/2+sweep);
  c.strokeStyle=`rgba(${ar},${ag},${ab},0.95)`; c.lineWidth=13; c.lineCap='round'; c.stroke(); c.restore();
  c.lineCap='butt';
  c.textAlign='center';
  c.fillStyle='rgba(244,247,251,0.97)'; c.font='800 46px "Segoe UI", sans-serif'; c.fillText('8/9',cx,cy+8);
  c.font=`13px ${YH}`; c.fillStyle='rgba(148,163,184,0.85)'; c.fillText('不变量断言通过',cx,cy+34);
  c.textAlign='left';
  const rows=[['上播单必绑素材',1],['驳回必生整改',1],['排期冲突未裁决',0]];
  rows.forEach((r2,i)=>{ const y=h*0.24+i*h*0.24, lx=w*0.56;
    c.beginPath(); c.arc(lx,y-5,5.5,0,7);
    c.fillStyle=r2[1]?'rgba(52,211,153,0.9)':`rgba(251,113,133,${0.55+0.45*Math.sin(t/240)})`; c.fill();
    c.font=`15px ${YH}`; c.fillStyle=r2[1]?'rgba(203,213,225,0.9)':'rgba(253,164,175,0.98)';
    c.fillText(r2[0],lx+18,y); });
  c.font=`12px ${YH}`; c.fillStyle='rgba(91,107,127,0.9)';
  c.fillText('SYSTEM CHECK · 系统自检',24,h-20);
}

const CORPUS=[
  [['本场口红',null],['全网最低价','广告法第九条'],['，错过再等一年',null]],
  [['本品',null],['疗效显著','广告法第十七条'],['，三天见效',null]],
  [['史上',null],['最强功效','加权评分 · 高风险'],['，无效退款',null]]
];
function sceneRechecker(c,w,h,t){
  const [ar,ag,ab]=rgb(accOf(c.canvas));
  const laneW=w*0.66;
  if(!c._flow){ c._flow=CORPUS.map((segs,i)=>({ segs, y:h*0.28+i*h*0.24, x:Math.random()*laneW*0.3, speed:0.4+Math.random()*0.2, flagged:false, flagT:0 })); }
  if(!c._beam) c._beam={x:-999,phase:'wait',t:0};
  const b=c._beam; b.t+=16;
  if(b.phase==='wait'&&b.t>1400){ b.phase='sweep'; b.t=0; b.x=-60; c._flow.forEach(L=>L.flagged=false); }
  if(b.phase==='sweep'){ b.x+=14*(laneW+160)/2600; if(b.x>laneW+80){ b.phase='wait'; b.t=0; } }
  if(ISO_T!=null){ b.phase='sweep'; b.x=laneW*0.62; }
  c.font=`17px ${YH}`;
  for(const L of c._flow){
    L.x-=L.speed;
    let full=0; for(const s of L.segs) full+=c.measureText(s[0]).width;
    if(L.x+full<-20){ L.x=laneW+30; L.flagged=false; }
    if(ISO_T!=null){ L.flagged=true; L.flagT=0; }
    else if(!L.flagged&&b.phase==='sweep'){ let sx=L.x; for(const s of L.segs){ const sw=c.measureText(s[0]).width; if(s[1]&&b.x>sx+sw*0.5){ L.flagged=true; L.flagT=t; break; } sx+=sw; } }
    let x=L.x, box=null;
    for(const s of L.segs){ const sw=c.measureText(s[0]).width;
      if(s[1]&&L.flagged){ const k=Math.min(1,(t-L.flagT)/350);
        c.font=`700 17px ${YH}`; c.fillStyle=`rgba(251,113,133,${0.55+0.45*k})`; c.fillText(s[0],x,L.y);
        c.strokeStyle=`rgba(251,113,133,${0.8*k})`; c.lineWidth=2; rr(c,x-6,L.y-19,sw+12,27,6); c.stroke();
        box={x:x-6,y:L.y-19,tag:'命中 · '+s[1],k}; c.font=`17px ${YH}`;
      } else { c.fillStyle='rgba(148,173,203,0.5)'; c.fillText(s[0],x,L.y); }
      x+=sw; }
    if(box&&box.k>0.35){ const a=Math.min(1,(box.k-0.35)/0.65);
      c.font=`13px ${YH}`; const tw2=c.measureText(box.tag).width+20, tx=Math.max(8,Math.min(box.x,laneW-tw2-4));
      c.fillStyle=`rgba(60,12,24,${0.9*a})`; c.strokeStyle=`rgba(251,113,133,${0.75*a})`; c.lineWidth=1.5;
      rr(c,tx,box.y+32,tw2,24,7); c.fill(); c.stroke();
      c.fillStyle=`rgba(253,164,175,${a})`; c.fillText(box.tag,tx+10,box.y+49); c.font=`17px ${YH}`; }
  }
  if(b.phase==='sweep'){
    const gr=c.createLinearGradient(b.x-90,0,b.x+14,0); gr.addColorStop(0,`rgba(${ar},${ag},${ab},0)`); gr.addColorStop(1,`rgba(${ar},${ag},${ab},0.3)`);
    c.fillStyle=gr; c.fillRect(b.x-90,h*0.1,104,h*0.72);
    c.fillStyle=`rgba(${ar},${ag},${ab},0.65)`; c.fillRect(b.x+12,h*0.1,2.5,h*0.72); }
  const nx=w*0.845, ny=h*0.34;
  c.textAlign='center';
  c.fillStyle='rgba(244,247,251,0.97)'; c.font='800 52px "Segoe UI", sans-serif'; c.fillText('128',nx,ny);
  c.font=`13px ${YH}`; c.fillStyle='rgba(148,163,184,0.85)'; c.fillText('条审查规则',nx,ny+26);
  c.beginPath(); c.moveTo(nx-46,ny+44); c.lineTo(nx+46,ny+44); c.strokeStyle=`rgba(${ar},${ag},${ab},0.4)`; c.lineWidth=2; c.stroke();
  c.font=`13px ${YH}`; c.fillStyle=`rgba(${ar},${ag},${ab},0.9)`; c.fillText('5 路扫描引擎',nx,ny+70);
  c.textAlign='left';
  c.font=`12px ${YH}`; c.fillStyle='rgba(91,107,127,0.9)'; c.fillText('LIVE SCAN · 实时扫描',24,h-20);
}

const OP_TEXT='今晚八点半新品口红专场，全场全网最低价';
const OP_S=OP_TEXT.indexOf('全网最低价'), OP_E=OP_S+5;
/* 风险分改为连续爬升：打字段 0→40，命中后 40→86 缓动；scrub 模式下绑定滚动进度可倒放 */
function sceneOperator(c,w,h,t,pr){
  const [ar,ag,ab]=rgb(accOf(c.canvas));
  const lx=w*0.06, ly=h*0.30;
  let n, risk, typing;
  if(pr!=null){
    const tp=Math.min(1, pr/0.7);
    n=Math.floor(OP_TEXT.length*tp);
    const base=Math.min(40, n*2);
    const hk=Math.max(0, Math.min(1, (pr-0.7)/0.25));
    risk=Math.round(base+(86-40)*(1-Math.pow(1-hk,3)));
    typing=pr<0.72;
  } else {
    const typed=Math.floor((t/85)%(OP_TEXT.length+24));
    n=Math.min(typed,OP_TEXT.length);
    if(n>=OP_E){ if(c._hitT==null) c._hitT=t; risk=Math.round(40+46*Math.min(1,(t-c._hitT)/700)); }
    else { c._hitT=null; risk=Math.min(40,n*2); }
    typing=typed<=OP_TEXT.length;
  }
  c.font=`19px ${YH}`;
  let x=lx;
  const seg=(f,to,col,under,bold)=>{ if(to<=f) return; const s=OP_TEXT.slice(f,to);
    c.font=bold?`700 19px ${YH}`:`19px ${YH}`; c.fillStyle=col; c.fillText(s,x,ly);
    if(under){ const sw=c.measureText(s).width; c.strokeStyle='rgba(251,113,133,0.9)'; c.lineWidth=2.5; c.beginPath(); c.moveTo(x,ly+8); c.lineTo(x+sw,ly+8); c.stroke(); }
    c.font=`19px ${YH}`; x+=c.measureText(s).width; };
  seg(0,Math.min(n,OP_S),'rgba(226,232,240,0.92)',false);
  seg(OP_S,Math.min(n,OP_E),'rgba(251,113,133,1)',n>OP_S,true);
  seg(OP_E,n,'rgba(226,232,240,0.92)',false);
  if(typing&&Math.floor(t/450)%2===0){ c.fillStyle=`rgba(${ar},${ag},${ab},0.95)`; c.fillRect(x+3,ly-17,2.5,21); }
  if(n>=OP_E){ c.font=`14px ${YH}`; const tag='命中 · 广告法第九条'; const tw2=c.measureText(tag).width+24;
    c.fillStyle='rgba(60,12,24,0.9)'; c.strokeStyle='rgba(251,113,133,0.75)'; c.lineWidth=1.5;
    rr(c,lx,ly+26,tw2,28,8); c.fill(); c.stroke();
    c.beginPath(); c.arc(lx+15,ly+40,4.5,0,7); c.fillStyle='rgba(251,113,133,0.95)'; c.fill();
    c.fillStyle='rgba(253,164,175,0.98)'; c.fillText(tag,lx+26,ly+45); }
  const gx=w*0.78, gy=h*0.58, R=Math.min(w*0.15,h*0.27);
  c.beginPath(); c.arc(gx,gy,R,0,7); c.strokeStyle='rgba(90,120,160,0.2)'; c.lineWidth=11; c.stroke();
  const danger=risk>=60;
  const gcol=danger?'251,113,133':`${ar},${ag},${ab}`;
  c.beginPath(); c.arc(gx,gy,R,-Math.PI/2,-Math.PI/2+Math.PI*2*(risk/100));
  c.strokeStyle=`rgba(${gcol},0.16)`; c.lineWidth=22; c.lineCap='round'; c.stroke();
  c.beginPath(); c.arc(gx,gy,R,-Math.PI/2,-Math.PI/2+Math.PI*2*(risk/100));
  c.strokeStyle=`rgba(${gcol},0.95)`; c.lineWidth=11; c.lineCap='round'; c.stroke(); c.lineCap='butt';
  c.textAlign='center';
  c.fillStyle=danger?'rgba(251,113,133,1)':'rgba(244,247,251,0.97)'; c.font='800 40px "Segoe UI", sans-serif'; c.fillText(String(risk),gx,gy+8);
  c.font=`13px ${YH}`; c.fillStyle='rgba(148,163,184,0.85)'; c.fillText('实时风险分',gx,gy+32);
  c.textAlign='left';
  c.font=`12px ${YH}`; c.fillStyle='rgba(91,107,127,0.9)'; c.fillText('LIVE RADAR · 边写边扫',24,h*0.62);
}

function sceneManager(c,w,h,t,pr){
  const [ar,ag,ab]=rgb(accOf(c.canvas));
  const ph=(pr==null)?(t/8000)%1:(0.06+0.9*pr);
  let col,label;
  if(ph<0.5){ col='251,113,133'; label='双排冲突'; }
  else if(ph<0.66){ col='245,185,66'; label='裁决中'; }
  else { col='52,211,153'; label='已归零'; }
  const glow=ph<0.5?0.55+0.45*Math.sin(t/200):1;
  const blocks=[['19:00','林小满',1],['20:00','林小满',1],['15:00','可可',0]];
  const bw=w*0.235, bh=h*0.30, gap=(w*0.88-bw*3)/2, bx0=w*0.06, by=h*0.20;
  blocks.forEach((b2,i)=>{ const x=bx0+i*(bw+gap);
    const hot=b2[2];
    c.fillStyle=hot?`rgba(${col},${0.14+0.12*glow})`:`rgba(${ar},${ag},${ab},0.12)`;
    c.strokeStyle=hot?`rgba(${col},${0.55+0.4*glow})`:`rgba(${ar},${ag},${ab},0.35)`;
    c.lineWidth=hot?2.5:1.5; rr(c,x,by,bw,bh,12); c.fill(); c.stroke();
    c.textAlign='center';
    c.fillStyle='rgba(226,232,240,0.95)'; c.font=`700 22px "Segoe UI", sans-serif`; c.fillText(b2[0],x+bw/2,by+bh*0.44);
    c.font=`14px ${YH}`; c.fillStyle=hot?`rgba(${col},0.98)`:'rgba(148,163,184,0.85)'; c.fillText(b2[1],x+bw/2,by+bh*0.74);
    c.textAlign='left'; });
  if(ph<0.66&&ph>0.02){
    const x1=bx0+bw, x2=bx0+2*(bw+gap)-gap;
    c.strokeStyle=`rgba(${col},${0.5*glow})`; c.lineWidth=2; c.setLineDash([6,6]);
    c.beginPath(); c.moveTo(x1+bw/2,by-14); c.quadraticCurveTo((x1+x2)/2+bw/2,by-40,x2+bw/2,by-14); c.stroke(); c.setLineDash([]); }
  c.font=`700 26px ${YH}`; c.fillStyle=`rgba(${col},${0.65+0.35*glow})`;
  c.textAlign='right'; c.fillText('● '+label,w*0.94,h*0.13); c.textAlign='left';
  const bars=[62,48,75,55,83], by0=h*0.62, bhMax=h*0.24, bwid=w*0.11, bgap=(w*0.88-bwid*5)/4;
  c.font=`11px ${YH}`;
  bars.forEach((v,i)=>{ const x=bx0+i*(bwid+bgap);
    const bh2=bhMax*(v/100)*(ph<0.5?1:0.9+0.1*Math.sin(t/700+i));
    const g2=c.createLinearGradient(0,by0+bhMax-bh2,0,by0+bhMax);
    g2.addColorStop(0,`rgba(${ar},${ag},${ab},0.85)`); g2.addColorStop(1,`rgba(${ar},${ag},${ab},0.18)`);
    c.fillStyle=g2; rr(c,x,by0+bhMax-bh2,bwid,bh2,6); c.fill();
    c.fillStyle='rgba(148,163,184,0.6)'; c.textAlign='center'; c.fillText(['周一','周二','周三','周四','周五'][i],x+bwid/2,by0+bhMax+18); c.textAlign='left'; });
  c.font=`12px ${YH}`; c.fillStyle='rgba(91,107,127,0.9)'; c.fillText('CONFLICT RULING · 冲突裁决',24,h*0.115);
}

const GROW=[42,48,46,55,61,58,66,72,70,78,84,92];
function sceneAnchor(c,w,h,t,pr){
  const [ar,ag,ab]=rgb(accOf(c.canvas));
  const prog=(pr==null)?Math.min(1,(t/5200)%1.25):Math.min(1,0.08+1.05*pr);
  const gx=w*0.07, gy=h*0.16, gw=w*0.5, gh=h*0.48;
  c.strokeStyle='rgba(90,120,160,0.25)'; c.lineWidth=1.5;
  c.beginPath(); c.moveTo(gx,gy+gh); c.lineTo(gx+gw,gy+gh); c.stroke();
  const nP=Math.max(2,Math.floor(GROW.length*prog));
  const px=i=>gx+(gw/(GROW.length-1))*i, py=v=>gy+gh-(gh*(v-30)/70);
  c.beginPath(); c.moveTo(px(0),gy+gh); for(let i=0;i<nP;i++) c.lineTo(px(i),py(GROW[i])); c.lineTo(px(nP-1),gy+gh); c.closePath();
  const gr=c.createLinearGradient(0,gy,0,gy+gh); gr.addColorStop(0,`rgba(${ar},${ag},${ab},0.25)`); gr.addColorStop(1,`rgba(${ar},${ag},${ab},0)`); c.fillStyle=gr; c.fill();
  c.beginPath(); for(let i=0;i<nP;i++) i?c.lineTo(px(i),py(GROW[i])):c.moveTo(px(i),py(GROW[i]));
  c.strokeStyle=`rgba(${ar},${ag},${ab},0.18)`; c.lineWidth=10; c.lineJoin='round'; c.stroke();
  c.beginPath(); for(let i=0;i<nP;i++) i?c.lineTo(px(i),py(GROW[i])):c.moveTo(px(i),py(GROW[i]));
  c.strokeStyle=`rgba(${ar},${ag},${ab},0.95)`; c.lineWidth=3.5; c.lineJoin='round'; c.stroke();
  for(let i=0;i<nP;i+=2){ c.beginPath(); c.arc(px(i),py(GROW[i]),3.5,0,7); c.fillStyle='rgba(244,247,251,0.9)'; c.fill(); }
  const hx=px(nP-1), hy=py(GROW[nP-1]);
  c.beginPath(); c.arc(hx,hy,6,0,7); c.fillStyle=`rgba(${ar},${ag},${ab},1)`; c.fill();
  c.beginPath(); c.arc(hx,hy,10,0,7); c.strokeStyle=`rgba(${ar},${ag},${ab},0.4)`; c.lineWidth=2; c.stroke();
  c.font=`700 20px "Segoe UI", sans-serif`; c.fillStyle='rgba(244,247,251,0.96)';
  c.fillText(String(GROW[nP-1]),Math.min(hx+14,gx+gw-30),hy-8);
  c.font=`13px ${YH}`; c.fillStyle='rgba(148,163,184,0.85)'; c.fillText('合规分 · 近 12 周',gx,gy-10);
  const score=Math.floor(92*prog);
  const rx=w*0.79, ry=h*0.33, R=Math.min(w*0.13,h*0.24);
  c.beginPath(); c.arc(rx,ry,R,0,7); c.strokeStyle='rgba(90,120,160,0.2)'; c.lineWidth=12; c.stroke();
  c.beginPath(); c.arc(rx,ry,R,-Math.PI/2,-Math.PI/2+Math.PI*2*(score/100));
  c.strokeStyle=`rgba(${ar},${ag},${ab},0.15)`; c.lineWidth=24; c.lineCap='round'; c.stroke();
  c.beginPath(); c.arc(rx,ry,R,-Math.PI/2,-Math.PI/2+Math.PI*2*(score/100));
  c.strokeStyle=`rgba(${ar},${ag},${ab},0.95)`; c.lineWidth=12; c.lineCap='round'; c.stroke(); c.lineCap='butt';
  c.textAlign='center';
  c.fillStyle='rgba(244,247,251,0.97)'; c.font='800 42px "Segoe UI", sans-serif'; c.fillText(String(score),rx,ry+8);
  c.font=`13px ${YH}`; c.fillStyle='rgba(148,163,184,0.85)'; c.fillText('我的合规分',rx,ry+32);
  c.textAlign='left';
  const chips=[['整改任务 · 明天到期','251,113,133'],['证照 · 30 天后到期','245,185,66']];
  chips.forEach((ch2,i)=>{ const a=0.6+0.4*Math.sin(t/900+i*2);
    c.font=`14px ${YH}`; const tw2=c.measureText(ch2[0]).width+44, cx2=w*0.60, cy2=h*0.62+i*40;
    c.fillStyle=`rgba(${ch2[1]},${0.1*a})`; c.strokeStyle=`rgba(${ch2[1]},${0.55*a})`; c.lineWidth=1.5;
    rr(c,cx2,cy2,tw2,30,9); c.fill(); c.stroke();
    c.beginPath(); c.arc(cx2+16,cy2+15,4.5,0,7); c.fillStyle=`rgba(${ch2[1]},${0.95*a})`; c.fill();
    c.fillStyle=`rgba(226,232,240,${0.9*a})`; c.fillText(ch2[0],cx2+28,cy2+20); });
  for(let i=0;i<3;i++){ const seed=i*977, yy=h*0.9-((t/26+seed)%(h*0.7)), xx=w*(0.66+0.26*((seed*7919)%100)/100)+Math.sin(t/800+i)*8;
    c.fillStyle=`rgba(${ar},${ag},${ab},${0.14+0.1*Math.sin(t/500+i)})`; c.font='17px sans-serif'; c.fillText('♥',xx,yy); }
  c.font=`12px ${YH}`; c.fillStyle='rgba(91,107,127,0.9)'; c.fillText('MY GROWTH · 我的成长',24,h*0.80);
}

const FN={ admin:sceneAdmin, rechecker:sceneRechecker, operator:sceneOperator, manager:sceneManager, anchor:sceneAnchor };
const chapters=[...document.querySelectorAll('.chapter')];
const plates=[...document.querySelectorAll('canvas.platecv')].map(cv=>({
  cv, c:cv.getContext('2d'), fn:FN[cv.dataset.scene], scrub:cv.dataset.scrub==='1',
  ch:cv.closest('.chapter'), active:false, pr:null
}));

/* ===== 揭示与色场：IO ===== */
const io=new IntersectionObserver(es=>{
  es.forEach(e=>{
    e.target.classList.toggle('in', e.isIntersecting);
    if(e.target.id==='wallsec') wall.classList.toggle('in', e.isIntersecting);
    if(e.target.classList.contains('chapter') && e.isIntersecting && e.intersectionRatio>0.45){
      setFlood(e.target.id.slice(3));
    }
    if(e.target.id==='wallsec' && !e.isIntersecting && scrollY < e.target.offsetTop){ setFlood('admin'); }
  });
},{ threshold:[0.22,0.45] });
chapters.forEach(ch=>io.observe(ch));
io.observe(document.getElementById('wallsec'));
io.observe(document.getElementById('closing'));

/* ===== 画内热点（v8.16 添头）：每章 2 个，钉在背景画里有语义的物件上 =====
   点住在正文之上的固定层：容器不接指针、只有圆点接，所以不影响文字选择与图版翻面；
   点组用 --mx/--my 做反向微补偿，抵消鼠标视差，点才像"钉"在画上；
   悬停出玻璃小卡（标题 + 大数字 + 一句口径，数字全部复用页面已有口径），点击钉住、Esc 或点空白收起。 */
const SPOTG={};
document.querySelectorAll('.spotg').forEach(g=>{ SPOTG[g.dataset.ch]=g; });
on(document,'click',e=>{
  const s=e.target.closest?e.target.closest('.spot'):null;
  document.querySelectorAll('.spot.pin').forEach(o=>{ if(o!==s) o.classList.remove('pin'); });
  if(s) s.classList.toggle('pin');
});
on(window,'keydown',e=>{ if(e.key==='Escape') document.querySelectorAll('.spot.pin').forEach(o=>o.classList.remove('pin')); });

/* 章节数字滚动 + scrub 进度。
   v8.16 追针：滚动位置只当"目标值"，显示值在主循环里指数平滑追过去（见 loop），
   滚轮一格不再让数字/图版硬跳一步；往回滚也是滑回去而不是瞬退。 */
let sTick=false, scrollIdleT=0;
function scrollFx(){
  sTick=false;
  const vh=innerHeight;
  chapters.forEach((ch,i)=>{
    const r=ch.getBoundingClientRect();
    const vis=r.top<vh&&r.bottom>0;
    const pr=Math.max(0,Math.min(1,(vh-r.top)/(vh+r.height)));
    const k=Math.max(0,Math.min(1,(vh-r.top)/(vh*0.8)));
    if(vis){
      ch._kT=k;
      plates.forEach(p=>{ if(p.ch===ch){ p.active=true; if(p.scrub) p.prT = scrubForce!=null?scrubForce:pr; } });
    } else {
      plates.forEach(p=>{ if(p.ch===ch) p.active=false; });
    }
    /* 画内热点只在本章占满视口时淡入；过渡期间点不存在，不糊也不挡转场。
       判定必须放在 vis 分支外：章节滚出视口后也要能把灯关掉，否则点会漂到下一章头上 */
    const set=vis&&r.top<vh*0.06&&r.bottom>vh*0.94;
    if(set!==ch._set){ ch._set=set; const g=SPOTG[ch.id]; if(g) g.classList.toggle('on',set); }
  });
}
on(window,'scroll',()=>{
  /* v8.18：滚动期间挂 body.scrolling（停滚 180ms 后摘），供 CSS 暂停环境动画、暂摘毛玻璃 */
  document.body.classList.add('scrolling');
  clearTimeout(scrollIdleT);
  scrollIdleT=setTimeout(()=>document.body.classList.remove('scrolling'),180);
  if(!sTick){ sTick=true; requestAnimationFrame(scrollFx); }
},{ passive:true });

/* ===== 主循环：清屏 + dpr 感知 + 主时间线；图版限帧 33ms 降耗 ===== */
let lastPlate=0;
let LOOP_ERR=null;
function diag(e){
  if(LOOP_ERR) return;
  LOOP_ERR=e;
  let d=document.getElementById('errhud');
  if(!d){
    d=document.createElement('div'); d.id='errhud'; d.__mine=true;
    d.style.cssText='position:fixed;left:10px;bottom:10px;z-index:999;max-width:60vw;font:11px/1.6 ui-monospace,SFMono-Regular,monospace;color:#ff8f8f;background:rgba(20,6,10,.85);border:1px solid rgba(255,120,120,.4);border-radius:8px;padding:8px 10px;white-space:pre-wrap;pointer-events:none';
    document.body.appendChild(d);
  }
  d.textContent='DIAG '+(e&&e.stack?e.stack.split('\n').slice(0,3).join(' | '):(e&&e.message?e.message:e));
}
function loop(now){
  if(DEAD) return;
  requestAnimationFrame(loop);   /* ← v7.6：先续链再干活，单帧抛错不再整链冻死 */
  const dt=Math.min(64, now-(loop._p!=null?loop._p:now)); loop._p=now;
  const tNow = ISO_T!=null ? ISO_T : now;
  try{ tlTick(now); }catch(e){ diag(e); }
  try{ burnFrame(now); }catch(e){ diag(e); }
  try{ skyFrame(tNow); }catch(e){ diag(e); }
  /* 数字追针：显示值按 τ=140ms 指数平滑追滚动目标，再限速单帧 ≤2%（快速滚屏时数字是滑不是飞）；
     只在取整结果变化时写 DOM，静止时零写入 */
  const aN=1-Math.exp(-dt/140), lim=0.02*(dt/16.7);
  for(const ch of chapters){
    if(ch._kT==null) continue;
    if(ISO_T!=null) ch._kS=ch._kT;                 /* 探针模式直接取值，验收截图可复现 */
    else{
      if(ch._kS==null) ch._kS=0;
      let step=(ch._kT-ch._kS)*aN;
      if(step>lim) step=lim; else if(step<-lim) step=-lim;
      ch._kS+=step;
    }
    const bs=ch._numbs||(ch._numbs=ch.querySelectorAll('.num b'));
    for(const b of bs){ const v=Math.round((+b.dataset.v)*ch._kS); if(b.__v!==v){ b.textContent=v; b.__v=v; } }
  }
  if(ISO_T!=null || now-lastPlate>=30){
    lastPlate=now;
    const dpr=Math.min(2.5, window.devicePixelRatio||1);
    const aP=1-Math.exp(-dt/180);
    for(const p of plates){
      if(!p.active||p.dead) continue;
      if(p.scrub){
        if(ISO_T!=null) p.pr=p.prT!=null?p.prT:p.pr;   /* 探针模式直接取值，保证验收截图可复现 */
        else if(p.pr==null) p.pr=p.prT||0;
        else p.pr+=((p.prT||0)-p.pr)*aP;                /* 图版追针 τ=180ms：停滚后图还会自己滑一小段再停 */
      }
      const rct=p.cv.getBoundingClientRect();
      if(rct.width<4) continue;
      const W=Math.round(rct.width*dpr), H=Math.round(rct.height*dpr);
      if(p.cv.width!==W||p.cv.height!==H){ p.cv.width=W; p.cv.height=H; }
      p.c.setTransform(dpr,0,0,dpr,0,0);
      p.c.clearRect(0,0,rct.width,rct.height);   /* ← v6 鬼影事故修复：每帧先清屏 */
      try{ p.fn(p.c, rct.width, rct.height, tNow, p.scrub?p.pr:null); }catch(e){ p.dead=true; diag(e); }
    }
  }
}


  scrollFx();
  requestAnimationFrame(loop);
  return function destroy(){
    DEAD=true;
    _off.forEach(([t,ev,fn])=>t.removeEventListener(ev,fn));
    try{ io.disconnect(); }catch(e){}
    document.documentElement.classList.remove('noScroll','still');
    document.body.classList.remove('entered','scrolling');
    try{ clearTimeout(scrollIdleT); }catch(e){}
    delete document.body.dataset.flood;
    document.body.style.removeProperty('--mx');
    document.body.style.removeProperty('--my');
    ['rchgl','opgl','mgrgl','ancgl'].forEach(id=>{ const cv=document.getElementById(id); if(!cv) return;
      const gl=cv.getContext('webgl2')||cv.getContext('webgl'); if(gl){ const ex=gl.getExtension('WEBGL_lose_context'); if(ex) ex.loseContext(); } });
    const eh=document.getElementById('errhud'); if(eh&&eh.__mine) eh.remove();
  };
}
