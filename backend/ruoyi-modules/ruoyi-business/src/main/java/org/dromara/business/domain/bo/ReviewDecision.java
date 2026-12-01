package org.dromara.business.domain.bo;

import lombok.Data;

/**
 * 单条违规项的人工判定
 *
 * @author zhaohaibo
 * @date 2026-11-17
 */
@Data
public class ReviewDecision {

    private Long violationId;

    /**
     * 确认 / 误报 / 待确认
     */
    private String decision;

    private String note;
}