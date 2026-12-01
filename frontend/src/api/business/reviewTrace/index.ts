import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ReviewTraceVO, ReviewTraceForm, ReviewTraceQuery } from '@/api/business/reviewTrace/types';

/**
 * 查询审查留痕(追加型)列表
 * @param query
 * @returns {*}
 */

export const listReviewTrace = (query?: ReviewTraceQuery): AxiosPromise<ReviewTraceVO[]> => {
  return request({
    url: '/business/reviewTrace/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询审查留痕(追加型)详细
 * @param traceId
 */
export const getReviewTrace = (traceId: string | number): AxiosPromise<ReviewTraceVO> => {
  return request({
    url: '/business/reviewTrace/' + traceId,
    method: 'get'
  });
};

/**
 * 新增审查留痕(追加型)
 * @param data
 */
export const addReviewTrace = (data: ReviewTraceForm) => {
  return request({
    url: '/business/reviewTrace',
    method: 'post',
    data: data
  });
};

/**
 * 修改审查留痕(追加型)
 * @param data
 */
export const updateReviewTrace = (data: ReviewTraceForm) => {
  return request({
    url: '/business/reviewTrace',
    method: 'put',
    data: data
  });
};

/**
 * 删除审查留痕(追加型)
 * @param traceId
 */
export const delReviewTrace = (traceId: string | number | Array<string | number>) => {
  return request({
    url: '/business/reviewTrace/' + traceId,
    method: 'delete'
  });
};
