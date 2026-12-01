export interface OrderGoodsVO {
  /**
   * 商单商品ID
   */
  goodsId: string | number;

  /**
   * 商单ID(→t_order)
   */
  orderId: string | number;

  /**
   * 商品名称
   */
  goodsName: string;

  /**
   * 商品类目
   */
  category: string;

  /**
   * 预检状态(待预检/通过/不通过)
   */
  precheckStatus: string;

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

export interface OrderGoodsForm extends BaseEntity {
  /**
   * 商单商品ID
   */
  goodsId?: string | number;

  /**
   * 商单ID(→t_order)
   */
  orderId?: string | number;

  /**
   * 商品名称
   */
  goodsName?: string;

  /**
   * 商品类目
   */
  category?: string;

  /**
   * 预检状态(待预检/通过/不通过)
   */
  precheckStatus?: string;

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

export interface OrderGoodsQuery extends PageQuery {

  /**
   * 商单ID(→t_order)
   */
  orderId?: string | number;

  /**
   * 商品名称
   */
  goodsName?: string;

  /**
   * 商品类目
   */
  category?: string;

  /**
   * 预检状态(待预检/通过/不通过)
   */
  precheckStatus?: string;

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
