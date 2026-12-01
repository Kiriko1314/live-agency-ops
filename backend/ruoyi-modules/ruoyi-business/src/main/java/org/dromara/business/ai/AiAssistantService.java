package org.dromara.business.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DeepSeek 语义复查/润色（辅助端，失败不影响规则审查）。
 */
@Service
@RequiredArgsConstructor
public class AiAssistantService {

    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(6))
        .build();

    @Value("${business.ai.enabled:false}")
    private boolean enabled;

    @Value("${business.ai.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${business.ai.model:deepseek-flash}")
    private String model;

    @Value("${business.ai.api-key:}")
    private String apiKey;

    @Value("${business.ai.timeout-seconds:30}")
    private int timeoutSeconds;

    @Value("${business.ai.probe-timeout-seconds:6}")
    private int probeTimeoutSeconds;

    public boolean isEnabled() {
        return enabled && apiKey != null && !apiKey.isBlank();
    }

    public Map<String, Object> status(boolean probe) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("enabled", isEnabled());
        out.put("model", model);
        if (!isEnabled()) {
            out.put("reachable", false);
            return out;
        }
        if (probe) {
            boolean ok = false;
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/models"))
                    .timeout(Duration.ofSeconds(Math.max(3, probeTimeoutSeconds)))
                    .header("Authorization", "Bearer " + apiKey)
                    .GET().build();
                HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                ok = res.statusCode() == 200;
            } catch (Exception ignored) {
                ok = false;
            }
            out.put("reachable", ok);
        }
        return out;
    }

    public Map<String, Object> review(String content, List<Map<String, Object>> ruleHits,
                                      String similarContent, Long similarId) {
        requireEnabled();
        if (content == null || content.isBlank()) {
            throw new ServiceException("待复查文本为空");
        }
        long t0 = System.currentTimeMillis();
        String ruleText = ruleHits == null ? "" : ruleHits.stream()
            .map(h -> String.valueOf(h.getOrDefault("word", "")))
            .filter(w -> !w.isBlank()).distinct().collect(Collectors.joining("、"));
        StringBuilder user = new StringBuilder();
        user.append("原文：").append(content);
        user.append("\n规则引擎已命中：").append(ruleText.isBlank() ? "无" : ruleText);
        if (similarContent != null && !similarContent.isBlank()) {
            user.append("\n历史相似素材");
            if (similarId != null) {
                user.append(" #").append(similarId);
            }
            user.append("：").append(truncate(similarContent, 600));
        }
        user.append("\n请只补充规则未覆盖的语义风险；规则已命中的词不要重复返回。");

        String raw = chat(REVIEW_SYSTEM, user.toString(), timeoutSeconds);
        JsonNode root = parseJson(raw);
        List<Map<String, Object>> hits = new ArrayList<>();
        JsonNode arr = root.path("hits");
        if (arr.isArray()) {
            for (JsonNode n : arr) {
                String word = n.path("word").asText("").trim();
                if (word.isEmpty() || !content.contains(word)) {
                    continue;
                }
                int start = n.path("start").asInt(-1);
                int end = n.path("end").asInt(-1);
                if (start < 0 || end > content.length() || start >= end || !content.substring(start, end).equals(word)) {
                    int idx = content.indexOf(word);
                    if (idx < 0) {
                        continue;
                    }
                    start = idx;
                    end = idx + word.length();
                }
                if (overlapsRule(start, end, word, ruleHits)) {
                    continue;
                }
                String severity = n.path("severity").asText("中");
                if (!"高".equals(severity) && !"中".equals(severity) && !"低".equals(severity)) {
                    severity = "中";
                }
                double conf = n.path("confidence").asDouble(0.7);
                conf = Math.max(0, Math.min(1, conf));
                Map<String, Object> hit = new LinkedHashMap<>();
                hit.put("word", word);
                hit.put("start", start);
                hit.put("end", end);
                hit.put("category", n.path("category").asText("语义风险"));
                hit.put("severity", severity);
                hit.put("reason", n.path("reason").asText(""));
                hit.put("confidence", Math.round(conf * 100) / 100.0);
                hit.put("source", "AI");
                hits.add(hit);
            }
        }
        Object similarity = null;
        JsonNode sim = root.path("similarity");
        if (sim.isObject() && !sim.isNull()) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("level", sim.path("level").asText("中"));
            s.put("reason", sim.path("reason").asText(""));
            similarity = s;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("enabled", true);
        out.put("model", model);
        out.put("hits", hits);
        out.put("similarity", similarity);
        out.put("note", root.path("note").asText(""));
        out.put("elapsedMs", System.currentTimeMillis() - t0);
        return out;
    }

    public Map<String, Object> polish(String content, String draft, String focus) {
        requireEnabled();
        long t0 = System.currentTimeMillis();
        String user = "原文：" + (content == null ? "" : content)
            + "\n当前整改草稿：" + (draft == null ? "" : draft)
            + "\n仍需重点处理：" + (focus == null || focus.isBlank() ? "按原文风险处理" : focus);
        String raw = chat(POLISH_SYSTEM, user, Math.max(60, timeoutSeconds), 1.0, 10000);
        JsonNode root = parseJson(raw);
        java.util.List<Map<String, Object>> variants = new java.util.ArrayList<>();
        String fallback = "";
        for (JsonNode v : root.path("variants")) {
            String t = v.path("text").asText("").trim();
            if (t.isBlank()) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("style", v.path("style").asText("改写版").trim());
            item.put("text", t);
            variants.add(item);
            if (fallback.isBlank()) {
                fallback = t;
            }
        }
        String text = root.path("text").asText("").trim();
        if (variants.isEmpty()) {
            variants.add(Map.of("style", "推荐版", "text", text));
        }
        if (text.isBlank()) {
            text = String.valueOf(variants.get(0).get("text"));
        }
        if (text.isBlank()) {
            throw new ServiceException("AI 润色未返回有效文本");
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("enabled", true);
        out.put("model", model);
        out.put("text", text);
        out.put("variants", variants);
        out.put("elapsedMs", System.currentTimeMillis() - t0);
        return out;
    }

    private boolean overlapsRule(int start, int end, String word, List<Map<String, Object>> ruleHits) {
        if (ruleHits == null) {
            return false;
        }
        for (Map<String, Object> r : ruleHits) {
            String rw = String.valueOf(r.getOrDefault("word", ""));
            if (!rw.isBlank() && (rw.equals(word) || word.contains(rw))) {
                return true;
            }
            int rs = asInt(r.get("start"), -1);
            int re = asInt(r.get("end"), -1);
            if (rs >= 0 && re > rs && start < re && end > rs) {
                return true;
            }
        }
        return false;
    }

    private int asInt(Object v, int def) {
        try {
            return v == null ? def : Integer.parseInt(String.valueOf(v));
        } catch (Exception e) {
            return def;
        }
    }

    private void requireEnabled() {
        if (!isEnabled()) {
            throw new ServiceException("AI 未配置，规则审查不受影响");
        }
    }

    private String chat(String system, String user, int seconds) {
        return chat(system, user, seconds, 0.1, 10000);
    }

    private String chat(String system, String user, int seconds, double temperature) {
        return chat(system, user, seconds, temperature, 1500);
    }

    private String chat(String system, String user, int seconds, double temperature, int maxTokens) {
        // 推理模型偶发只输出思考不输出正文（content 空），空内容重试一次
        for (int attempt = 0; attempt < 2; attempt++) {
            String content = chatOnce(system, user, seconds, temperature, maxTokens, attempt > 0);
            if (content != null) {
                return content;
            }
        }
        throw new ServiceException("AI 未返回内容，请重试一次（模型思考占满了输出预算）");
    }

    private String chatOnce(String system, String user, int seconds, double temperature, int maxTokens, boolean retry) {
        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("model", model);
            ArrayNode messages = body.putArray("messages");
            ObjectNode sys = messages.addObject();
            sys.put("role", "system");
            sys.put("content", system);
            ObjectNode usr = messages.addObject();
            usr.put("role", "user");
            usr.put("content", user);
            body.put("temperature", retry ? Math.min(temperature, 0.4) : temperature);
            body.put("max_tokens", maxTokens);
            ObjectNode rf = body.putObject("response_format");
            rf.put("type", "json_object");
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/chat/completions"))
                .timeout(Duration.ofSeconds(Math.max(10, seconds)))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (res.statusCode() != 200) {
                throw new ServiceException("AI 服务暂不可用（HTTP " + res.statusCode() + "）");
            }
            JsonNode root = mapper.readTree(res.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            content = stripFence(content);
            if (content.isBlank()) {
                return null;
            }
            return content;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("AI 连接失败，请检查网络或密钥");
        }
    }

    private JsonNode parseJson(String raw) {
        try {
            return mapper.readTree(stripFence(raw));
        } catch (Exception e) {
            throw new ServiceException("AI 返回格式无法解析");
        }
    }

    private String stripFence(String s) {
        String t = s == null ? "" : s.trim();
        if (t.startsWith("```")) {
            int nl = t.indexOf('\n');
            if (nl >= 0) {
                t = t.substring(nl + 1);
            }
            if (t.endsWith("```")) {
                t = t.substring(0, t.length() - 3);
            }
        }
        return t.trim();
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }

    private static final String REVIEW_SYSTEM = """
        你是直播电商合规审查助手，只做语义补充，不替代规则引擎。严格检查以下风险：
        1. 医疗/保健/食品功效承诺：治疗、根治、降血压、抗癌、减肥、减脂、不胖、身材承诺；
        2. 绝对化用语：最、第一、100%、唯一；
        3. 站外导流：加微信、加V、私聊、二维码、主页；
        4. 虚假或无法验证的承诺：保本、保收益、稳赚、无风险、内部渠道、名额；
        5. 价格欺诈与虚假促销；
        6. 与给定历史素材的语义洗稿/近重复。
        只返回 JSON：{"hits":[{"word":"原文片段","start":0,"end":2,"category":"类别","severity":"高|中|低","reason":"理由","confidence":0.0}],"similarity":{"level":"高|中|低","reason":"理由"},"note":"一句总结"}。
        word 必须是原文中真实存在的连续片段；start/end 是片段在原文中的字符位置；没有命中返回空数组。不要解释，不要 Markdown，不要编造原文没有的词。
        """;

    private static final String POLISH_SYSTEM = """
        你是直播电商金牌口播文案，深谙广告语言的艺术，同时把广告法红线刻在骨子里。你的任务：把一段带违规风险的直播口播，改写成 3 个不同风格的合规版本，让主播念出来就像在跟家人唠嗑，而不是宣读整改报告。
        【红线，一字不让】不得出现绝对化用语（最/第一/唯一/100%/顶级等）、医疗与功效承诺（治疗/根治/减肥/不胖等）、保本保收益类承诺、站外导流（加微信/私信等）、无法验证的促销话术（全网最低/史上最低等）；不得虚构原文没有的价格、数据、资质、明星代言；产品核心信息（品类、玩法、活动机制）必须与原文一致。
        【感染力，句句要够】红线之外的表达彻底放开：开头 3 秒要有钩子（提问/悬念/共鸣场景）；多用短句、节奏感和口语（"家人们""你们懂的""闭眼冲"这类直播间活词可用，但别堆砌）；把卖点翻译成使用场景和体感，而不是罗列参数；结尾要有自然的行动号召；允许适当夸张情绪，但不许夸大产品本身。
        【风格区分度】三个版本必须一听就是三种路子：
        1) 种草分享型——像闺蜜/哥们儿真实体验安利，重场景和感受；
        2) 福利逼单型——节奏快、密度高，突出活动机制和"现在不买就亏"的紧迫感（但不得虚构倒计时和库存数字）；
        3) 唠嗑互动型——松弛聊天风，带提问互动，像边剥橘子边唠。
        只输出 JSON：{"variants":[{"style":"种草分享","text":"..."},{"style":"福利逼单","text":"..."},{"style":"唠嗑互动","text":"..."}]}。
        每版长度与原文相当或略长；禁止公文腔、说明书腔；禁止"请按实际需求选择""按说明使用"这类冷冰冰的句式；不要 Markdown，不要解释。
        """;
}
