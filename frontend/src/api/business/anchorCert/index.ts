import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { AnchorCertVO, AnchorCertForm, AnchorCertQuery } from '@/api/business/anchorCert/types';

/**
 * 查询主播资质证照列表
 * @param query
 * @returns {*}
 */

export const listAnchorCert = (query?: AnchorCertQuery): AxiosPromise<AnchorCertVO[]> => {
  return request({
    url: '/business/anchorCert/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询主播资质证照详细
 * @param certId
 */
export const getAnchorCert = (certId: string | number): AxiosPromise<AnchorCertVO> => {
  return request({
    url: '/business/anchorCert/' + certId,
    method: 'get'
  });
};

/**
 * 新增主播资质证照
 * @param data
 */
export const addAnchorCert = (data: AnchorCertForm) => {
  return request({
    url: '/business/anchorCert',
    method: 'post',
    data: data
  });
};

/**
 * 修改主播资质证照
 * @param data
 */
export const updateAnchorCert = (data: AnchorCertForm) => {
  return request({
    url: '/business/anchorCert',
    method: 'put',
    data: data
  });
};

/**
 * 删除主播资质证照
 * @param certId
 */
export const delAnchorCert = (certId: string | number | Array<string | number>) => {
  return request({
    url: '/business/anchorCert/' + certId,
    method: 'delete'
  });
};
