package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 直播场地对象 t_studio
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_studio")
public class Studio extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 场地ID
     */
    @TableId(value = "studio_id")
    private Long studioId;

    /**
     * 场地名称
     */
    private String studioName;

    /**
     * 场地类型(直播间/演播厅/外景)
     */
    private String type;

    /**
     * 状态(可用/停用/维修)
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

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
