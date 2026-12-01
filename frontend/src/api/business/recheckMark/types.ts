export interface RecheckMarkVO {
  /**
   * 标注ID
   */
  markId: string | number;

  /**
   * 审查任务ID(→t_review_task)
   */
  taskId: string | number;

  /**
   * 违规项ID(→t_violation)
   */
  violationId: string | number;

  /**
   * 裁定(确认/推翻/改判)
   */
  verdict: string;

  /**
   * 复核员(→t_user)
   */
  markerId: string | number;

  /**
   * 是否入评测集 0否 1是
   */
  inEvalSet: number;

  /**
   * 标注时间
   */
  createdAt: string;

}

export interface RecheckMarkForm extends BaseEntity {
  /**
   * 标注ID
   */
  markId?: string | number;

  /**
   * 审查任务ID(→t_review_task)
   */
  taskId?: string | number;

  /**
   * 违规项ID(→t_violation)
   */
  violationId?: string | number;

  /**
   * 裁定(确认/推翻/改判)
   */
  verdict?: string;

  /**
   * 复核员(→t_user)
   */
  markerId?: string | number;

  /**
   * 是否入评测集 0否 1是
   */
  inEvalSet?: number;

  /**
   * 标注时间
   */
  createdAt?: string;

}

export interface RecheckMarkQuery extends PageQuery {

  /**
   * 审查任务ID(→t_review_task)
   */
  taskId?: string | number;

  /**
   * 违规项ID(→t_violation)
   */
  violationId?: string | number;

  /**
   * 裁定(确认/推翻/改判)
   */
  verdict?: string;

  /**
   * 复核员(→t_user)
   */
  markerId?: string | number;

  /**
   * 是否入评测集 0否 1是
   */
  inEvalSet?: number;

  /**
   * 标注时间
   */
  createdAt?: string;

  /**
   * 日期范围参数
   */
  params?: any;
}
