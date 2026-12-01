package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 审查轮次快照 t_review_round
 *
 * @author zhaohaibo
 * @date 2026-11-17
 */
@Data
@TableName("t_review_round")
public class ReviewRound implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "round_id", type = IdType.AUTO)
    private Long roundId;

    private Long taskId;

    private Long materialId;

    private Integer roundNo;

    /**
     * 原稿 / 整改稿
     */
    private String source;

    private String content;

    private Integer riskScore;

    private String riskLevel;

    private Integer violationCount;

    /**
     * 当前 / 历史 / 已归档 / 已驳回
     */
    private String status;

    private Long actorId;

    private String actorName;

    private Date createdAt;

    @TableLogic
    private Long deleted;
}