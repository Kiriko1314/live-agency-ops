import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { OrderVO, OrderForm, OrderQuery } from '@/api/business/order/types';

/**
 * 查询商单列表
 * @param query
 * @returns {*}
 */

export const listOrder = (query?: OrderQuery): AxiosPromise<OrderVO[]> => {
  return request({
    url: '/business/order/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询商单详细
 * @param orderId
 */
export const getOrder = (orderId: string | number): AxiosPromise<OrderVO> => {
  return request({
    url: '/business/order/' + orderId,
    method: 'get'
  });
};

/**
 * 新增商单
 * @param data
 */
export const addOrder = (data: OrderForm) => {
  return request({
    url: '/business/order',
    method: 'post',
    data: data
  });
};

/**
 * 修改商单
 * @param data
 */
export const updateOrder = (data: OrderForm) => {
  return request({
    url: '/business/order',
    method: 'put',
    data: data
  });
};

/**
 * 删除商单
 * @param orderId
 */
export const delOrder = (orderId: string | number | Array<string | number>) => {
  return request({
    url: '/business/order/' + orderId,
    method: 'delete'
  });
};
