package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 规则对象 t_rule
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rule")
public class Rule extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @TableId(value = "rule_id")
    private Long ruleId;

    /**
     * 规则包ID(→t_rule_pack)
     */
    private Long packId;

    /**
     * 匹配模式/关键词
     */
    private String pattern;

    /**
     * 违规类型(四类)
     */
    private String type;

    /**
     * 默认严重度(高/中/低)
     */
    private String severity;

    /**
     * 加权权重
     */
    private Long weight;

    /**
     * 启用 0停用 1启用
     */
    private Long enabled;

    /**
     * 发布状态 draft/published/retired
     */
    private String pubStatus;

    /**
     * 版本
     */
    @Version
    private String version;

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
