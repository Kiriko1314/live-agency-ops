export interface GoodsPrecheckVO {
  /**
   * 预检记录ID
   */
  precheckId: string | number;

  /**
   * 商单商品ID(→t_order_goods)
   */
  goodsId: string | number;

  /**
   * 预检结果(通过/不通过)
   */
  result: string;

  /**
   * 不通过原因/禁排理由
   */
  blocker: string;

  /**
   * 预检人(→t_user)
   */
  checkerId: string | number;

  /**
   * 预检时间
   */
  checkedAt: string;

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

export interface GoodsPrecheckForm extends BaseEntity {
  /**
   * 预检记录ID
   */
  precheckId?: string | number;

  /**
   * 商单商品ID(→t_order_goods)
   */
  goodsId?: string | number;

  /**
   * 预检结果(通过/不通过)
   */
  result?: string;

  /**
   * 不通过原因/禁排理由
   */
  blocker?: string;

  /**
   * 预检人(→t_user)
   */
  checkerId?: string | number;

  /**
   * 预检时间
   */
  checkedAt?: string;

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

export interface GoodsPrecheckQuery extends PageQuery {

  /**
   * 商单商品ID(→t_order_goods)
   */
  goodsId?: string | number;

  /**
   * 预检结果(通过/不通过)
   */
  result?: string;

  /**
   * 不通过原因/禁排理由
   */
  blocker?: string;

  /**
   * 预检人(→t_user)
   */
  checkerId?: string | number;

  /**
   * 预检时间
   */
  checkedAt?: string;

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
