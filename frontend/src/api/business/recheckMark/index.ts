import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { RecheckMarkVO, RecheckMarkForm, RecheckMarkQuery } from '@/api/business/recheckMark/types';

/**
 * 查询复核标注列表
 * @param query
 * @returns {*}
 */

export const listRecheckMark = (query?: RecheckMarkQuery): AxiosPromise<RecheckMarkVO[]> => {
  return request({
    url: '/business/recheckMark/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询复核标注详细
 * @param markId
 */
export const getRecheckMark = (markId: string | number): AxiosPromise<RecheckMarkVO> => {
  return request({
    url: '/business/recheckMark/' + markId,
    method: 'get'
  });
};

/**
 * 新增复核标注
 * @param data
 */
export const addRecheckMark = (data: RecheckMarkForm) => {
  return request({
    url: '/business/recheckMark',
    method: 'post',
    data: data
  });
};

/**
 * 修改复核标注
 * @param data
 */
export const updateRecheckMark = (data: RecheckMarkForm) => {
  return request({
    url: '/business/recheckMark',
    method: 'put',
    data: data
  });
};

/**
 * 删除复核标注
 * @param markId
 */
export const delRecheckMark = (markId: string | number | Array<string | number>) => {
  return request({
    url: '/business/recheckMark/' + markId,
    method: 'delete'
  });
};
