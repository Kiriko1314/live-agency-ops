package org.dromara.business.diagnostics;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统体检（连通性 / 数据一致性 / 一键自检），只读，供管理员工作台与系统自检页使用。
 *
 * @author zhaohaibo
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/diagnostics")
public class DiagnosticController extends BaseController {

    private final DiagnosticsService service;

    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        return R.ok(service.health());
    }

    @GetMapping("/consistency")
    public R<Map<String, Object>> consistency() {
        return R.ok(service.consistency());
    }

    @GetMapping("/selfCheck")
    public R<Map<String, Object>> selfCheck() {
        return R.ok(service.selfCheck());
    }
}