import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ContractRenewalVO, ContractRenewalForm, ContractRenewalQuery } from '@/api/business/contractRenewal/types';

/**
 * 查询合同变更/续约记录列表
 * @param query
 * @returns {*}
 */

export const listContractRenewal = (query?: ContractRenewalQuery): AxiosPromise<ContractRenewalVO[]> => {
  return request({
    url: '/business/contractRenewal/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询合同变更/续约记录详细
 * @param renewalId
 */
export const getContractRenewal = (renewalId: string | number): AxiosPromise<ContractRenewalVO> => {
  return request({
    url: '/business/contractRenewal/' + renewalId,
    method: 'get'
  });
};

/**
 * 新增合同变更/续约记录
 * @param data
 */
export const addContractRenewal = (data: ContractRenewalForm) => {
  return request({
    url: '/business/contractRenewal',
    method: 'post',
    data: data
  });
};

/**
 * 修改合同变更/续约记录
 * @param data
 */
export const updateContractRenewal = (data: ContractRenewalForm) => {
  return request({
    url: '/business/contractRenewal',
    method: 'put',
    data: data
  });
};

/**
 * 删除合同变更/续约记录
 * @param renewalId
 */
export const delContractRenewal = (renewalId: string | number | Array<string | number>) => {
  return request({
    url: '/business/contractRenewal/' + renewalId,
    method: 'delete'
  });
};
