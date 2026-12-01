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
import org.dromara.business.domain.bo.GoodsPrecheckBo;
import org.dromara.business.domain.vo.GoodsPrecheckVo;
import org.dromara.business.domain.GoodsPrecheck;
import org.dromara.business.mapper.GoodsPrecheckMapper;
import org.dromara.business.service.IGoodsPrecheckService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 商品合规预检记录Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class GoodsPrecheckServiceImpl implements IGoodsPrecheckService {

    private final GoodsPrecheckMapper baseMapper;

    /**
     * 查询商品合规预检记录
     *
     * @param precheckId 主键
     * @return 商品合规预检记录
     */
    @Override
    public GoodsPrecheckVo queryById(Long precheckId){
        return baseMapper.selectVoById(precheckId);
    }

    /**
     * 分页查询商品合规预检记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 商品合规预检记录分页列表
     */
    @Override
    public TableDataInfo<GoodsPrecheckVo> queryPageList(GoodsPrecheckBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GoodsPrecheck> lqw = buildQueryWrapper(bo);
        Page<GoodsPrecheckVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的商品合规预检记录列表
     *
     * @param bo 查询条件
     * @return 商品合规预检记录列表
     */
    @Override
    public List<GoodsPrecheckVo> queryList(GoodsPrecheckBo bo) {
        LambdaQueryWrapper<GoodsPrecheck> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<GoodsPrecheck> buildQueryWrapper(GoodsPrecheckBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GoodsPrecheck> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(GoodsPrecheck::getPrecheckId);
        lqw.eq(bo.getGoodsId() != null, GoodsPrecheck::getGoodsId, bo.getGoodsId());
        lqw.eq(StringUtils.isNotBlank(bo.getResult()), GoodsPrecheck::getResult, bo.getResult());
        lqw.eq(StringUtils.isNotBlank(bo.getBlocker()), GoodsPrecheck::getBlocker, bo.getBlocker());
        lqw.eq(bo.getCheckerId() != null, GoodsPrecheck::getCheckerId, bo.getCheckerId());
        lqw.eq(bo.getCheckedAt() != null, GoodsPrecheck::getCheckedAt, bo.getCheckedAt());
        lqw.eq(bo.getCreatedAt() != null, GoodsPrecheck::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, GoodsPrecheck::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, GoodsPrecheck::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增商品合规预检记录
     *
     * @param bo 商品合规预检记录
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(GoodsPrecheckBo bo) {
        GoodsPrecheck add = MapstructUtils.convert(bo, GoodsPrecheck.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setPrecheckId(add.getPrecheckId());
        }
        return flag;
    }

    /**
     * 修改商品合规预检记录
     *
     * @param bo 商品合规预检记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(GoodsPrecheckBo bo) {
        GoodsPrecheck update = MapstructUtils.convert(bo, GoodsPrecheck.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(GoodsPrecheck entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除商品合规预检记录信息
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
