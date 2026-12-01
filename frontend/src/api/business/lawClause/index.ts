import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { LawClauseVO, LawClauseForm, LawClauseQuery } from '@/api/business/lawClause/types';

/**
 * 查询法规条款库列表
 * @param query
 * @returns {*}
 */

export const listLawClause = (query?: LawClauseQuery): AxiosPromise<LawClauseVO[]> => {
  return request({
    url: '/business/lawClause/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询法规条款库详细
 * @param clauseId
 */
export const getLawClause = (clauseId: string | number): AxiosPromise<LawClauseVO> => {
  return request({
    url: '/business/lawClause/' + clauseId,
    method: 'get'
  });
};

/**
 * 新增法规条款库
 * @param data
 */
export const addLawClause = (data: LawClauseForm) => {
  return request({
    url: '/business/lawClause',
    method: 'post',
    data: data
  });
};

/**
 * 修改法规条款库
 * @param data
 */
export const updateLawClause = (data: LawClauseForm) => {
  return request({
    url: '/business/lawClause',
    method: 'put',
    data: data
  });
};

/**
 * 删除法规条款库
 * @param clauseId
 */
export const delLawClause = (clauseId: string | number | Array<string | number>) => {
  return request({
    url: '/business/lawClause/' + clauseId,
    method: 'delete'
  });
};
