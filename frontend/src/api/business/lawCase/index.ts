import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { LawCaseVO, LawCaseForm, LawCaseQuery } from '@/api/business/lawCase/types';

/**
 * 查询处罚案例库列表
 * @param query
 * @returns {*}
 */

export const listLawCase = (query?: LawCaseQuery): AxiosPromise<LawCaseVO[]> => {
  return request({
    url: '/business/lawCase/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询处罚案例库详细
 * @param caseId
 */
export const getLawCase = (caseId: string | number): AxiosPromise<LawCaseVO> => {
  return request({
    url: '/business/lawCase/' + caseId,
    method: 'get'
  });
};

/**
 * 新增处罚案例库
 * @param data
 */
export const addLawCase = (data: LawCaseForm) => {
  return request({
    url: '/business/lawCase',
    method: 'post',
    data: data
  });
};

/**
 * 修改处罚案例库
 * @param data
 */
export const updateLawCase = (data: LawCaseForm) => {
  return request({
    url: '/business/lawCase',
    method: 'put',
    data: data
  });
};

/**
 * 删除处罚案例库
 * @param caseId
 */
export const delLawCase = (caseId: string | number | Array<string | number>) => {
  return request({
    url: '/business/lawCase/' + caseId,
    method: 'delete'
  });
};
