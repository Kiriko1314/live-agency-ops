import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { SessionVO, SessionForm, SessionQuery } from '@/api/business/session/types';

/**
 * 查询直播场次档案列表
 * @param query
 * @returns {*}
 */

export const listSession = (query?: SessionQuery): AxiosPromise<SessionVO[]> => {
  return request({
    url: '/business/session/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询直播场次档案详细
 * @param sessionId
 */
export const getSession = (sessionId: string | number): AxiosPromise<SessionVO> => {
  return request({
    url: '/business/session/' + sessionId,
    method: 'get'
  });
};

/**
 * 新增直播场次档案
 * @param data
 */
export const addSession = (data: SessionForm) => {
  return request({
    url: '/business/session',
    method: 'post',
    data: data
  });
};

/**
 * 修改直播场次档案
 * @param data
 */
export const updateSession = (data: SessionForm) => {
  return request({
    url: '/business/session',
    method: 'put',
    data: data
  });
};

/**
 * 删除直播场次档案
 * @param sessionId
 */
export const delSession = (sessionId: string | number | Array<string | number>) => {
  return request({
    url: '/business/session/' + sessionId,
    method: 'delete'
  });
};
