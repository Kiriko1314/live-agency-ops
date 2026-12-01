/**
 * 可视化工具箱：统一取色 / 坐标轴 / tooltip / 常用图表 option 构造。
 * 所有颜色来自主题 CSS 变量，五套主题自动适配。
 */

export const vizVar = (name: string, fallback: string): string => {
  const v = getComputedStyle(document.documentElement).getPropertyValue(name).trim();
  return v || fallback;
};

export interface VizPalette {
  accent: string;
  accentT: string;
  gold: string;
  rose: string;
  emerald: string;
  blue: string;
  purple: string;
  orange: string;
  text: string;
  line: string;
  panel: string;
}

export function vizPalette(): VizPalette {
  return {
    accent: vizVar('--accent', '#22d3ee'),
    accentT: vizVar('--accent-t', '#67e8f9'),
    gold: vizVar('--gold', '#e7b93c'),
    rose: vizVar('--rose', '#fb7185'),
    emerald: vizVar('--emerald', '#34d399'),
    blue: vizVar('--blue', '#3b82f6'),
    purple: '#a78bfa',
    orange: '#f97316',
    text: vizVar('--mut', '#94a3b8'),
    line: 'rgba(148,163,184,.16)',
    panel: vizVar('--panel', '#0f172a')
  };
}

export function vizAxis(text: string, line: string) {
  return {
    axisLine: { lineStyle: { color: line } },
    axisTick: { show: false },
    axisLabel: { color: text, fontSize: 10.5 },
    splitLine: { lineStyle: { color: line } }
  };
}

export function vizTooltip(dark = false) {
  return {
    backgroundColor: dark ? 'rgba(10,16,32,.94)' : 'rgba(15,23,42,.94)',
    borderColor: 'rgba(148,163,184,.3)',
    textStyle: { color: '#e2e8f0', fontSize: 12 }
  };
}

/** 极坐标条形：TOP 榜单的放射状表达 */
export function polarBarOption(rows: { name: string; value: number }[], dark = false) {
  const c = vizPalette();
  const text = dark ? 'rgba(203,213,225,.72)' : c.text;
  const max = Math.max(1, ...rows.map((r) => Number(r.value)));
  return {
    tooltip: { ...vizTooltip(dark), trigger: 'item' },
    polar: { radius: ['20%', '82%'], center: ['50%', '50%'] },
    angleAxis: {
      type: 'category',
      data: rows.map((r) => r.name),
      startAngle: 90,
      axisLabel: { color: text, fontSize: 10, interval: 0 },
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { show: false }
    },
    radiusAxis: { max, axisLabel: { show: false }, axisLine: { show: false }, axisTick: { show: false }, splitLine: { show: false } },
    series: [{
      type: 'bar',
      coordinateSystem: 'polar',
      data: rows.map((r) => Number(r.value)),
      itemStyle: {
        borderRadius: [8, 8, 0, 0],
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: c.accentT },
            { offset: 1, color: c.accent + '55' }
          ]
        }
      },
      label: { show: true, position: 'middle', color: '#fff', fontSize: 10, fontWeight: 600 },
      emphasis: { itemStyle: { color: c.gold } }
    }]
  };
}

/** 南丁格尔玫瑰：来源/占比表达 */
export function roseOption(rows: { name: string; value: number }[], dark = false, opts?: { legend?: boolean }) {
  const c = vizPalette();
  const text = dark ? 'rgba(203,213,225,.72)' : c.text;
  const colors = [c.rose, c.gold, c.accent, c.purple, c.emerald, c.orange];
  const showLegend = opts?.legend !== false;
  return {
    tooltip: { ...vizTooltip(dark), trigger: 'item' },
    legend: { show: showLegend, bottom: 0, icon: 'circle', itemWidth: 7, itemHeight: 7, textStyle: { color: text, fontSize: 10 } },
    series: [{
      type: 'pie',
      roseType: 'area',
      radius: showLegend ? ['18%', '72%'] : ['16%', '64%'],
      center: ['50%', showLegend ? '44%' : '50%'],
      itemStyle: { borderColor: dark ? 'rgba(10,16,32,.9)' : c.panel, borderWidth: 2, borderRadius: 4 },
      label: { color: text, fontSize: 10, formatter: '{b} {c}' },
      labelLine: { lineStyle: { color: c.line } },
      data: rows.map((r, i) => ({ name: r.name, value: r.value, itemStyle: { color: colors[i % colors.length] } }))
    }]
  };
}

