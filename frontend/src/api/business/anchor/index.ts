import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { AnchorVO, AnchorForm, AnchorQuery } from '@/api/business/anchor/types';

/**
 * 查询主播档案列表
 * @param query
 * @returns {*}
 */

export const listAnchor = (query?: AnchorQuery): AxiosPromise<AnchorVO[]> => {
  return request({
    url: '/business/anchor/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询主播档案详细
 * @param anchorId
 */
export const getAnchor = (anchorId: string | number): AxiosPromise<AnchorVO> => {
  return request({
    url: '/business/anchor/' + anchorId,
    method: 'get'
  });
};

/**
 * 新增主播档案
 * @param data
 */
export const addAnchor = (data: AnchorForm) => {
  return request({
    url: '/business/anchor',
    method: 'post',
    data: data
  });
};

/**
 * 修改主播档案
 * @param data
 */
export const updateAnchor = (data: AnchorForm) => {
  return request({
    url: '/business/anchor',
    method: 'put',
    data: data
  });
};

/**
 * 删除主播档案
 * @param anchorId
 */
export const delAnchor = (anchorId: string | number | Array<string | number>) => {
  return request({
    url: '/business/anchor/' + anchorId,
    method: 'delete'
  });
};
