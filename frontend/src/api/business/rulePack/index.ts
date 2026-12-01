import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { RulePackVO, RulePackForm, RulePackQuery } from '@/api/business/rulePack/types';

/**
 * 查询规则包列表
 * @param query
 * @returns {*}
 */

export const listRulePack = (query?: RulePackQuery): AxiosPromise<RulePackVO[]> => {
  return request({
    url: '/business/rulePack/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询规则包详细
 * @param packId
 */
export const getRulePack = (packId: string | number): AxiosPromise<RulePackVO> => {
  return request({
    url: '/business/rulePack/' + packId,
    method: 'get'
  });
};

/**
 * 新增规则包
 * @param data
 */
export const addRulePack = (data: RulePackForm) => {
  return request({
    url: '/business/rulePack',
    method: 'post',
    data: data
  });
};

/**
 * 修改规则包
 * @param data
 */
export const updateRulePack = (data: RulePackForm) => {
  return request({
    url: '/business/rulePack',
    method: 'put',
    data: data
  });
};

/**
 * 删除规则包
 * @param packId
 */
export const delRulePack = (packId: string | number | Array<string | number>) => {
  return request({
    url: '/business/rulePack/' + packId,
    method: 'delete'
  });
};
