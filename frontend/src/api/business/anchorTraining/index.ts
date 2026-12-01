import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { AnchorTrainingVO, AnchorTrainingForm, AnchorTrainingQuery } from '@/api/business/anchorTraining/types';

/**
 * 查询主播培训考核记录列表
 * @param query
 * @returns {*}
 */

export const listAnchorTraining = (query?: AnchorTrainingQuery): AxiosPromise<AnchorTrainingVO[]> => {
  return request({
    url: '/business/anchorTraining/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询主播培训考核记录详细
 * @param trainingId
 */
export const getAnchorTraining = (trainingId: string | number): AxiosPromise<AnchorTrainingVO> => {
  return request({
    url: '/business/anchorTraining/' + trainingId,
    method: 'get'
  });
};

/**
 * 新增主播培训考核记录
 * @param data
 */
export const addAnchorTraining = (data: AnchorTrainingForm) => {
  return request({
    url: '/business/anchorTraining',
    method: 'post',
    data: data
  });
};

/**
 * 修改主播培训考核记录
 * @param data
 */
export const updateAnchorTraining = (data: AnchorTrainingForm) => {
  return request({
    url: '/business/anchorTraining',
    method: 'put',
    data: data
  });
};

/**
 * 删除主播培训考核记录
 * @param trainingId
 */
export const delAnchorTraining = (trainingId: string | number | Array<string | number>) => {
  return request({
    url: '/business/anchorTraining/' + trainingId,
    method: 'delete'
  });
};
