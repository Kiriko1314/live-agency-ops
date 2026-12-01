package org.dromara.business.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.business.domain.vo.ScheduleVo;
import org.dromara.business.domain.bo.ScheduleBo;
import org.dromara.business.domain.Schedule;
import org.dromara.business.mapper.ScheduleMapper;
import org.dromara.business.service.IScheduleService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

/**
 * 直播排期
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/schedule")
public class ScheduleController extends BaseController {

    private final IScheduleService scheduleService;
    private final ScheduleMapper scheduleMapper;

    /**
     * 冲突裁决：manager 确认档期冲突处置方案后置 conflict_flag=0（@Log 留痕）
     */
    @SaCheckPermission("business:schedule:edit")
    @Log(title = "直播排期", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/adjudicate/{scheduleId}")
    public R<Void> adjudicate(@NotNull(message = "主键不能为空") @PathVariable Long scheduleId) {
        Schedule s = new Schedule();
        s.setScheduleId(scheduleId);
        s.setConflictFlag(0L);
        return toAjax(scheduleMapper.updateById(s) > 0);
    }

    /**
     * 查询直播排期列表
     */
    @SaCheckPermission("business:schedule:list")
    @GetMapping("/list")
    public TableDataInfo<ScheduleVo> list(ScheduleBo bo, PageQuery pageQuery) {
        TableDataInfo<ScheduleVo> data = scheduleService.queryPageList(bo, pageQuery);
        fillAnchorName(data.getRows());
        return data;
    }

    /**
     * 列表补主播名。t_schedule 只存 anchor_id，原本 66 个档期选项只有时间，
     * 经理批准上播单时根本分不清是哪位主播的哪场（2026-11-26 自检结论）。
     */
    private void fillAnchorName(List<ScheduleVo> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        java.util.Map<Long, String> names = new java.util.HashMap<>();
        for (java.util.Map<String, Object> r : scheduleMapper.selectAnchorNames()) {
            Object id = r.get("scheduleId");
            Object name = r.get("anchorName");
            if (id != null && name != null) {
                names.put(Long.valueOf(String.valueOf(id)), String.valueOf(name));
            }
        }
        rows.forEach(v -> v.setAnchorName(names.get(v.getScheduleId())));
    }

    /**
     * 导出直播排期列表
     */
    @SaCheckPermission("business:schedule:export")
    @Log(title = "直播排期", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ScheduleBo bo, HttpServletResponse response) {
        List<ScheduleVo> list = scheduleService.queryList(bo);
        ExcelUtil.exportExcel(list, "直播排期", ScheduleVo.class, response);
    }

    /**
     * 获取直播排期详细信息
     *
     * @param scheduleId 主键
     */
    @SaCheckPermission("business:schedule:query")
    @GetMapping("/{scheduleId}")
    public R<ScheduleVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long scheduleId) {
        return R.ok(scheduleService.queryById(scheduleId));
    }

    /**
     * 新增直播排期
     */
    @SaCheckPermission("business:schedule:add")
    @Log(title = "直播排期", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ScheduleBo bo) {
        return toAjax(scheduleService.insertByBo(bo));
    }

    /**
     * 修改直播排期
     */
    @SaCheckPermission("business:schedule:edit")
    @Log(title = "直播排期", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ScheduleBo bo) {
        return toAjax(scheduleService.updateByBo(bo));
    }

    /**
     * 删除直播排期
     *
     * @param scheduleIds 主键串
     */
    @SaCheckPermission("business:schedule:remove")
    @Log(title = "直播排期", businessType = BusinessType.DELETE)
    @DeleteMapping("/{scheduleIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] scheduleIds) {
        return toAjax(scheduleService.deleteWithValidByIds(List.of(scheduleIds), true));
    }
}
