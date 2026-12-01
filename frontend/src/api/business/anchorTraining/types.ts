export interface AnchorTrainingVO {
  /**
   * 培训记录ID
   */
  trainingId: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId: string | number;

  /**
   * 培训主题
   */
  theme: string;

  /**
   * 培训日期
   */
  trainDate: string;

  /**
   * 讲师/组织人
   */
  trainer: string;

  /**
   * 考核结果(合格/不合格/补考)
   */
  result: string;

  /**
   * 备注
   */
  remark: string;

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

export interface AnchorTrainingForm extends BaseEntity {
  /**
   * 培训记录ID
   */
  trainingId?: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 培训主题
   */
  theme?: string;

  /**
   * 培训日期
   */
  trainDate?: string;

  /**
   * 讲师/组织人
   */
  trainer?: string;

  /**
   * 考核结果(合格/不合格/补考)
   */
  result?: string;

  /**
   * 备注
   */
  remark?: string;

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

export interface AnchorTrainingQuery extends PageQuery {

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 培训主题
   */
  theme?: string;

  /**
   * 培训日期
   */
  trainDate?: string;

  /**
   * 讲师/组织人
   */
  trainer?: string;

  /**
   * 考核结果(合格/不合格/补考)
   */
  result?: string;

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
