package org.dromara.business.review.core;

/**
 * 风险加权评分：把四路算法的输出按权重与严重级汇总为 0-100 风险分，并自动分级。
 * 分级口径：<30 低、30-60 中、60-85 高、>85 严重。
 */
public class RiskGrader {

    /** 严重级权重 */
    private static final int W_LOW = 1;
    private static final int W_MID = 2;
    private static final int W_HIGH = 3;

    /** 四路算法的基础权重（可在规则包里配置化，这里取工程默认值） */
    private static final double W_AC = 0.35;
    private static final double W_VARIANT = 0.30;
    private static final double W_SIMHASH = 0.15;
    private static final double W_BM25 = 0.20;

    public record RiskResult(int score, String level) {
    }

    /**
     * @param acHits      AC 自动机直接命中数
     * @param variantHits 变体还原后命中数
     * @param simSimilar  SimHash 最高相似度 0-1（无历史素材时为 0）
     * @param bm25Score   BM25 相关性分（已按语料归一）
     * @param maxSeverity 命中规则的最高严重级（低/中/高）
     */
    public RiskResult grade(int acHits, int variantHits, double simSimilar, double bm25Score, String maxSeverity) {
        double sevW = switch (maxSeverity == null ? "低" : maxSeverity) {
            case "高" -> W_HIGH;
            case "中" -> W_MID;
            default -> W_LOW;
        };
        // 各路归一化到 0-1：命中数按 1-5 封顶，相似度天然 0-1，BM25 按 0-8 封顶
        double sAc = Math.min(acHits, 5) / 5.0;
        double sVar = Math.min(variantHits, 5) / 5.0;
        double sSim = Math.min(Math.max(simSimilar, 0.0), 1.0);
        double sBm = Math.min(bm25Score, 8.0) / 8.0;

        double raw = (sAc * W_AC + sVar * W_VARIANT + sSim * W_SIMHASH + sBm * W_BM25) * sevW;
        double maxPossible = (W_AC + W_VARIANT + W_SIMHASH + W_BM25) * W_HIGH;
        int score = (int) Math.round(100.0 * raw / maxPossible * 3); // ×3 放大，让单高严重命中即可达高危区
        score = Math.min(score, 100);

        String level = switch (score / 30) {
            case 0 -> "低";
            case 1 -> "中";
            case 2 -> "高";
            default -> "严重";
        };
        return new RiskResult(score, level);
    }
}
