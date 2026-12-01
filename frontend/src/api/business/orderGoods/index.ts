import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { OrderGoodsVO, OrderGoodsForm, OrderGoodsQuery } from '@/api/business/orderGoods/types';

/**
 * 查询商单商品列表
 * @param query
 * @returns {*}
 */

export const listOrderGoods = (query?: OrderGoodsQuery): AxiosPromise<OrderGoodsVO[]> => {
  return request({
    url: '/business/orderGoods/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询商单商品详细
 * @param goodsId
 */
export const getOrderGoods = (goodsId: string | number): AxiosPromise<OrderGoodsVO> => {
  return request({
    url: '/business/orderGoods/' + goodsId,
    method: 'get'
  });
};

/**
 * 新增商单商品
 * @param data
 */
export const addOrderGoods = (data: OrderGoodsForm) => {
  return request({
    url: '/business/orderGoods',
    method: 'post',
    data: data
  });
};

/**
 * 修改商单商品
 * @param data
 */
export const updateOrderGoods = (data: OrderGoodsForm) => {
  return request({
    url: '/business/orderGoods',
    method: 'put',
    data: data
  });
};

/**
 * 删除商单商品
 * @param goodsId
 */
export const delOrderGoods = (goodsId: string | number | Array<string | number>) => {
  return request({
    url: '/business/orderGoods/' + goodsId,
    method: 'delete'
  });
};
