package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 主播培训考核记录对象 t_anchor_training
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_anchor_training")
public class AnchorTraining extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 培训记录ID
     */
    @TableId(value = "training_id")
    private Long trainingId;

    /**
     * 主播ID(→t_anchor)
     */
    private Long anchorId;

    /**
     * 培训主题
     */
    private String theme;

    /**
     * 培训日期
     */
    private Date trainDate;

    /**
     * 讲师/组织人
     */
    private String trainer;

    /**
     * 考核结果(合格/不合格/补考)
     */
    private String result;

    /**
     * 备注
     */
    private String remark;

    /**
     * 关联课程ID(→t_course.id)
     */
    private Long courseId;

    /**
     * 考核分数
     */
    private Integer score;

    /**
     * 状态(已报名/进行中/已完成)
     */
    private String status;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}
