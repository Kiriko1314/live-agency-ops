import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ScoreDetailVO, ScoreDetailForm, ScoreDetailQuery } from '@/api/business/scoreDetail/types';

/**
 * 查询画像评分明细(追加型)列表
 * @param query
 * @returns {*}
 */

export const listScoreDetail = (query?: ScoreDetailQuery): AxiosPromise<ScoreDetailVO[]> => {
  return request({
    url: '/business/scoreDetail/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询画像评分明细(追加型)详细
 * @param detailId
 */
export const getScoreDetail = (detailId: string | number): AxiosPromise<ScoreDetailVO> => {
  return request({
    url: '/business/scoreDetail/' + detailId,
    method: 'get'
  });
};

/**
 * 新增画像评分明细(追加型)
 * @param data
 */
export const addScoreDetail = (data: ScoreDetailForm) => {
  return request({
    url: '/business/scoreDetail',
    method: 'post',
    data: data
  });
};

/**
 * 修改画像评分明细(追加型)
 * @param data
 */
export const updateScoreDetail = (data: ScoreDetailForm) => {
  return request({
    url: '/business/scoreDetail',
    method: 'put',
    data: data
  });
};

/**
 * 删除画像评分明细(追加型)
 * @param detailId
 */
export const delScoreDetail = (detailId: string | number | Array<string | number>) => {
  return request({
    url: '/business/scoreDetail/' + detailId,
    method: 'delete'
  });
};