/** 矩形树图：面积=金额，色=指标；自带下钻面包屑 */
export function treemapOption(rows: { name: string; value: number; extra?: number }[], dark = false, opts?: { extraLabel?: string; colorMode?: 'index' | 'heat' | 'margin' }) {
  const c = vizPalette();
  const text = dark ? 'rgba(203,213,225,.8)' : c.text;
  const maxExtra = Math.max(1, ...rows.map((r) => Number(r.extra ?? 0)));
  return {
    tooltip: {
      ...vizTooltip(dark),
      formatter: (p: any) => `${p.name}<br/>${Number(p.value).toLocaleString()}${p.data.extra != null ? `<br/>${opts?.extraLabel || '指标'} ${p.data.extra}` : ''}`
    },
    series: [{
      type: 'treemap',
      roam: false,
      nodeClick: 'zoomToNode',
      breadcrumb: { show: false },
      label: { show: true, color: '#fff', fontSize: 11, formatter: '{b}', textBorderColor: 'rgba(0,0,0,.35)', textBorderWidth: 2 },
      upperLabel: { show: false },
      itemStyle: { borderColor: dark ? 'rgba(10,16,32,.9)' : c.panel, borderWidth: 2, gapWidth: 2 },
      levels: [{ itemStyle: { borderWidth: 0, gapWidth: 3 } }],
      data: rows.map((r, i) => {
        const t = maxExtra > 0 ? Number(r.extra ?? 0) / maxExtra : 0;
        const base = [c.accent, c.blue, c.purple, c.emerald, c.gold, c.rose, c.orange][i % 7];
        const heat = t >= 0.66 ? c.rose + 'dd' : t >= 0.33 ? c.gold + 'dd' : c.emerald + 'cc';
        const m = Number(r.extra ?? 0);
        const margin = m >= 40 ? c.emerald + 'dd' : m >= 32 ? c.gold + 'dd' : c.rose + 'dd';
        const color = opts?.colorMode === 'heat' ? heat : opts?.colorMode === 'margin' ? margin : base + (t > 0.6 ? 'dd' : t > 0.3 ? 'aa' : '77');
        return { name: r.name, value: Math.max(1, Number(r.value)), extra: r.extra, itemStyle: { color } };
      })
    }]
  };
}

/** 河流带：多序列平滑堆叠的面积带（比柱线更有流动感，ECharts 6 稳定渲染） */
export function themeRiverOption(dates: string[], series: { name: string; values: number[]; color: string }[], dark = false) {
  const c = vizPalette();
  const text = dark ? 'rgba(203,213,225,.72)' : c.text;
  return {
    tooltip: { ...vizTooltip(dark), trigger: 'axis', axisPointer: { type: 'line', lineStyle: { color: c.line } } },
    legend: { data: series.map((s) => s.name), textStyle: { color: text, fontSize: 10 }, right: 4, top: 0, icon: 'circle', itemWidth: 7, itemHeight: 7 },
    grid: { left: 34, right: 14, top: 30, bottom: 24 },
    xAxis: {
      type: 'category', boundaryGap: false, data: dates,
      axisLine: { lineStyle: { color: c.line } }, axisTick: { show: false },
      axisLabel: { color: text, fontSize: 10, interval: 1 }
    },
    yAxis: { type: 'value', ...vizAxis(text, c.line), name: '条', nameTextStyle: { color: text, fontSize: 10 } },
    series: series.map((s) => ({
      name: s.name,
      type: 'line',
      stack: 'river',
      smooth: 0.5,
      symbol: 'none',
      lineStyle: { width: 0 },
      areaStyle: {
        opacity: 0.9,
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: s.color + 'cc' },
            { offset: 1, color: s.color + '22' }
          ]
        }
      },
      emphasis: { focus: 'series' },
      data: s.values
    }))
  };
}

