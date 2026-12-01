import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { VariantMapVO, VariantMapForm, VariantMapQuery } from '@/api/business/variantMap/types';

/**
 * 查询变体映射列表
 * @param query
 * @returns {*}
 */

export const listVariantMap = (query?: VariantMapQuery): AxiosPromise<VariantMapVO[]> => {
  return request({
    url: '/business/variantMap/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询变体映射详细
 * @param mapId
 */
export const getVariantMap = (mapId: string | number): AxiosPromise<VariantMapVO> => {
  return request({
    url: '/business/variantMap/' + mapId,
    method: 'get'
  });
};

/**
 * 新增变体映射
 * @param data
 */
export const addVariantMap = (data: VariantMapForm) => {
  return request({
    url: '/business/variantMap',
    method: 'post',
    data: data
  });
};

/**
 * 修改变体映射
 * @param data
 */
export const updateVariantMap = (data: VariantMapForm) => {
  return request({
    url: '/business/variantMap',
    method: 'put',
    data: data
  });
};

/**
 * 删除变体映射
 * @param mapId
 */
export const delVariantMap = (mapId: string | number | Array<string | number>) => {
  return request({
    url: '/business/variantMap/' + mapId,
    method: 'delete'
  });
};
