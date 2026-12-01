export interface LawCaseVO {
  /**
   * 案例ID
   */
  caseId: string | number;

  /**
   * 依据法条ID(→t_law_clause)
   */
  clauseId: string | number;

  /**
   * 处罚机关
   */
  authority: string;

  /**
   * 处罚文书编号
   */
  penaltyDocNo: string;

  /**
   * 案例摘要
   */
  summary: string;

  /**
   * 公布日期
   */
  publishDate: string;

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

export interface LawCaseForm extends BaseEntity {
  /**
   * 案例ID
   */
  caseId?: string | number;

  /**
   * 依据法条ID(→t_law_clause)
   */
  clauseId?: string | number;

  /**
   * 处罚机关
   */
  authority?: string;

  /**
   * 处罚文书编号
   */
  penaltyDocNo?: string;

  /**
   * 案例摘要
   */
  summary?: string;

  /**
   * 公布日期
   */
  publishDate?: string;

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

export interface LawCaseQuery extends PageQuery {

  /**
   * 依据法条ID(→t_law_clause)
   */
  clauseId?: string | number;

  /**
   * 处罚机关
   */
  authority?: string;

  /**
   * 处罚文书编号
   */
  penaltyDocNo?: string;

  /**
   * 案例摘要
   */
  summary?: string;

  /**
   * 公布日期
   */
  publishDate?: string;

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
