export interface RuleVO {
  /**
   * 规则ID
   */
  ruleId: string | number;

  /**
   * 规则包ID(→t_rule_pack)
   */
  packId: string | number;

  /**
   * 匹配模式/关键词
   */
  pattern: string;

  /**
   * 违规类型(四类)
   */
  type: string;

  /**
   * 默认严重度(高/中/低)
   */
  severity: string;

  /**
   * 加权权重
   */
  weight: number;

  /**
   * 启用 0停用 1启用
   */
  enabled: number;

  /**
   * 创建时间
   */
  createdAt: string;

  /**
   * 更新时间
   */
  updatedAt: string;

  /**
   * 逻辑删除 0否 1是
   */
  deleted: number;

}

export interface RuleForm extends BaseEntity {
  /**
   * 规则ID
   */
  ruleId?: string | number;

  /**
   * 规则包ID(→t_rule_pack)
   */
  packId?: string | number;

  /**
   * 匹配模式/关键词
   */
  pattern?: string;

  /**
   * 违规类型(四类)
   */
  type?: string;

  /**
   * 默认严重度(高/中/低)
   */
  severity?: string;

  /**
   * 加权权重
   */
  weight?: number;

  /**
   * 启用 0停用 1启用
   */
  enabled?: number;

  /**
   * 创建时间
   */
  createdAt?: string;

  /**
   * 更新时间
   */
  updatedAt?: string;

  /**
   * 逻辑删除 0否 1是
   */
  deleted?: number;

}

export interface RuleQuery extends PageQuery {

  /**
   * 规则包ID(→t_rule_pack)
   */
  packId?: string | number;

  /**
   * 匹配模式/关键词
   */
  pattern?: string;

  /**
   * 违规类型(四类)
   */
  type?: string;

  /**
   * 默认严重度(高/中/低)
   */
  severity?: string;

  /**
   * 加权权重
   */
  weight?: number;

  /**
   * 启用 0停用 1启用
   */
  enabled?: number;

  /**
   * 创建时间
   */
  createdAt?: string;

  /**
   * 更新时间
   */
  updatedAt?: string;

  /**
   * 逻辑删除 0否 1是
   */
  deleted?: number;

  /**
   * 日期范围参数
   */
  params?: any;
}
