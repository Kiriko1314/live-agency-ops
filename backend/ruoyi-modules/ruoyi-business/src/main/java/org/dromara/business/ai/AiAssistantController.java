package org.dromara.business.ai;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * AI 辅助端：语义复查 + 建议稿润色（可选，失败不影响规则审查）。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/ai")
public class AiAssistantController extends BaseController {

    private final AiAssistantService ai;

    @GetMapping("/status")
    public R<Map<String, Object>> status(@RequestParam(defaultValue = "false") boolean probe) {
        return R.ok(ai.status(probe));
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/review")
    public R<Map<String, Object>> review(@RequestBody Map<String, Object> body) {
        String content = String.valueOf(body.getOrDefault("content", ""));
        List<Map<String, Object>> ruleHits = (List<Map<String, Object>>) body.getOrDefault("ruleHits", List.of());
        String similarContent = String.valueOf(body.getOrDefault("similarContent", ""));
        Long similarId = body.get("similarId") == null ? null : Long.valueOf(String.valueOf(body.get("similarId")));
        return R.ok(ai.review(content, ruleHits, similarContent, similarId));
    }

    @PostMapping("/polish")
    public R<Map<String, Object>> polish(@RequestBody Map<String, Object> body) {
        return R.ok(ai.polish(
            String.valueOf(body.getOrDefault("content", "")),
            String.valueOf(body.getOrDefault("draft", "")),
            String.valueOf(body.getOrDefault("focus", "")),
            String.valueOf(body.getOrDefault("style", "light"))
        ));
    }
}
