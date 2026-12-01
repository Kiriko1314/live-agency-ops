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
import org.dromara.business.domain.bo.MaterialBo;
import org.dromara.business.domain.vo.MaterialVo;
import org.dromara.business.domain.Material;
import org.dromara.business.domain.ReviewTask;
import org.dromara.business.mapper.MaterialMapper;
import org.dromara.business.mapper.ReviewTaskMapper;
import org.dromara.business.service.IMaterialService;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 内容素材Service业务层处理
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MaterialServiceImpl implements IMaterialService {

    private final MaterialMapper baseMapper;
    private final ReviewTaskMapper reviewTaskMapper;

    /**
     * 查询内容素材
     *
     * @param materialId 主键
     * @return 内容素材
     */
    @Override
    public MaterialVo queryById(Long materialId){
        return baseMapper.selectVoById(materialId);
    }

    /**
     * 分页查询内容素材列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 内容素材分页列表
     */
    @Override
    public TableDataInfo<MaterialVo> queryPageList(MaterialBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Material> lqw = buildQueryWrapper(bo);
        Page<MaterialVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的内容素材列表
     *
     * @param bo 查询条件
     * @return 内容素材列表
     */
    @Override
    public List<MaterialVo> queryList(MaterialBo bo) {
        LambdaQueryWrapper<Material> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Material> buildQueryWrapper(MaterialBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Material> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(Material::getMaterialId);
        lqw.eq(bo.getOwnerId() != null, Material::getOwnerId, bo.getOwnerId());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), Material::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getContent()), Material::getContent, bo.getContent());
        lqw.eq(bo.getSimhash() != null, Material::getSimhash, bo.getSimhash());
        lqw.eq(StringUtils.isNotBlank(bo.getReviewStatus()), Material::getReviewStatus, bo.getReviewStatus());
        lqw.eq(bo.getCreatedAt() != null, Material::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, Material::getUpdatedAt, bo.getUpdatedAt());
        lqw.eq(bo.getDeleted() != null, Material::getDeleted, bo.getDeleted());
        return lqw;
    }

    /**
     * 新增内容素材
     *
     * @param bo 内容素材
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(MaterialBo bo) {
        Material add = MapstructUtils.convert(bo, Material.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setMaterialId(add.getMaterialId());
        }
        return flag;
    }

    /**
     * 修改内容素材
     *
     * @param bo 内容素材
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(MaterialBo bo) {
        Material existing = bo.getMaterialId() == null ? null : baseMapper.selectById(bo.getMaterialId());
        if (existing != null) {
            String st = existing.getReviewStatus();
            if ("待复核".equals(st) || "审查中".equals(st) || "已归档".equals(st)) {
                throw new ServiceException("当前状态为「" + st + "」，素材已锁定，不能修改");
            }
        }
        Material update = MapstructUtils.convert(bo, Material.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Material entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除内容素材信息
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

    /**
     * 合规自检：扫描正文违禁/绝对化用语，写入 self_check_result（不改变审核状态）
     */
    @Override
    public String selfCheck(Long materialId) {
        Material m = baseMapper.selectById(materialId);
        if (m == null) {
            throw new ServiceException("素材不存在");
        }
        String content = m.getContent() == null ? "" : m.getContent();
        String[] banned = {"最", "第一", "国家级", "根治", "治疗", "百分百", "绝对", "万能"};
        List<String> hits = new ArrayList<>();
        for (String w : banned) {
            if (content.contains(w)) {
                hits.add(w);
            }
        }
        String result = hits.isEmpty()
            ? "自检通过：未命中违禁/绝对化用语"
            : "自检提示：命中「" + String.join("、", hits) + "」，建议修改后再送审";
        Material upd = new Material();
        upd.setMaterialId(materialId);
        upd.setSelfCheckResult(result);
        baseMapper.updateById(upd);
        return result;
    }

    /**
     * 送审：须先自检；置 review_status=待复核 并创建审查任务，流转至合规复核员
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submit(Long materialId) {
        Material m = baseMapper.selectById(materialId);
        if (m == null) {
            throw new ServiceException("素材不存在");
        }
        if (StringUtils.isBlank(m.getSelfCheckResult())) {
            throw new ServiceException("请先完成合规自检再送审");
        }
        if (!"未提交".equals(m.getReviewStatus()) && !"已驳回".equals(m.getReviewStatus())) {
            throw new ServiceException("当前状态不可送审");
        }
        Material upd = new Material();
        upd.setMaterialId(materialId);
        upd.setReviewStatus("待复核");
        baseMapper.updateById(upd);

        ReviewTask task = new ReviewTask();
        task.setMaterialId(materialId);
        task.setStatus("待复核");
        task.setRiskScore(0L);
        task.setAiAssistStatus("未启用");
        task.setDeleted(0L);
        task.setCreatedAt(new Date());
        reviewTaskMapper.insert(task);
        return true;
    }

    /**
     * 素材归属人视角：最近一次驳回意见（只回意见与时间，不暴露复核任务域）
     */
    @Override
    public Map<String, Object> lastReject(Long materialId) {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        List<ReviewTask> tasks = reviewTaskMapper.selectList(
            Wrappers.<ReviewTask>lambdaQuery()
                .eq(ReviewTask::getMaterialId, materialId)
                .eq(ReviewTask::getConclusion, "驳回")
                .orderByDesc(ReviewTask::getTaskId)
                .last("limit 1"));
        if (!tasks.isEmpty()) {
            ReviewTask t = tasks.get(0);
            out.put("comment", StringUtils.isBlank(t.getReviewComment()) ? "复核未通过，请修改后重新送审。" : t.getReviewComment());
            out.put("time", t.getUpdatedAt() != null ? t.getUpdatedAt() : t.getCreatedAt());
        }
        return out;
    }
}
