package org.dromara.business.domain.bo;

import org.dromara.business.domain.OrderGoods;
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
 * 商单商品业务对象 t_order_goods
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = OrderGoods.class, reverseConvertGenerate = false)
public class OrderGoodsBo extends BaseEntity {

    /**
     * 商单商品ID
     */
    @NotNull(message = "商单商品ID不能为空", groups = { EditGroup.class })
    private Long goodsId;

    /**
     * 商单ID
     */
    @NotNull(message = "商单ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long orderId;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String goodsName;

    /**
     * 商品类目
     */
    private String category;

    /**
     * 预检状态
     */
    @NotBlank(message = "预检状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String precheckStatus;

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
