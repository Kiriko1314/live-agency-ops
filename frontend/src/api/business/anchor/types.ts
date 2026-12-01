export interface AnchorVO {
  /**
   * 主播ID
   */
  anchorId: string | number;

  /**
   * 主播姓名/艺名
   */
  name: string;

  /**
   * 性别 0未知 1男 2女
   */
  gender: number;

  /**
   * 联系电话
   */
  phone: string;

  /**
   * 主要直播平台
   */
  platform: string;

  /**
   * 主类目
   */
  category: string;

  /**
   * 等级(普通/金牌/头部)
   */
  level: string;

  /**
   * 签约状态(未签约/在约/解约)
   */
  signStatus: string;

  /**
   * 合规风险分缓存(与t_profile.total_score同步)
   */
  riskScore: number;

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

export interface AnchorForm extends BaseEntity {
  /**
   * 主播ID
   */
  anchorId?: string | number;

  /**
   * 主播姓名/艺名
   */
  name?: string;

  /**
   * 性别 0未知 1男 2女
   */
  gender?: number;

  /**
   * 联系电话
   */
  phone?: string;

  /**
   * 主要直播平台
   */
  platform?: string;

  /**
   * 主类目
   */
  category?: string;

  /**
   * 等级(普通/金牌/头部)
   */
  level?: string;

  /**
   * 签约状态(未签约/在约/解约)
   */
  signStatus?: string;

  /**
   * 合规风险分缓存(与t_profile.total_score同步)
   */
  riskScore?: number;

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

export interface AnchorQuery extends PageQuery {

  /**
   * 主播姓名/艺名
   */
  name?: string;

  /**
   * 性别 0未知 1男 2女
   */
  gender?: number;

  /**
   * 联系电话
   */
  phone?: string;

  /**
   * 主要直播平台
   */
  platform?: string;

  /**
   * 主类目
   */
  category?: string;

  /**
   * 等级(普通/金牌/头部)
   */
  level?: string;

  /**
   * 签约状态(未签约/在约/解约)
   */
  signStatus?: string;

  /**
   * 合规风险分缓存(与t_profile.total_score同步)
   */
  riskScore?: number;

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
