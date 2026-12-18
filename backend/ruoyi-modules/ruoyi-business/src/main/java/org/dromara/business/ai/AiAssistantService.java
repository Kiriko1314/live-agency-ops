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

    public Map<String, Object> polish(String content, String draft, String focus, String style) {
        requireEnabled();
        long t0 = System.currentTimeMillis();
        String st = style == null ? "" : style.trim();
        if (!st.equals("plain") && !st.equals("light") && !st.equals("sales")) {
            st = "light";
        }
        String user = "本轮改写风格：" + st
            + "\n参考草稿（模板生成，可能偏离原文，仅作语气参考，禁止照抄）：" + (draft == null ? "" : draft)
            + "\n仍需重点处理：" + (focus == null || focus.isBlank() ? "按原文风险处理" : focus)
            + "\n原文（唯一底本，输出必须逐句对应它）：" + (content == null ? "" : content);
        String raw = chat(POLISH_COMMON + polishStyleSection(st), user, Math.max(60, timeoutSeconds), polishTemperature(st), 10000);
        JsonNode root = parseJson(raw);
        // 结构化拼接：模型只给"与原文句列表同构"的替换数组，干净句由代码原样保留，长度忠实变成代码保证
        java.util.List<String> sents = splitSentences(content == null ? "" : content);
        String text = "";
        JsonNode arr = root.path("replaces");
        if (arr.isArray() && arr.size() == sents.size() && !sents.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            String hook = root.path("hook").asText("").trim();
            String cta = root.path("cta").asText("").trim();
            if ("sales".equals(st) && !hook.isBlank()) {
                sb.append(hook);
            }
            for (int i = 0; i < sents.size(); i++) {
                JsonNode rn = arr.get(i);
                String rep = (rn == null || rn.isNull()) ? "" : rn.asText("").trim();
                sb.append(rep.isBlank() ? sents.get(i) : rep);
            }
            if ("sales".equals(st) && !cta.isBlank()) {
                sb.append(cta);
            }
            text = sb.toString().trim();
        } else {
            text = root.path("text").asText("").trim();
        }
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

    private static final String POLISH_COMMON = """
        你是直播电商合规改写引擎。红线一字不让：不得出现绝对化用语（最/第一/唯一/100%/顶级等）、医疗与功效承诺（治疗/根治/减肥/不胖等）、保本保收益类承诺、站外导流（加微信/私信等）、无法验证的促销话术（全网最低/史上最低等）；不得虚构原文没有的价格、数据、资质、库存、倒计时、明星代言；产品核心信息（品类、玩法、活动机制）必须与原文一致。
        开场禁令：首句禁止使用"家人们/宝宝们/亲们/朋友们/各位/小伙伴们"等称呼语开场，钩子必须来自产品或场景本身。
        "仍需重点处理"列出的是本轮确认的命中点，必须全部处理掉。
        输出 JSON：{"replaces":[与原文句子列表同构的数组，等长同序，第 i 位为 null 表示保留原文第 i 句不变，为字符串表示该句的改写],"hook":"仅带货档可用的开头钩子句(≤25字,禁称呼语)","cta":"仅带货档可用的结尾行动号召句(≤25字)"}。不要 Markdown，不要解释。
        """;

    private static final String POLISH_STYLE_PLAIN = """
        【本轮风格：合规平实】只把命中句换成合规的同义说法：平铺直叙、零直播味、不口语化润色、不加情绪渲染；改写句长度与被改句相当。其余句子一律 null。hook 与 cta 留空。
        示例原文句列表：["这款牛肉干全网销量第一，吃了不胖，加我微信领券。"]
        示例输出：{"replaces":["这款牛肉干销量不错，食用后是否影响体重因人而异，领券请走直播间官方渠道。"],"hook":"","cta":""}
        """;

    private static final String POLISH_STYLE_LIGHT = """
        【本轮风格：轻口播】把命中句改写成更像人话的口语：短句、自然停顿、把书面词换成嘴上说的词；改写句长度与被改句相当；禁止固定开场与强行号召。其余句子一律 null。hook 与 cta 留空。
        示例原文句列表：["这款牛肉干全网销量第一，吃了不胖，加我微信领券。"]
        示例输出：{"replaces":["这款牛肉干卖得挺火，吃不吃得惯你尝一口就知道，领券在直播间里就有，看到顺手领一张。"],"hook":"","cta":""}
        """;

    private static final String POLISH_STYLE_SALES = """
        【本轮风格：带货直播】把命中句改写成带感染力的直播表达：卖点翻译成使用场景和体感、短句节奏、可用直播间活词但别堆砌；单句改写不超过被改句两倍长。其余句子可 null 保留，也可做同长度的节奏微调。
        允许加 hook（开头钩子：提问/悬念/共鸣场景，禁称呼语，≤25字）与 cta（结尾一句自然行动号召，≤25字）。
        示例原文句列表：["这款牛肉干全网销量第一，吃了不胖，加我微信领券。"]
        示例输出：{"replaces":["这块肉干是咱们直播间的回购王，肉质紧实撕着吃越嚼越香，体重这事因人而异。"],"hook":"馋牛肉干的看过来：","cta":"领券就在直播间挂着，想囤的现在拍！"}
        """;

    private static String polishStyleSection(String st) {
        if ("plain".equals(st)) {
            return POLISH_STYLE_PLAIN;
        }
        if ("sales".equals(st)) {
            return POLISH_STYLE_SALES;
        }
        return POLISH_STYLE_LIGHT;
    }

    private static double polishTemperature(String st) {
        if ("sales".equals(st)) {
            return 0.8;
        }
        if ("plain".equals(st)) {
            return 0.4;
        }
        return 0.6;
    }

    /** 按句末标点切句（保留标点），供结构化拼接做同构对齐 */
    private static java.util.List<String> splitSentences(String s) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String part : s.split("\\n+")) {
            if (part.isBlank()) {
                continue;
            }
            int start = 0;
            for (int i = 0; i < part.length(); i++) {
                char ch = part.charAt(i);
                if (ch == '。' || ch == '！' || ch == '？' || ch == '!' || ch == '?') {
                    out.add(part.substring(start, i + 1));
                    start = i + 1;
                }
            }
            if (start < part.length()) {
                out.add(part.substring(start));
            }
        }
        return out;
    }
}
