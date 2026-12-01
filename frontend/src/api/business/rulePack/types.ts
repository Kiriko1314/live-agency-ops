export interface RulePackVO {
  /**
   * 规则包ID
   */
  packId: string | number;

  /**
   * 规则包名称
   */
  packName: string;

  /**
   * 适用内容类型(文案/话术/通用)
   */
  contentType: string;

  /**
   * 启用 0停用 1启用
   */
  enabled: number;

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

export interface RulePackForm extends BaseEntity {
  /**
   * 规则包ID
   */
  packId?: string | number;

  /**
   * 规则包名称
   */
  packName?: string;

  /**
   * 适用内容类型(文案/话术/通用)
   */
  contentType?: string;

  /**
   * 启用 0停用 1启用
   */
  enabled?: number;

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

export interface RulePackQuery extends PageQuery {

  /**
   * 规则包名称
   */
  packName?: string;

  /**
   * 适用内容类型(文案/话术/通用)
   */
  contentType?: string;

  /**
   * 启用 0停用 1启用
   */
  enabled?: number;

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
