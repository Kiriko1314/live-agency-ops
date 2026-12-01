import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ProfileVO, ProfileForm, ProfileQuery } from '@/api/business/profile/types';

/**
 * 查询主播合规画像(派生,由t_score_detail汇总)列表
 * @param query
 * @returns {*}
 */

export const listProfile = (query?: ProfileQuery): AxiosPromise<ProfileVO[]> => {
  return request({
    url: '/business/profile/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询主播合规画像(派生,由t_score_detail汇总)详细
 * @param anchorId
 */
export const getProfile = (anchorId: string | number): AxiosPromise<ProfileVO> => {
  return request({
    url: '/business/profile/' + anchorId,
    method: 'get'
  });
};

/**
 * 新增主播合规画像(派生,由t_score_detail汇总)
 * @param data
 */
export const addProfile = (data: ProfileForm) => {
  return request({
    url: '/business/profile',
    method: 'post',
    data: data
  });
};

/**
 * 修改主播合规画像(派生,由t_score_detail汇总)
 * @param data
 */
export const updateProfile = (data: ProfileForm) => {
  return request({
    url: '/business/profile',
    method: 'put',
    data: data
  });
};

/**
 * 删除主播合规画像(派生,由t_score_detail汇总)
 * @param anchorId
 */
export const delProfile = (anchorId: string | number | Array<string | number>) => {
  return request({
    url: '/business/profile/' + anchorId,
    method: 'delete'
  });
};
