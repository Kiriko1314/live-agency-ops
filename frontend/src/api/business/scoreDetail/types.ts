export interface ScoreDetailVO {
  /**
   * 明细ID
   */
  detailId: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId: string | number;

  /**
   * 事件类型(违规/整改/复核推翻)
   */
  eventType: string;

  /**
   * 分值变化(正加负减)
   */
  delta: number;

  /**
   * 来源ID(违规项/整改/标注ID)
   */
  sourceId: string | number;

  /**
   * 发生时间
   */
  createdAt: string;

}

export interface ScoreDetailForm extends BaseEntity {
  /**
   * 明细ID
   */
  detailId?: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 事件类型(违规/整改/复核推翻)
   */
  eventType?: string;

  /**
   * 分值变化(正加负减)
   */
  delta?: number;

  /**
   * 来源ID(违规项/整改/标注ID)
   */
  sourceId?: string | number;

  /**
   * 发生时间
   */
  createdAt?: string;

}

export interface ScoreDetailQuery extends PageQuery {

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 事件类型(违规/整改/复核推翻)
   */
  eventType?: string;

  /**
   * 分值变化(正加负减)
   */
  delta?: number;

  /**
   * 来源ID(违规项/整改/标注ID)
   */
  sourceId?: string | number;

  /**
   * 发生时间
   */
  createdAt?: string;

  /**
   * 日期范围参数
   */
  params?: any;
}
