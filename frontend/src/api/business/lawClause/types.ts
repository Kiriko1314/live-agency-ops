export interface LawClauseVO {
  /**
   * 法条ID
   */
  clauseId: string | number;

  /**
   * 法规名称
   */
  lawName: string;

  /**
   * 条款号
   */
  articleNo: string;

  /**
   * 条款全文
   */
  fullText: string;

  /**
   * 适用违规类别
   */
  category: string;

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

export interface LawClauseForm extends BaseEntity {
  /**
   * 法条ID
   */
  clauseId?: string | number;

  /**
   * 法规名称
   */
  lawName?: string;

  /**
   * 条款号
   */
  articleNo?: string;

  /**
   * 条款全文
   */
  fullText?: string;

  /**
   * 适用违规类别
   */
  category?: string;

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

export interface LawClauseQuery extends PageQuery {

  /**
   * 法规名称
   */
  lawName?: string;

  /**
   * 条款号
   */
  articleNo?: string;

  /**
   * 条款全文
   */
  fullText?: string;

  /**
   * 适用违规类别
   */
  category?: string;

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
