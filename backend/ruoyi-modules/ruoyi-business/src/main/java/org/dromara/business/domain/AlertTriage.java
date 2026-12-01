package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 预警分诊闭环覆盖对象 t_alert_triage
 * 预警本身为派生视图(证照/合同/整改到期)，分诊状态独立存储，键=kind+source_id
 *
 * @author zhaohaibo
 * @date 2026-11-13
 */
@Data
@TableName("t_alert_triage")
public class AlertTriage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分诊ID
     */
    @TableId(value = "triage_id")
    private Long triageId;

    /**
     * 预警类型 cert/contract/rectify
     */
    private String kind;

    /**
     * 来源ID(证照/合同/整改)
     */
    private Long sourceId;

    /**
     * 状态 new/triaged/assigned/closed
     */
    private String status;

    /**
     * 指派角色 operator/rechecker
     */
    private String assigneeRole;

    /**
     * 指派人ID
     */
    private Long assigneeId;

    /**
     * 分诊/指派备注
     */
    private String note;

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