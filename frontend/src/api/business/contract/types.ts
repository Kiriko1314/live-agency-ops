export interface ContractVO {
  /**
   * 合同ID
   */
  contractId: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId: string | number;

  /**
   * 合同编号
   */
  contractNo: string;

  /**
   * 合同开始日期
   */
  startDate: string;

  /**
   * 合同结束日期
   */
  endDate: string;

  /**
   * 佣金比例(%)
   */
  commissionRate: number;

  /**
   * 状态(生效中/已到期/已终止)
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

export interface ContractForm extends BaseEntity {
  /**
   * 合同ID
   */
  contractId?: string | number;

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 合同编号
   */
  contractNo?: string;

  /**
   * 合同开始日期
   */
  startDate?: string;

  /**
   * 合同结束日期
   */
  endDate?: string;

  /**
   * 佣金比例(%)
   */
  commissionRate?: number;

  /**
   * 状态(生效中/已到期/已终止)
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

export interface ContractQuery extends PageQuery {

  /**
   * 主播ID(→t_anchor)
   */
  anchorId?: string | number;

  /**
   * 合同编号
   */
  contractNo?: string;

  /**
   * 合同开始日期
   */
  startDate?: string;

  /**
   * 合同结束日期
   */
  endDate?: string;

  /**
   * 佣金比例(%)
   */
  commissionRate?: number;

  /**
   * 状态(生效中/已到期/已终止)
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
