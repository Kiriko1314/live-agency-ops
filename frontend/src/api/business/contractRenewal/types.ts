export interface ContractRenewalVO {
  /**
   * 变更记录ID
   */
  renewalId: string | number;

  /**
   * 合同ID(→t_contract)
   */
  contractId: string | number;

  /**
   * 变更类型(续约/变更/终止)
   */
  changeType: string;

  /**
   * 变更前佣金比例(%)
   */
  beforeRate: number;

  /**
   * 变更后佣金比例(%)
   */
  afterRate: number;

  /**
   * 生效日期
   */
  effectiveDate: string;

  /**
   * 操作人(→t_user)
   */
  operatorId: string | number;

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

export interface ContractRenewalForm extends BaseEntity {
  /**
   * 变更记录ID
   */
  renewalId?: string | number;

  /**
   * 合同ID(→t_contract)
   */
  contractId?: string | number;

  /**
   * 变更类型(续约/变更/终止)
   */
  changeType?: string;

  /**
   * 变更前佣金比例(%)
   */
  beforeRate?: number;

  /**
   * 变更后佣金比例(%)
   */
  afterRate?: number;

  /**
   * 生效日期
   */
  effectiveDate?: string;
  newEndDate?: string;

  /**
   * 操作人(→t_user)
   */
  operatorId?: string | number;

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

export interface ContractRenewalQuery extends PageQuery {

  /**
   * 合同ID(→t_contract)
   */
  contractId?: string | number;

  /**
   * 变更类型(续约/变更/终止)
   */
  changeType?: string;

  /**
   * 变更前佣金比例(%)
   */
  beforeRate?: number;

  /**
   * 变更后佣金比例(%)
   */
  afterRate?: number;

  /**
   * 生效日期
   */
  effectiveDate?: string;
  newEndDate?: string;

  /**
   * 操作人(→t_user)
   */
  operatorId?: string | number;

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
