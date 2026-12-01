package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 主播档案对象 t_anchor
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_anchor")
public class Anchor extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主播ID
     */
    @TableId(value = "anchor_id")
    private Long anchorId;

    /**
     * 主播姓名/艺名
     */
    private String name;

    /**
     * 性别 0未知 1男 2女
     */
    private Long gender;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 主要直播平台
     */
    private String platform;

    /**
     * 主类目
     */
    private String category;

    /**
     * 等级(普通/金牌/头部)
     */
    private String level;

    /**
     * 签约状态(未签约/在约/解约)
     */
    private String signStatus;

    /**
     * 合规风险分缓存(与t_profile.total_score同步)
     */
    private Long riskScore;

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
