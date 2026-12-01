package org.dromara.business.domain.bo;

import org.dromara.business.domain.Order;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 商单业务对象 t_order
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Order.class, reverseConvertGenerate = false)
public class OrderBo extends BaseEntity {

    /**
     * 商单ID
     */
    @NotNull(message = "商单ID不能为空", groups = { EditGroup.class })
    private Long orderId;

    /**
     * 商单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long clientId;

    /**
     * 商单品类
     */
    private String category;

    /**
     * 商单金额
     */
    @NotNull(message = "商单金额不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long amount;

    /**
     * 成本(毛利=金额-成本)
     */
    private Long cost;

    /**
     * 期望档期起
     */
    private Date expectStart;

    /**
     * 评审状态
     */
    @NotBlank(message = "评审状态不能为空", groups = { AddGroup.class, EditGroup.class })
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
     * 逻辑删除
     */
    private Long deleted;


}