/** 地平线热力条：14 天密度，替代柱线趋势 */
export function heatStripOption(days: { date: string; value: number }[], dark = false) {
  const c = vizPalette();
  const text = dark ? 'rgba(203,213,225,.72)' : c.text;
  const max = Math.max(1, ...days.map((d) => Number(d.value)));
  return {
    tooltip: { ...vizTooltip(dark), formatter: (p: any) => `${days[p.dataIndex]?.date}<br/>${p.value} 条` },
    grid: { left: 10, right: 10, top: 8, bottom: 6 },
    xAxis: { type: 'category', data: days.map((d) => d.date.slice(5)), axisLabel: { show: false }, axisLine: { show: false }, axisTick: { show: false } },
    yAxis: { type: 'category', data: [''], show: false },
    visualMap: {
      min: 0, max, show: false,
      inRange: { color: dark ? ['rgba(34,211,238,.08)', 'rgba(34,211,238,.5)', 'rgba(251,113,133,.9)'] : ['rgba(34,211,238,.08)', 'rgba(34,211,238,.45)', 'rgba(225,29,72,.85)'] }
    },
    series: [{
      type: 'heatmap',
      data: days.map((d, i) => [i, 0, Number(d.value)]),
      itemStyle: { borderRadius: 5, borderColor: dark ? 'rgba(10,16,32,.8)' : c.panel, borderWidth: 2 },
      label: { show: true, color: '#fff', fontSize: 10, formatter: (p: any) => (Number(p.value[2]) || '') }
    }]
  };
}

/** 四象限散点：x=违规量，y=合规分，气泡=场次 */
export function quadrantOption(
  rows: { name: string; x: number; y: number; size?: number }[],
  opts: { xName: string; yName: string; dark?: boolean }
) {
  const c = vizPalette();
  const text = opts.dark ? 'rgba(203,213,225,.72)' : c.text;
  const maxX = Math.max(1, ...rows.map((r) => r.x));
  const yMin = 40, yMax = 100;
  const xMid = Math.round(maxX / 2);
  const yMid = 75;
  return {
    tooltip: { ...vizTooltip(opts.dark), formatter: (p: any) => `${p.data.name}<br/>${opts.xName} ${p.data.x} · ${opts.yName} ${p.data.y}` },
    grid: { left: 42, right: 18, top: 26, bottom: 30 },
    xAxis: { name: opts.xName, nameTextStyle: { color: text, fontSize: 10 }, type: 'value', ...vizAxis(text, c.line) },
    yAxis: { name: opts.yName, nameTextStyle: { color: text, fontSize: 10 }, type: 'value', min: yMin, max: yMax, ...vizAxis(text, c.line) },
    series: [{
      type: 'scatter',
      symbolSize: (v: any[]) => 12 + Math.min(26, Number(v[2] || 0) * 4),
      label: { show: true, position: 'top', formatter: (p: any) => p.data.name, color: text, fontSize: 9 },
      data: rows.map((r) => ({ name: r.name, value: [r.x, r.y, r.size || 0], x: r.x, y: r.y, itemStyle: { color: r.y >= yMid ? c.emerald + 'cc' : c.rose + 'cc', borderColor: '#fff', borderWidth: 1 } })),
      markLine: {
        silent: true, symbol: 'none',
        lineStyle: { color: c.line, type: 'dashed' },
        data: [{ xAxis: xMid }, { yAxis: yMid }],
        label: { show: false }
      },
      markArea: {
        silent: true,
        label: { show: false },
        data: []
      }
    }]
  };
}

/** 迷你折线路径（sparkline）：给定值序列返回 SVG path，宽高由调用方定 */
export function sparklinePath(values: number[], w = 84, h = 22): string {
  if (!values.length) return '';
  const max = Math.max(...values), min = Math.min(...values);
  const span = max - min || 1;
  return values
    .map((v, i) => {
      const x = (i * w) / Math.max(1, values.length - 1);
      const y = h - 2 - ((v - min) / span) * (h - 4);
      return `${i === 0 ? 'M' : 'L'}${x.toFixed(1)},${y.toFixed(1)}`;
    })
    .join(' ');
}
