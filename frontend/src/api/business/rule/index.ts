import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { RuleVO, RuleForm, RuleQuery } from '@/api/business/rule/types';

/**
 * 查询规则列表
 * @param query
 * @returns {*}
 */

export const listRule = (query?: RuleQuery): AxiosPromise<RuleVO[]> => {
  return request({
    url: '/business/rule/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询规则详细
 * @param ruleId
 */
export const getRule = (ruleId: string | number): AxiosPromise<RuleVO> => {
  return request({
    url: '/business/rule/' + ruleId,
    method: 'get'
  });
};

/**
 * 新增规则
 * @param data
 */
export const addRule = (data: RuleForm) => {
  return request({
    url: '/business/rule',
    method: 'post',
    data: data
  });
};

/**
 * 修改规则
 * @param data
 */
export const updateRule = (data: RuleForm) => {
  return request({
    url: '/business/rule',
    method: 'put',
    data: data
  });
};

/**
 * 删除规则
 * @param ruleId
 */
export const delRule = (ruleId: string | number | Array<string | number>) => {
  return request({
    url: '/business/rule/' + ruleId,
    method: 'delete'
  });
};
