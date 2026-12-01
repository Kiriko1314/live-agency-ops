package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 主播合规画像(派生,由t_score_detail汇总)对象 t_profile
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_profile")
public class Profile extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主播ID(主键兼外键,1:1)
     */
    @TableId(value = "anchor_id")
    private Long anchorId;

    /**
     * 综合合规分
     */
    private Long totalScore;

    /**
     * 内容违规维度分
     */
    private Long dimViolation;

    /**
     * 整改时效维度分
     */
    private Long dimRectify;

    /**
     * 复核推翻维度分
     */
    private Long dimOverturn;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
