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
import org.dromara.business.domain.vo.RectifyVo;
import org.dromara.business.domain.bo.RectifyBo;
import org.dromara.business.domain.Rectify;
import org.dromara.business.domain.ReviewTrace;
import org.dromara.business.mapper.RectifyMapper;
import org.dromara.business.mapper.ReviewTraceMapper;
import org.dromara.business.service.IRectifyService;
import org.dromara.business.service.ProfileDimService;
import org.dromara.common.mybatis.core.page.TableDataInfo;

import java.util.Date;
import java.util.Map;

/**
 * 整改任务
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/rectify")
public class RectifyController extends BaseController {

    private final IRectifyService rectifyService;
    private final RectifyMapper rectifyMapper;
    private final ReviewTraceMapper reviewTraceMapper;
    private final ProfileDimService profileDimService;

    /**
     * 整改指派：设责任人 + 状态整改中，留痕
     */
    @SaCheckPermission("business:rectify:edit")
    @Log(title = "整改任务", businessType = BusinessType.UPDATE)
    @PostMapping("/assign/{rectifyId}")
    public R<Void> assign(@NotNull(message = "主键不能为空") @PathVariable Long rectifyId, @RequestBody Map<String, Object> body) {
        Long ownerId = body.get("ownerId") == null ? null : Long.valueOf(String.valueOf(body.get("ownerId")));
        Rectify r = new Rectify();
        r.setRectifyId(rectifyId);
        r.setOwnerId(ownerId);
        r.setStatus("整改中");
        boolean ok = rectifyMapper.updateById(r) > 0;
        // 重新指派等于回到未结项：清掉上次结项时间，否则「按期率」会拿旧时间戳判新周期
        profileDimService.stampDoneAt(rectifyId, false);
        profileDimService.recalcByRectify(rectifyId);
        trace("整改指派", "rectifyId=" + rectifyId, "ownerId=" + ownerId + ",status=整改中");
        return toAjax(ok);
    }

    /**
     * 整改复审：pass=true→已销项，否则退回整改中，留痕
     */
    @SaCheckPermission("business:rectify:edit")
    @Log(title = "整改任务", businessType = BusinessType.UPDATE)
    @PostMapping("/reReview/{rectifyId}")
    public R<Void> reReview(@NotNull(message = "主键不能为空") @PathVariable Long rectifyId, @RequestBody Map<String, Object> body) {
        boolean pass = Boolean.TRUE.equals(body.get("pass"));
        Rectify r = new Rectify();
        r.setRectifyId(rectifyId);
        r.setStatus(pass ? "已销项" : "整改中");
        boolean ok = rectifyMapper.updateById(r) > 0;
        // 结项时间只在真正结项时打戳；退回必须清空（updateById 不会写 null，靠这一步补）
        profileDimService.stampDoneAt(rectifyId, pass);
        profileDimService.recalcByRectify(rectifyId);
        trace("整改复审", "rectifyId=" + rectifyId, "pass=" + pass + ",status=" + r.getStatus());
        return toAjax(ok);
    }

    private void trace(String step, String in, String out) {
        ReviewTrace t = new ReviewTrace();
        t.setStep(step);
        t.setInputDigest(in);
        t.setOutputDigest(out);
        t.setElapsedMs(0L);
        t.setCreatedAt(new Date());
        reviewTraceMapper.insert(t);
    }

    /**
     * 查询整改任务列表
     */
    @SaCheckPermission("business:rectify:list")
    @GetMapping("/list")
    public TableDataInfo<RectifyVo> list(RectifyBo bo, PageQuery pageQuery) {
        return rectifyService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出整改任务列表
     */
    @SaCheckPermission("business:rectify:export")
    @Log(title = "整改任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RectifyBo bo, HttpServletResponse response) {
        List<RectifyVo> list = rectifyService.queryList(bo);
        ExcelUtil.exportExcel(list, "整改任务", RectifyVo.class, response);
    }

    /**
     * 获取整改任务详细信息
     *
     * @param rectifyId 主键
     */
    @SaCheckPermission("business:rectify:query")
    @GetMapping("/{rectifyId}")
    public R<RectifyVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long rectifyId) {
        return R.ok(rectifyService.queryById(rectifyId));
    }

    /**
     * 新增整改任务
     * <p>
     * 刻意不开放手工新增/修改/删除：整改记录是合规链的账本，唯一合法来源是审查裁决
     * （ReviewTaskServiceImpl 落库）与整改看板（assign/reReview）。
     * 全前端没有任何一处调用这三个裸 CRUD 接口（api/business/rectify 模块不存在），
     * 而合规画像 v_profile_dims 是按本表实算的——留着裸写口子等于让画像分数可以被手填注水，
     * 且这类行不会有一键自检的「画像口径一致」不变量报警（造的数据两边一起变）。2026-11-26 自检结论。
     */
    @SaCheckPermission("business:rectify:add")
    @Log(title = "整改任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody RectifyBo bo) {
        return R.fail("整改任务由合规审查裁决自动生成，不支持手工新增");
    }

    /**
     * 修改整改任务（同上：状态/结项时间只能走看板流转，防止绕过复审直接改成「已完成」）
     */
    @SaCheckPermission("business:rectify:edit")
    @Log(title = "整改任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody RectifyBo bo) {
        return R.fail("整改任务的状态与结项时间由整改看板流转，不支持手工修改");
    }

    /**
     * 删除整改任务
     *
     * @param rectifyIds 主键串
     */
    @SaCheckPermission("business:rectify:remove")
    @Log(title = "整改任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{rectifyIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] rectifyIds) {
        return R.fail("整改记录是合规账本，不允许手工删除；确需作废请在审查任务中改判为误报");
    }
}
