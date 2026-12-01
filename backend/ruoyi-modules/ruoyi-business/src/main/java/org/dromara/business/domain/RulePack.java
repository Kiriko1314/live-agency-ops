package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 规则包对象 t_rule_pack
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rule_pack")
public class RulePack extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则包ID
     */
    @TableId(value = "pack_id")
    private Long packId;

    /**
     * 规则包名称
     */
    private String packName;

    /**
     * 适用内容类型(文案/话术/通用)
     */
    private String contentType;

    /**
     * 版本号
     */
    @Version
    private String version;

    /**
     * 启用 0停用 1启用
     */
    private Long enabled;

    /**
     * 发布状态 draft/published/retired
     */
    private String pubStatus;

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
