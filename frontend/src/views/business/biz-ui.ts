/**
 * 业务码值统一表：下拉选项 + 表格格式化
 * 选项口径 = 库中实际值（优先）∪ 列注释口径（补全），保证存量数据正确显示、新录入有合理选项。
 * varchar 码值 value=label；tinyint 码值 value 为数字。
 */
type Opt = { value: string | number; label: string };

const OPTS: Record<string, Opt[]> = {
  gender: [
    { value: 0, label: '未知' },
    { value: 1, label: '男' },
    { value: 2, label: '女' }
  ],
  anchorLevel: [
    { value: '金牌', label: '金牌' },
    { value: '银牌', label: '银牌' },
    { value: '铜牌', label: '铜牌' },
    { value: '普通', label: '普通' }
  ],
  signStatus: [
    { value: '已签约', label: '已签约' },
    { value: '已解约', label: '已解约' },
    { value: '在约', label: '在约' }
  ],
  certType: [
    { value: '身份证', label: '身份证' },
    { value: '行业资质', label: '行业资质' },
    { value: '平台认证', label: '平台认证' }
  ],
  remindFlag: [
    { value: 0, label: '否' },
    { value: 1, label: '是' }
  ],
  trainResult: [
    { value: '合格', label: '合格' },
    { value: '不合格', label: '不合格' },
    { value: '补考', label: '补考' }
  ],
  clientLevel: [
    { value: '普通', label: '普通' },
    { value: '重点', label: '重点' },
    { value: '战略', label: '战略' }
  ],
  creditStatus: [
    { value: '良好', label: '良好' },
    { value: '待核实', label: '待核实' },
    { value: '风险', label: '风险' }
  ],
  contractStatus: [
    { value: '履约中', label: '履约中' },
    { value: '生效中', label: '生效中' },
    { value: '已到期', label: '已到期' },
    { value: '已终止', label: '已终止' }
  ],
  changeType: [
    { value: '续约', label: '续约' },
    { value: '变更', label: '变更' },
    { value: '终止', label: '终止' }
  ],
  precheckResult: [
    { value: '通过', label: '通过' },
    { value: '不通过', label: '不通过' }
  ],
  materialType: [
    { value: '口播脚本', label: '口播脚本' },
    { value: '文案', label: '文案' },
    { value: '话术', label: '话术' }
  ],
  reviewStatus: [
    { value: '未提交', label: '未提交' },
    { value: '审查中', label: '审查中' },
    { value: '待复核', label: '待复核' },
    { value: '待审批', label: '待审批' },
    { value: '已归档', label: '已归档' },
    { value: '已驳回', label: '已驳回' }
  ],
  orderStatus: [
    { value: '待评审', label: '待评审' },
    { value: '进行中', label: '进行中' },
    { value: '已排期', label: '已排期' },
    { value: '预检通过', label: '预检通过' },
    { value: '预检不通过', label: '预检不通过' },
    { value: '已完播', label: '已完播' },
    { value: '已驳回', label: '已驳回' }
  ],
  precheckStatus: [
    { value: '待预检', label: '待预检' },
    { value: '通过', label: '通过' },
    { value: '不通过', label: '不通过' }
  ],
  verdict: [
    { value: '确认', label: '确认' },
    { value: '推翻', label: '推翻' },
    { value: '改判', label: '改判' }
  ],
  rectifyStatus: [
    { value: '整改中', label: '整改中' },
    { value: '待复审', label: '待复审' },
    { value: '已完成', label: '已完成' },
    { value: '已销项', label: '已销项' },
    { value: '已超期', label: '已超期' }
  ],
  taskStatus: [
    { value: '待初审', label: '待初审' },
    { value: '待复核', label: '待复核' },
    { value: '待审批', label: '待审批' },
    { value: '已归档', label: '已归档' },
    { value: '已驳回', label: '已驳回' }
  ],
  aiAssistStatus: [
    { value: '未启用', label: '未启用' },
    { value: '已生成', label: '已生成' }
  ],
  ruleType: [
    { value: '敏感词', label: '敏感词' },
    { value: '绝对化用语', label: '绝对化用语' },
    { value: '虚假承诺', label: '虚假承诺' },
    { value: '误导对比', label: '误导对比' },
    { value: '行业禁语', label: '行业禁语' }
  ],
  severity: [
    { value: '高', label: '高' },
    { value: '中', label: '中' },
    { value: '低', label: '低' }
  ],
  enabled: [
    { value: 0, label: '停用' },
    { value: 1, label: '启用' }
  ],
  contentType: [
    { value: '口播文本', label: '口播文本' },
    { value: '文案', label: '文案' },
    { value: '话术', label: '话术' },
    { value: '通用', label: '通用' }
  ],
  conflictFlag: [
    { value: 0, label: '无' },
    { value: 1, label: '有' }
  ],
  eventType: [
    { value: '审查违规扣分', label: '审查违规扣分' },
    { value: '违规', label: '违规' },
    { value: '整改', label: '整改' },
    { value: '复核推翻', label: '复核推翻' }
  ],
  archiveStatus: [
    { value: '未归档', label: '未归档' },
    { value: '已归档', label: '已归档' }
  ],
  studioType: [
    { value: '直播间', label: '直播间' },
    { value: '演播厅', label: '演播厅' },
    { value: '外景', label: '外景' }
  ],
  studioStatus: [
    { value: '可用', label: '可用' },
    { value: '停用', label: '停用' },
    { value: '维修', label: '维修' }
  ],
  variantKind: [
    { value: '谐音', label: '谐音' },
    { value: '形近', label: '形近' },
    { value: '拆字', label: '拆字' },
    { value: '拼音', label: '拼音' },
    { value: 'emoji', label: 'emoji' }
  ]
};

/** 取某组码值选项 */
export const bizOpt = (key: string): Opt[] => OPTS[key] || [];

/** 表格列格式化：码值→可读文字；未匹配原样返回（存量数据永不显示空） */
export const bizFmt = (key: string, v: any): string => {
  const o = (OPTS[key] || []).find((x) => x.value === v);
  return o ? o.label : v == null || v === '' ? '-' : String(v);
};
