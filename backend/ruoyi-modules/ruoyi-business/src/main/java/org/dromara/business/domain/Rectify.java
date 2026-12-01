package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 整改任务对象 t_rectify
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rectify")
public class Rectify extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 整改任务ID
     */
    @TableId(value = "rectify_id")
    private Long rectifyId;

    /**
     * 违规项ID(→t_violation)
     */
    private Long violationId;

    /**
     * 责任人(→t_user)
     */
    private Long ownerId;

    /**
     * 整改期限
     */
    private Date deadline;

    /**
     * 结项时间：状态进入 已完成/已销项 时写入，退回整改中时清空。
     * 画像「整改时效」按这一列判按期，不能用 updated_at 代理（任何字段改动都会刷新它）。
     */
    private Date doneAt;

    /**
     * 状态(整改中/待复审/已完成/已销项)
     * 注：实体原注释写的「已超期」全系统无写入方，实际取值以 biz-ui.ts 码值表为准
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
