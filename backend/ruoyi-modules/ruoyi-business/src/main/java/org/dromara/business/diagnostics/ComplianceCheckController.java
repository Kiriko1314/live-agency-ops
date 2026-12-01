package org.dromara.business.diagnostics;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 流程合规自检：对上播/审查/规则/异常四条业务链做不变量断言，只读。
 *
 * @author zhaohaibo
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/complianceCheck")
public class ComplianceCheckController extends BaseController {

    private final DiagnosticsService service;

    @GetMapping("/run")
    public R<Map<String, Object>> run() {
        return R.ok(service.compliance());
    }
}