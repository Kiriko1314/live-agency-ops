export interface ClientVO {
  /**
   * 客户ID
   */
  clientId: string | number;

  /**
   * 客户/品牌方名称
   */
  clientName: string;

  /**
   * 联系人
   */
  contact: string;

  /**
   * 联系电话
   */
  phone: string;

  /**
   * 客户等级(普通/重点/战略)
   */
  level: string;

  /**
   * 信用状态(良好/待核实/风险)
   */
  creditStatus: string;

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

export interface ClientForm extends BaseEntity {
  /**
   * 客户ID
   */
  clientId?: string | number;

  /**
   * 客户/品牌方名称
   */
  clientName?: string;

  /**
   * 联系人
   */
  contact?: string;

  /**
   * 联系电话
   */
  phone?: string;

  /**
   * 客户等级(普通/重点/战略)
   */
  level?: string;

  /**
   * 信用状态(良好/待核实/风险)
   */
  creditStatus?: string;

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

export interface ClientQuery extends PageQuery {

  /**
   * 客户/品牌方名称
   */
  clientName?: string;

  /**
   * 联系人
   */
  contact?: string;

  /**
   * 联系电话
   */
  phone?: string;

  /**
   * 客户等级(普通/重点/战略)
   */
  level?: string;

  /**
   * 信用状态(良好/待核实/风险)
   */
  creditStatus?: string;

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
