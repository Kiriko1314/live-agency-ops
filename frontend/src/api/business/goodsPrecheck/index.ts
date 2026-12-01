import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { GoodsPrecheckVO, GoodsPrecheckForm, GoodsPrecheckQuery } from '@/api/business/goodsPrecheck/types';

/**
 * 查询商品合规预检记录列表
 * @param query
 * @returns {*}
 */

export const listGoodsPrecheck = (query?: GoodsPrecheckQuery): AxiosPromise<GoodsPrecheckVO[]> => {
  return request({
    url: '/business/goodsPrecheck/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询商品合规预检记录详细
 * @param precheckId
 */
export const getGoodsPrecheck = (precheckId: string | number): AxiosPromise<GoodsPrecheckVO> => {
  return request({
    url: '/business/goodsPrecheck/' + precheckId,
    method: 'get'
  });
};

/**
 * 新增商品合规预检记录
 * @param data
 */
export const addGoodsPrecheck = (data: GoodsPrecheckForm) => {
  return request({
    url: '/business/goodsPrecheck',
    method: 'post',
    data: data
  });
};

/**
 * 修改商品合规预检记录
 * @param data
 */
export const updateGoodsPrecheck = (data: GoodsPrecheckForm) => {
  return request({
    url: '/business/goodsPrecheck',
    method: 'put',
    data: data
  });
};

/**
 * 删除商品合规预检记录
 * @param precheckId
 */
export const delGoodsPrecheck = (precheckId: string | number | Array<string | number>) => {
  return request({
    url: '/business/goodsPrecheck/' + precheckId,
    method: 'delete'
  });
};
