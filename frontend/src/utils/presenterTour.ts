/* 任务动线：按角色给出本人工作的推进顺序与要点。
   纯前端配置，不改动任何业务数据。
   文案口径（2026-11-25 定）：写"我的任务是什么、接下来做什么、做到哪了"，
   不出现演示/评审/排练/讲解这类措辞——这套面板是给使用者看的工作链，不是讲稿。

   开发备忘（不要写回界面文案）：
   · /liveOps/schedule 的档期裁决、/supply/settlement 的标记结算、
     /complianceCenter/rectify 的复审处置都是**会改真实数据**的按钮；
     对外展示或反复操作前，先用 _chk/demo_reset.py 打快照，看完再还原。

   交互口径（GuideTour.vue 按此实现）：
   · 列表项、「上一步/下一步」只切换选中步骤并展示该步说明，不跳转；
   · 只有「前往该页」才导航——选中步骤已在当前页或角色无权限时该按钮禁用；
   · 点面板外空白 = 折叠成小条（要边看边操作页面，误点不能把说明弄丢）；
   · Esc 或头部 ✕ = 真关闭，等同顶栏「动线」开关。 */

export interface TourStep {
  path: string;
  title: string;
  script: string;
}

export const TOURS: Record<string, { name: string; steps: TourStep[] }> = {
  manager: {
    name: '运营经理',
    steps: [
      { path: '/cockpit', title: '今日运营研判', script: '先看今日盘面：合同额、达成率、待处理冲突与违规风险，定下今天要推进的几件事。' },
      { path: '/mine/mgrStudio', title: '经理作业条', script: '上播、规则、异常三条链的作业都排在这里，按优先级逐条往下推。' },
      { path: '/liveOps/room', title: '直播作战室', script: '逐个直播间核对就绪状态、场地冲突和开播检查项，没过的先补齐再开播。' },
      { path: '/liveOps/schedule', title: '排期裁决', script: '档期冲突在这里定顺延；裁决会改到实际排期，改完回作战室确认那一场。' },
      { path: '/operationManage/order', title: '商单看板', script: '按状态流看商单卡在哪一列，待评审的先定能不能接、金额和毛利口径对不对得上。' },
      { path: '/supply/settlement', title: '结算中心', script: '生成结算单，核对分佣与毛利口径，确认无误后交下一环节。' },
      { path: '/liveOps/alerts', title: '预警分诊', script: '证照临期、合同到期、违规风险都汇到这里，分给责任人并记下处理时限。' },
      { path: '/liveOps/review', title: '场次复盘', script: '回看单场 GMV、观看与违规命中，把结论落回下一轮的排期和选品。' },
      { path: '/mine/workflow', title: '流程中心', script: '操作员提交的上播申请在这里批；退回的单只能由发起人重新提交。' }
    ]
  },
  operator: {
    name: '内容操作员',
    steps: [
      { path: '/cockpit', title: '今日内容研判', script: '先看手上的活：在约主播、待提交素材、证照合同临期，定今天先做哪几件。' },
      { path: '/liveOps/opsStudio', title: '素材作业台', script: '写文案的同时合规雷达会提示踩了哪些线，改到没有风险再送下一步。' },
      { path: '/liveOps/materials', title: '素材闭环', script: '自检通过后送审，状态跟着走；被拦下的会带着理由回到我这里。' },
      { path: '/liveOps/contentAnalysis', title: '内容分析', script: '看素材归档情况和各主播的产出，找出还欠哪几类内容、谁的需要补。' },
      { path: '/liveOps/review', title: '审查结果', script: '被驳回的素材带着引擎理由回来，按理由改完重新送审。' },
      { path: '/mine/workflow', title: '上播申请', script: '提交流程单给运营经理审批；被退回的单在这里重新提交。' }
    ]
  },
  rechecker: {
    name: '合规复核员',
    steps: [
      { path: '/cockpit', title: '今日合规研判', script: '先看复核队列压力和违规分布，定今天先处理哪一批。' },
      { path: '/complianceCenter/workbench', title: '审查工作台', script: '逐条看五级审查链路的命中明细，判通过还是驳回都要拿得出依据。' },
      { path: '/liveOps/review', title: '复核处置', script: '通过或驳回在这里定，驳回必须带理由回到操作员手上。' },
      { path: '/complianceCenter/rule', title: '规则提议', script: '规则在这里只读，要改就走规则变更流程单——审改分离，改规则的人不能自己批。' },
      { path: '/complianceCenter/dashboard', title: '变体核查', script: '拿谐音、全角这类变体写法回测规则，确认归一化之后照样能命中。' },
      { path: '/complianceCenter/rectify', title: '整改复审', script: '复审整改任务有没有真改到位，逾期的转进预警继续追。' }
    ]
  },
  admin: {
    name: '系统管理员',
    steps: [
      { path: '/cockpit', title: '今日平台研判', script: '先看平台健康度：节点体检、违规分布、审计热度，定今天要处理的异常。' },
      { path: '/govern/govStudio', title: '治理中枢', script: '规则发布审批和异常处置确认在这里收口。' },
      { path: '/govern/mainline', title: '主线监督', script: '盯一份素材从生产到归档的完整流转，看卡在哪个环节、谁的手上。' },
      { path: '/govern/audit', title: '操作审计', script: '所有写操作都有留痕，按人、按时间倒查谁改了什么。' },
      { path: '/complianceCenter/violation', title: '违规治理', script: '看全量违规项和处置状态，把没闭环的挑出来催办。' },
      { path: '/mine/workflow', title: '规则发布', script: '复核员提的规则变更单在这里审，通过后发布进审查引擎词库。' }
    ]
  }
};

const ON_KEY = 'grad_tour_on';
export function tourOn(): boolean {
  return sessionStorage.getItem(ON_KEY) === '1';
}
export function setTour(on: boolean) {
  sessionStorage.setItem(ON_KEY, on ? '1' : '0');
}
