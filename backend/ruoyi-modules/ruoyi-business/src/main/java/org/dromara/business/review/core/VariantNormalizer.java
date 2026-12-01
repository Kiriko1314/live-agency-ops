package org.dromara.business.review.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 变体还原器：把规避审查的写法归一化为标准形式。
 * 对抗手段包括谐音（薇/微）、形近（Ⅴ/V）、符号插入（加 微 信）、全半角混用。
 * 策略：变体映射表（最长优先替换）+ 内置归一化（全角转半角、大写转小写）。
 */
public class VariantNormalizer {

    /** 变体 -> 标准形式（来自 t_variant_map，构建期注入） */
    private final Map<String, String> variantMap = new HashMap<>();

    /** 注入一条变体映射 */
    public void addMapping(String variantForm, String standardForm) {
        if (variantForm != null && standardForm != null && !variantForm.isEmpty()) {
            variantMap.put(variantForm, standardForm);
        }
    }

    /**
     * 归一化文本：变体替换（最长优先）+ 基础归一。供审查文本使用。
     */
    public String normalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        // 1. 多字变体替换：按变体长度降序，避免 "加微信" 被 "微信" 截胡
        List<Map.Entry<String, String>> entries = new ArrayList<>(variantMap.entrySet());
        entries.sort((a, b) -> b.getKey().length() - a.getKey().length());
        StringBuilder sb = new StringBuilder(text);
        for (Map.Entry<String, String> e : entries) {
            String variant = e.getKey();
            int idx = 0;
            while ((idx = sb.indexOf(variant, idx)) >= 0) {
                sb.replace(idx, idx + variant.length(), e.getValue());
                idx += e.getValue().length();
            }
        }
        return normalizeBase(sb.toString());
    }

    /**
     * 基础归一（不过变体替换）：全角转半角、大写转小写。
     * 规则词与文本必须走同一套归一，否则 "加V" 规则永远匹配不到归一后的 "加v" 文本。
     */
    public String normalizeBase(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (c >= 0xFF01 && c <= 0xFF5E) {
                c = (char) (c - 0xFEE0); // 全角 ASCII -> 半角
            } else if (c == 0x3000) {
                c = ' '; // 全角空格 -> 半角
            }
            out.append(Character.toLowerCase(c));
        }
        return out.toString();
    }

    public int mappingCount() {
        return variantMap.size();
    }
}
