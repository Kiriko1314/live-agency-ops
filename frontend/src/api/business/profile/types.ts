export interface ProfileVO {
  /**
   * 主播ID(主键兼外键,1:1)
   */
  anchorId: string | number;

  /**
   * 综合合规分
   */
  totalScore: number;

  /**
   * 内容违规维度分
   */
  dimViolation: number;

  /**
   * 整改时效维度分
   */
  dimRectify: number;

  /**
   * 复核推翻维度分
   */
  dimOverturn: number;

  /**
   * 更新时间
   */
  updatedAt: string;

}

export interface ProfileForm extends BaseEntity {
  /**
   * 主播ID(主键兼外键,1:1)
   */
  anchorId?: string | number;

  /**
   * 综合合规分
   */
  totalScore?: number;

  /**
   * 内容违规维度分
   */
  dimViolation?: number;

  /**
   * 整改时效维度分
   */
  dimRectify?: number;

  /**
   * 复核推翻维度分
   */
  dimOverturn?: number;

  /**
   * 更新时间
   */
  updatedAt?: string;

}

export interface ProfileQuery extends PageQuery {

  /**
   * 综合合规分
   */
  totalScore?: number;

  /**
   * 内容违规维度分
   */
  dimViolation?: number;

  /**
   * 整改时效维度分
   */
  dimRectify?: number;

  /**
   * 复核推翻维度分
   */
  dimOverturn?: number;

  /**
   * 更新时间
   */
  updatedAt?: string;

  /**
   * 日期范围参数
   */
  params?: any;
}
