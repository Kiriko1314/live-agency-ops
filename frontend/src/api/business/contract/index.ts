import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ContractVO, ContractForm, ContractQuery } from '@/api/business/contract/types';

/**
 * 查询主播合同列表
 * @param query
 * @returns {*}
 */

export const listContract = (query?: ContractQuery): AxiosPromise<ContractVO[]> => {
  return request({
    url: '/business/contract/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询主播合同详细
 * @param contractId
 */
export const getContract = (contractId: string | number): AxiosPromise<ContractVO> => {
  return request({
    url: '/business/contract/' + contractId,
    method: 'get'
  });
};

/**
 * 新增主播合同
 * @param data
 */
export const addContract = (data: ContractForm) => {
  return request({
    url: '/business/contract',
    method: 'post',
    data: data
  });
};

/**
 * 修改主播合同
 * @param data
 */
export const updateContract = (data: ContractForm) => {
  return request({
    url: '/business/contract',
    method: 'put',
    data: data
  });
};

/**
 * 删除主播合同
 * @param contractId
 */
export const delContract = (contractId: string | number | Array<string | number>) => {
  return request({
    url: '/business/contract/' + contractId,
    method: 'delete'
  });
};
