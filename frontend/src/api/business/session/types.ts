export interface SessionVO {
  /**
   * 场次ID
   */
  sessionId: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId: string | number;

  /**
   * 关联商单ID(→t_order)
   */
  orderId: string | number;

  /**
   * 关联排期ID(→t_schedule)
   */
  scheduleId: string | number;

  /**
   * 开播时间
   */
  startTime: string;

  /**
   * 下播时间
   */
  endTime: string;

  /**
   * 归档状态(未归档/已归档)
   */
  archiveStatus: string;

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

export interface SessionForm extends BaseEntity {
  /**
   * 场次ID
   */
  sessionId?: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 关联商单ID(→t_order)
   */
  orderId?: string | number;

  /**
   * 关联排期ID(→t_schedule)
   */
  scheduleId?: string | number;

  /**
   * 开播时间
   */
  startTime?: string;

  /**
   * 下播时间
   */
  endTime?: string;

  /**
   * 归档状态(未归档/已归档)
   */
  archiveStatus?: string;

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

export interface SessionQuery extends PageQuery {

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 关联商单ID(→t_order)
   */
  orderId?: string | number;

  /**
   * 关联排期ID(→t_schedule)
   */
  scheduleId?: string | number;

  /**
   * 开播时间
   */
  startTime?: string;

  /**
   * 下播时间
   */
  endTime?: string;

  /**
   * 归档状态(未归档/已归档)
   */
  archiveStatus?: string;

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
