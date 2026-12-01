package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 场次排品对象 t_selection_plan
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@Data
@TableName("t_selection_plan")
public class SelectionPlan {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long productId;

    /** 出场顺序 */
    private Integer seq;

    /** 讲解时长(分钟) */
    private Integer slotMinutes;

    private String scriptText;

    /** 待讲/已讲/跳过 */
    private String status;

    private Date createdAt;
}