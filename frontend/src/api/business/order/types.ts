export interface OrderVO {
  /**
   * 商单ID
   */
  orderId: string | number;

  /**
   * 商单编号
   */
  orderNo: string;

  /**
   * 客户ID(→t_client)
   */
  clientId: string | number;

  /**
   * 商单品类
   */
  category: string;

  /**
   * 商单金额
   */
  amount: number;

  /**
   * 期望档期起
   */
  expectStart: string;

  /**
   * 评审状态(待评审/预检中/待排期/已驳回/已排期)
   */
  status: string;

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

export interface OrderForm extends BaseEntity {
  /**
   * 商单ID
   */
  orderId?: string | number;

  /**
   * 商单编号
   */
  orderNo?: string;

  /**
   * 客户ID(→t_client)
   */
  clientId?: string | number;

  /**
   * 商单品类
   */
  category?: string;

  /**
   * 商单金额
   */
  amount?: number;

  /**
   * 期望档期起
   */
  expectStart?: string;

  /**
   * 评审状态(待评审/预检中/待排期/已驳回/已排期)
   */
  status?: string;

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

export interface OrderQuery extends PageQuery {

  /**
   * 商单编号
   */
  orderNo?: string;

  /**
   * 客户ID(→t_client)
   */
  clientId?: string | number;

  /**
   * 商单品类
   */
  category?: string;

  /**
   * 商单金额
   */
  amount?: number;

  /**
   * 期望档期起
   */
  expectStart?: string;

  /**
   * 评审状态(待评审/预检中/待排期/已驳回/已排期)
   */
  status?: string;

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
