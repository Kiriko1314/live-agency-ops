package org.dromara.business.service.impl;

import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.dromara.business.domain.bo.ClientBo;
import org.dromara.business.domain.vo.ClientVo;
import org.dromara.business.domain.Client;
import org.dromara.business.mapper.ClientMapper;
import org.dromara.business.service.IClientService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 客户/品牌方主数据Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ClientServiceImpl implements IClientService {

    private final ClientMapper baseMapper;

    /**
     * 查询客户/品牌方主数据
     *
     * @param clientId 主键
     * @return 客户/品牌方主数据
     */
    @Override
    public ClientVo queryById(Long clientId){
        return baseMapper.selectVoById(clientId);
    }

    /**
     * 分页查询客户/品牌方主数据列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 客户/品牌方主数据分页列表
     */
    @Override
    public TableDataInfo<ClientVo> queryPageList(ClientBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Client> lqw = buildQueryWrapper(bo);
        Page<ClientVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的客户/品牌方主数据列表
     *
     * @param bo 查询条件
     * @return 客户/品牌方主数据列表
     */
    @Override
    public List<ClientVo> queryList(ClientBo bo) {
        LambdaQueryWrapper<Client> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Client> buildQueryWrapper(ClientBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Client> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Client::getClientId);
        lqw.like(StringUtils.isNotBlank(bo.getClientName()), Client::getClientName, bo.getClientName());
        lqw.eq(StringUtils.isNotBlank(bo.getContact()), Client::getContact, bo.getContact());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), Client::getPhone, bo.getPhone());
        lqw.eq(StringUtils.isNotBlank(bo.getLevel()), Client::getLevel, bo.getLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getCreditStatus()), Client::getCreditStatus, bo.getCreditStatus());
        lqw.eq(bo.getCreatedAt() != null, Client::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Client::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Client::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增客户/品牌方主数据
     *
     * @param bo 客户/品牌方主数据
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(ClientBo bo) {
        Client add = MapstructUtils.convert(bo, Client.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setClientId(add.getClientId());
        }
        return flag;
    }

    /**
     * 修改客户/品牌方主数据
     *
     * @param bo 客户/品牌方主数据
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(ClientBo bo) {
        Client update = MapstructUtils.convert(bo, Client.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Client entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除客户/品牌方主数据信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
