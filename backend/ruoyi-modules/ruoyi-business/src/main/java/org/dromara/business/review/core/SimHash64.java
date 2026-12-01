package org.dromara.business.review.core;

import java.util.HashMap;
import java.util.Map;

/**
 * SimHash 近重复检测：把文本映射为 64 位指纹，海明距离越小越相似。
 * 用于识别"洗稿"：同一话术换个说法重复上播。
 * 自研实现：字符 bigram 分词 -> FNV-1a 64 位哈希 -> 加权投票生成指纹。
 */
public class SimHash64 {

    /** 字符 bigram 的 FNV-1a 64 位哈希 */
    private static long fnv1a64(String s) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < s.length(); i++) {
            hash ^= s.charAt(i);
            hash *= 0x100000001b3L;
        }
        return hash;
    }

    /**
     * 计算文本的 64 位 SimHash 指纹。
     * bigram 分词（中文按字切），每个 token 一票，按哈希位加权投票。
     */
    public static long fingerprint(String text) {
        if (text == null || text.length() < 2) {
            return 0L;
        }
        long[] vector = new long[64];
        // 词频加权：重复出现的 bigram 权重更高
        Map<String, Integer> freq = new HashMap<>();
        for (int i = 0; i < text.length() - 1; i++) {
            String gram = text.substring(i, i + 2);
            freq.merge(gram, 1, Integer::sum);
        }
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            long h = fnv1a64(e.getKey());
            int weight = e.getValue();
            for (int bit = 0; bit < 64; bit++) {
                if ((h >>> bit & 1) == 1) {
                    vector[bit] += weight;
                } else {
                    vector[bit] -= weight;
                }
            }
        }
        long fingerprint = 0L;
        for (int bit = 0; bit < 64; bit++) {
            if (vector[bit] >= 0) {
                fingerprint |= (1L << bit);
            }
        }
        return fingerprint;
    }

    /** 海明距离：两个指纹不同位的个数（0-64），<=3 通常判定为近重复 */
    public static int hammingDistance(long a, long b) {
        return Long.bitCount(a ^ b);
    }

    /** 相似度 0.0-1.0（1 - 距离/64） */
    public static double similarity(long a, long b) {
        return 1.0 - hammingDistance(a, b) / 64.0;
    }
}
