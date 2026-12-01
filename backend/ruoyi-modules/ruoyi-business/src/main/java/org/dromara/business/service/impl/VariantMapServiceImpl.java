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
import org.dromara.business.domain.bo.VariantMapBo;
import org.dromara.business.domain.vo.VariantMapVo;
import org.dromara.business.domain.VariantMap;
import org.dromara.business.mapper.VariantMapMapper;
import org.dromara.business.service.IVariantMapService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 变体映射Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class VariantMapServiceImpl implements IVariantMapService {

    private final VariantMapMapper baseMapper;

    /**
     * 查询变体映射
     *
     * @param mapId 主键
     * @return 变体映射
     */
    @Override
    public VariantMapVo queryById(Long mapId){
        return baseMapper.selectVoById(mapId);
    }

    /**
     * 分页查询变体映射列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 变体映射分页列表
     */
    @Override
    public TableDataInfo<VariantMapVo> queryPageList(VariantMapBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<VariantMap> lqw = buildQueryWrapper(bo);
        Page<VariantMapVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的变体映射列表
     *
     * @param bo 查询条件
     * @return 变体映射列表
     */
    @Override
    public List<VariantMapVo> queryList(VariantMapBo bo) {
        LambdaQueryWrapper<VariantMap> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<VariantMap> buildQueryWrapper(VariantMapBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<VariantMap> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(VariantMap::getMapId);
        lqw.eq(StringUtils.isNotBlank(bo.getVariantForm()), VariantMap::getVariantForm, bo.getVariantForm());
        lqw.eq(StringUtils.isNotBlank(bo.getStandardForm()), VariantMap::getStandardForm, bo.getStandardForm());
        lqw.eq(StringUtils.isNotBlank(bo.getKind()), VariantMap::getKind, bo.getKind());
        lqw.eq(bo.getCreatedAt() != null, VariantMap::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, VariantMap::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, VariantMap::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增变体映射
     *
     * @param bo 变体映射
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(VariantMapBo bo) {
        VariantMap add = MapstructUtils.convert(bo, VariantMap.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setMapId(add.getMapId());
        }
        return flag;
    }

    /**
     * 修改变体映射
     *
     * @param bo 变体映射
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(VariantMapBo bo) {
        VariantMap update = MapstructUtils.convert(bo, VariantMap.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(VariantMap entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除变体映射信息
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
