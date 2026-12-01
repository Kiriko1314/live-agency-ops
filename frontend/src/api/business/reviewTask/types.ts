export interface ReviewTaskVO {
  /**
   * 审查任务ID
   */
  taskId: string | number;

  /**
   * 素材ID(→t_material)
   */
  materialId: string | number;

  /**
   * 状态(待初审/待复核/待审批/已归档/已驳回)
   */
  status: string;

  /**
   * 综合风险分
   */
  riskScore: number;

  /**
   * AI辅助状态(未启用/已生成)
   */
  aiAssistStatus: string;

  /**
   * AI改写建议
   */
  aiSuggestion: string;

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

export interface ReviewTaskForm extends BaseEntity {
  /**
   * 审查任务ID
   */
  taskId?: string | number;

  /**
   * 素材ID(→t_material)
   */
  materialId?: string | number;

  /**
   * 状态(待初审/待复核/待审批/已归档/已驳回)
   */
  status?: string;

  /**
   * 综合风险分
   */
  riskScore?: number;

  /**
   * AI辅助状态(未启用/已生成)
   */
  aiAssistStatus?: string;

  /**
   * AI改写建议
   */
  aiSuggestion?: string;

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

export interface ReviewTaskQuery extends PageQuery {

  /**
   * 素材ID(→t_material)
   */
  materialId?: string | number;

  /**
   * 状态(待初审/待复核/待审批/已归档/已驳回)
   */
  status?: string;

  /**
   * 综合风险分
   */
  riskScore?: number;

  /**
   * AI辅助状态(未启用/已生成)
   */
  aiAssistStatus?: string;

  /**
   * AI改写建议
   */
  aiSuggestion?: string;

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
