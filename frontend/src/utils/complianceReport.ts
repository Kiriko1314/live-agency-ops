/**
 * 合规审查报告构建器
 * 输入一次审查任务的结论/命中/留痕，输出 Word 兼容的 HTML 文档与文件名。
 * 纯函数、无 DOM 依赖，便于单元测试与在浏览器端直接触发下载。
 */

export interface ReportViolation {
  snippet?: string;
  type?: string;
  severity?: string;
}

export interface ReportTrace {
  step?: string;
  outputDigest?: string;
  elapsedMs?: number;
}

export interface ReportInput {
  taskId: number | string;
  reviewer: string;
  reviewedText: string;
  materialId?: number | string | null;
  materialType?: string;
  riskScore: number;
  riskLevel: string;
  violations: ReportViolation[];
  traces: ReportTrace[];
  now?: Date;
}

function esc(s: any): string {
  return String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c] as string));
}

function pad2(n: number): string {
  return String(n).padStart(2, '0');
}

export function buildComplianceReport(input: ReportInput): { html: string; filename: string; reportNo: string } {
  const now = input.now || new Date();
  const stamp = `${now.getFullYear()}${pad2(now.getMonth() + 1)}${pad2(now.getDate())}${pad2(now.getHours())}${pad2(now.getMinutes())}`;
  const dateCn = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${pad2(now.getHours())}:${pad2(now.getMinutes())}`;
  const taskId = input.taskId || 'NA';
  const reportNo = `HGBG-${taskId}-${stamp}`;
  const reviewer = input.reviewer || '合规复核员';

  const scope = input.materialId
    ? `素材 #${input.materialId}（${input.materialType || '口播脚本'}）`
    : '粘贴文案（直审）';
  const text = input.reviewedText || '';
  const excerpt = text.slice(0, 60);

  const violations = input.violations || [];
  const traces = input.traces || [];
  const highN = violations.filter((v) => v.severity === '高').length;
  const midN = violations.filter((v) => v.severity === '中').length;
  const lowN = violations.filter((v) => v.severity === '低').length;
  const hasSimhash = violations.some((v) => v.type === 'SimHash');
  const hasVariant = violations.some((v) => v.type === '变体还原');
  const hasAc = violations.some((v) => v.type === 'AC自动机');
  const totalElapsed = traces.reduce((s, t) => s + (t.elapsedMs || 0), 0);

  const level = input.riskLevel || '低';
  const verdictMap: Record<string, string> = {
    严重: '禁止投放。建议立即下架相关内容，通知主播与品牌方，24 小时内完成整改并提交复核。',
    高: '修改后投放。须逐条删除或替换命中表述，完成二次审查并经合规复核员确认后方可排期。',
    中: '限流投放。建议替换命中片段，并在直播前进行口播风险提示，复核通过后正常投放。',
    低: '可投放。建议关注命中表述，避免在直播中反复使用，后续版本变更需重新送审。'
  };
  const verdict = violations.length === 0 ? '通过。本次送审内容未命中违规项，可按计划投放。' : verdictMap[level] || verdictMap['低'];

  const basis: string[][] = [];
  if (hasSimhash) basis.push(['中华人民共和国反不正当竞争法', '第八条', '经营者不得对其商品的性能、功能、质量、销售状况、用户评价、曾获得荣誉等作虚假或者引人误解的商业宣传。']);
  if (highN > 0 || hasAc) {
    basis.push(['中华人民共和国广告法', '第十七条', '除医疗、药品、医疗器械广告外，禁止其他任何广告涉及疾病治疗功能，并不得使用医疗用语或者易使推销的商品与药品、医疗器械相混淆的用语。']);
    basis.push(['中华人民共和国广告法', '第二十八条', '广告以虚假或者引人误解的内容欺骗、误导消费者的，构成虚假广告。']);
  }
  basis.push(['网络直播营销管理办法（试行）', '第十八条', '直播间运营者、直播营销人员从事网络直播营销活动，不得发布虚假信息，欺骗、误导用户。']);
  if (basis.length < 3) basis.push(['中华人民共和国广告法', '第七条', '广告内容不得使用“国家级”“最高级”“最佳”等绝对化用语，不得妨碍社会公共秩序或者违背社会良好风尚。']);

  const fixes: string[] = [];
  if (violations.length) {
    const snippets = [...new Set(violations.map((v) => v.snippet).filter(Boolean))].slice(0, 4);
    fixes.push(`对命中片段逐条删除或替换：${snippets.map((s) => `「${s}」`).join('、')}${violations.length > 4 ? ' 等' : ''}，共 ${violations.length} 处。`);
  }
  if (highN > 0) fixes.push(`高严重级命中 ${highN} 项，须在 24 小时内完成整改，并由合规复核员二次确认后方可排期投放。`);
  if (hasVariant) fixes.push('变体还原检出谐音、形近、符号拆分等规避写法，整改时需同步清理变体表述，防止二次命中。');
  if (hasSimhash) fixes.push('SimHash 检出与在库素材近重复内容，需重写相关段落并保留原创创作说明，避免被判定为洗稿。');
  fixes.push('本报告结论仅针对本次送审版本，素材内容或直播话术发生变更后须重新送审。');

  const vioRows = violations.length
    ? violations.map((v, i) => `<tr><td style="text-align:center">${i + 1}</td><td>${esc(v.snippet)}</td><td>${esc(v.type)}</td><td style="text-align:center">${esc(v.severity)}</td></tr>`).join('')
    : '<tr><td colspan="4" style="text-align:center">无命中项</td></tr>';

  const traceRows = traces.map((t) => `<tr><td>${esc(t.step)}</td><td>${esc(t.outputDigest)}</td><td style="text-align:center">${t.elapsedMs || 0} ms</td></tr>`).join('');

  const html = `<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word">
<head><meta charset="utf-8"><title>合规审查报告</title>
<style>
body{font-family:"Microsoft YaHei","SimSun";color:#222;margin:36px;font-size:13px;line-height:1.75}
h1{font-size:20px;text-align:center;margin:0 0 4px}
.sub{text-align:center;color:#666;font-size:12px;margin-bottom:20px}
table{border-collapse:collapse;width:100%;margin:10px 0 16px}
th,td{border:1px solid #bbb;padding:6px 8px;font-size:12.5px;vertical-align:top}
th{background:#f2f4f7;text-align:left;font-weight:700}
.h2{font-size:14px;font-weight:700;margin:20px 0 6px;border-left:4px solid #1f6feb;padding-left:8px}
.banner{border:1px solid #bbb;padding:12px 16px;margin:12px 0;background:#fafbfc}
.big{font-size:26px;font-weight:800;color:#b42318;margin-right:10px}
.mut{color:#666;font-size:12px}
ul,ol{margin:6px 0 0 20px;padding:0}
li{margin:4px 0}
.sign td{border:none;padding:10px 0;font-size:13px}
.foot{margin-top:26px;padding-top:8px;border-top:1px solid #ddd;color:#888;font-size:11px}
</style></head><body>
<h1>直播内容合规审查报告</h1>
<div class="sub">报告编号：${reportNo}</div>

<table>
<tr><th style="width:110px">审查对象</th><td>${esc(scope)}</td><th style="width:110px">审查任务号</th><td>${esc(taskId)}</td></tr>
<tr><th>审查时间</th><td>${dateCn}</td><th>审查人</th><td>${esc(reviewer)}</td></tr>
<tr><th>内容摘要</th><td colspan="3">${esc(excerpt)}${text.length > 60 ? '…' : ''}</td></tr>
</table>

<div class="h2">一、审查结论</div>
<div class="banner">
<span class="big">${input.riskScore} 分</span>
<span style="font-size:15px;font-weight:700">${esc(level)}风险</span>
<span class="mut" style="margin-left:14px">命中违规 ${violations.length} 项（高 ${highN} / 中 ${midN} / 低 ${lowN}）· 算法链路耗时 ${totalElapsed} ms</span>
<div style="margin-top:8px"><strong>处置意见：</strong>${esc(verdict)}</div>
</div>

<div class="h2">二、命中明细</div>
<table>
<tr><th style="width:46px">序号</th><th>命中片段</th><th style="width:110px">算法来源</th><th style="width:70px">严重级</th></tr>
${vioRows}
</table>

<div class="h2">三、算法链路留痕</div>
<table>
<tr><th style="width:110px">处理步骤</th><th>输出摘要</th><th style="width:90px">耗时</th></tr>
${traceRows}
</table>

<div class="h2">四、依据条款</div>
<ol>
${basis.map((b) => `<li><strong>《${esc(b[0])}》${esc(b[1])}</strong>：${esc(b[2])}</li>`).join('')}
</ol>

<div class="h2">五、整改要求</div>
<ul>
${fixes.map((f) => `<li>${esc(f)}</li>`).join('')}
</ul>

<table class="sign">
<tr><td style="width:50%">审查人：${esc(reviewer)}</td><td>复核人：______________</td></tr>
<tr><td>审查日期：${dateCn}</td><td>复核日期：______________</td></tr>
</table>

<div class="foot">本报告由直播机构运营管理系统「五级审查引擎」（规则预检 → 变体还原 → 相似检测 → 依据检索 → 加权定级）自动生成，结论基于本次送审内容与当前生效规则库，供内部合规归档与品牌方留档使用。</div>
</body></html>`;

  return { html, filename: `合规审查报告_${taskId}_${stamp}.doc`, reportNo };
}
