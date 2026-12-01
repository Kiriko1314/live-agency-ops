package org.dromara.business.review.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BM25 相关性评分：判断命中词与文本的关联强度，区分"真的在带货违禁品"还是"顺带提及"。
 * 经典公式：score(q,d) = Σ IDF(qi) · f(qi,d)·(k1+1) / [f(qi,d) + k1·(1-b+b·|d|/avgdl)]
 * 语料 = 素材库全部历史素材（统计每个词的文档频率 df）。
 */
public class Bm25Scorer {

    private static final double K1 = 1.5;
    private static final double B = 0.75;

    /** 语料规模（文档总数） */
    private int corpusSize = 0;
    /** 文档平均长度 */
    private double avgDocLen = 0;
    /** 词 -> 包含该词的文档数 df */
    private final Map<String, Integer> docFreq = new HashMap<>();

    /** 用语料（全部历史素材文本）初始化统计量 */
    public void buildCorpus(List<String> docs) {
        this.corpusSize = docs.size();
        long totalLen = 0;
        for (String doc : docs) {
            if (doc == null || doc.isEmpty()) {
                continue;
            }
            totalLen += doc.length();
            // 每篇文档一个词只计一次 df
            for (String term : uniqueTerms(doc)) {
                docFreq.merge(term, 1, Integer::sum);
            }
        }
        this.avgDocLen = corpusSize > 0 ? (double) totalLen / corpusSize : 1.0;
    }

    /**
     * 查询词组（命中敏感词）对目标文档的相关性得分。
     * 得分越高，说明命中词在文档中越"密集"、越"核心"。
     */
    public double score(List<String> queryTerms, String doc) {
        if (doc == null || doc.isEmpty() || queryTerms == null || queryTerms.isEmpty()) {
            return 0.0;
        }
        Map<String, Integer> tf = termFreq(doc);
        double score = 0.0;
        for (String term : queryTerms) {
            Integer f = tf.get(term);
            if (f == null) {
                continue;
            }
            double idf = idf(term);
            double denom = f + K1 * (1 - B + B * doc.length() / avgDocLen);
            score += idf * f * (K1 + 1) / denom;
        }
        return score;
    }

    /** 逆文档频率：语料中越罕见的词贡献越高 */
    private double idf(String term) {
        int n = docFreq.getOrDefault(term, 0);
        return Math.log(1 + (corpusSize - n + 0.5) / (n + 0.5));
    }

    private static Map<String, Integer> termFreq(String doc) {
        Map<String, Integer> tf = new HashMap<>();
        // 单字 + bigram 双粒度，兼顾中文短词
        for (int i = 0; i < doc.length(); i++) {
            tf.merge(String.valueOf(doc.charAt(i)), 1, Integer::sum);
            if (i < doc.length() - 1) {
                tf.merge(doc.substring(i, i + 2), 1, Integer::sum);
            }
        }
        return tf;
    }

    private static java.util.Set<String> uniqueTerms(String doc) {
        return termFreq(doc).keySet();
    }
}
