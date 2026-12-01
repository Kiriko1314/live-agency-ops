import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ClientVO, ClientForm, ClientQuery } from '@/api/business/client/types';

/**
 * 查询客户/品牌方主数据列表
 * @param query
 * @returns {*}
 */

export const listClient = (query?: ClientQuery): AxiosPromise<ClientVO[]> => {
  return request({
    url: '/business/client/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询客户/品牌方主数据详细
 * @param clientId
 */
export const getClient = (clientId: string | number): AxiosPromise<ClientVO> => {
  return request({
    url: '/business/client/' + clientId,
    method: 'get'
  });
};

/**
 * 新增客户/品牌方主数据
 * @param data
 */
export const addClient = (data: ClientForm) => {
  return request({
    url: '/business/client',
    method: 'post',
    data: data
  });
};

/**
 * 修改客户/品牌方主数据
 * @param data
 */
export const updateClient = (data: ClientForm) => {
  return request({
    url: '/business/client',
    method: 'put',
    data: data
  });
};

/**
 * 删除客户/品牌方主数据
 * @param clientId
 */
export const delClient = (clientId: string | number | Array<string | number>) => {
  return request({
    url: '/business/client/' + clientId,
    method: 'delete'
  });
};
