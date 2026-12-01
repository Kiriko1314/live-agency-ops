export interface VariantMapVO {
  /**
   * 映射ID
   */
  mapId: string | number;

  /**
   * 变体形式(谐音/拼音/拆字/emoji写法)
   */
  variantForm: string;

  /**
   * 还原标准形式
   */
  standardForm: string;

  /**
   * 种类(谐音/拼音/拆字/emoji)
   */
  kind: string;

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

export interface VariantMapForm extends BaseEntity {
  /**
   * 映射ID
   */
  mapId?: string | number;

  /**
   * 变体形式(谐音/拼音/拆字/emoji写法)
   */
  variantForm?: string;

  /**
   * 还原标准形式
   */
  standardForm?: string;

  /**
   * 种类(谐音/拼音/拆字/emoji)
   */
  kind?: string;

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

export interface VariantMapQuery extends PageQuery {

  /**
   * 变体形式(谐音/拼音/拆字/emoji写法)
   */
  variantForm?: string;

  /**
   * 还原标准形式
   */
  standardForm?: string;

  /**
   * 种类(谐音/拼音/拆字/emoji)
   */
  kind?: string;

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
