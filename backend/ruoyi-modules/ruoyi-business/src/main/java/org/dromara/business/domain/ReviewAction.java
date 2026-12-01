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
 * 复核动作流水 t_review_action
 *
 * @author zhaohaibo
 * @date 2026-11-17
 */
@Data
@TableName("t_review_action")
public class ReviewAction implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "action_id", type = IdType.AUTO)
    private Long actionId;

    private Long taskId;

    private Long materialId;

    /**
     * 接单/保存整改稿/上传附件/提交复核
     */
    private String action;

    private String detail;

    private Long actorId;

    private String actorName;

    private Date createdAt;

    @TableLogic
    private Long deleted;
}