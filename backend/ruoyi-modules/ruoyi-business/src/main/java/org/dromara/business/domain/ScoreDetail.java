package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 画像评分明细(追加型)对象 t_score_detail
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_score_detail")
public class ScoreDetail extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @TableId(value = "detail_id")
    private Long detailId;

    /**
     * 主播ID(→t_anchor)
     */
    private Long anchorId;

    /**
     * 事件类型(违规/整改/复核推翻)
     */
    private String eventType;

    /**
     * 分值变化(正加负减)
     */
    private Long delta;

    /**
     * 来源ID(违规项/整改/标注ID)
     */
    private Long sourceId;

    /**
     * 发生时间
     */
    private Date createdAt;


}
