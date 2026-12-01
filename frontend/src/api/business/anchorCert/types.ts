export interface AnchorCertVO {
  /**
   * 证照ID
   */
  certId: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId: string | number;

  /**
   * 证照类型(身份证/行业资质/平台认证)
   */
  certType: string;

  /**
   * 证照编号
   */
  certNo: string;

  /**
   * 签发日期
   */
  issueDate: string;

  /**
   * 到期日期
   */
  expireDate: string;

  /**
   * 到期提醒是否已发 0否 1是
   */
  remindFlag: number;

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

export interface AnchorCertForm extends BaseEntity {
  /**
   * 证照ID
   */
  certId?: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 证照类型(身份证/行业资质/平台认证)
   */
  certType?: string;

  /**
   * 证照编号
   */
  certNo?: string;

  /**
   * 签发日期
   */
  issueDate?: string;

  /**
   * 到期日期
   */
  expireDate?: string;

  /**
   * 到期提醒是否已发 0否 1是
   */
  remindFlag?: number;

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

export interface AnchorCertQuery extends PageQuery {

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 证照类型(身份证/行业资质/平台认证)
   */
  certType?: string;

  /**
   * 证照编号
   */
  certNo?: string;

  /**
   * 签发日期
   */
  issueDate?: string;

  /**
   * 到期日期
   */
  expireDate?: string;

  /**
   * 到期提醒是否已发 0否 1是
   */
  remindFlag?: number;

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
