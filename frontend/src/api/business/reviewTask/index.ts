import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ReviewTaskVO, ReviewTaskForm, ReviewTaskQuery } from '@/api/business/reviewTask/types';

/**
 * 查询审查任务列表
 * @param query
 * @returns {*}
 */

export const listReviewTask = (query?: ReviewTaskQuery): AxiosPromise<ReviewTaskVO[]> => {
  return request({
    url: '/business/reviewTask/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询审查任务详细
 * @param taskId
 */
export const getReviewTask = (taskId: string | number): AxiosPromise<ReviewTaskVO> => {
  return request({
    url: '/business/reviewTask/' + taskId,
    method: 'get'
  });
};

/**
 * 新增审查任务
 * @param data
 */
export const addReviewTask = (data: ReviewTaskForm) => {
  return request({
    url: '/business/reviewTask',
    method: 'post',
    data: data
  });
};

/**
 * 修改审查任务
 * @param data
 */
export const updateReviewTask = (data: ReviewTaskForm) => {
  return request({
    url: '/business/reviewTask',
    method: 'put',
    data: data
  });
};

/**
 * 删除审查任务
 * @param taskId
 */
export const delReviewTask = (taskId: string | number | Array<string | number>) => {
  return request({
    url: '/business/reviewTask/' + taskId,
    method: 'delete'
  });
};
