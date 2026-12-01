package org.dromara.business.domain.bo;

import org.dromara.business.domain.GoodsPrecheck;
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
 * 商品合规预检记录业务对象 t_goods_precheck
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GoodsPrecheck.class, reverseConvertGenerate = false)
public class GoodsPrecheckBo extends BaseEntity {

    /**
     * 预检记录ID
     */
    @NotNull(message = "预检记录ID不能为空", groups = { EditGroup.class })
    private Long precheckId;

    /**
     * 商单商品ID
     */
    @NotNull(message = "商单商品ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long goodsId;

    /**
     * 预检结果
     */
    @NotBlank(message = "预检结果不能为空", groups = { AddGroup.class, EditGroup.class })
    private String result;

    /**
     * 不通过原因/禁排理由
     */
    private String blocker;

    /**
     * 预检人
     */
    private Long checkerId;

    /**
     * 预检时间
     */
    private Date checkedAt;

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
