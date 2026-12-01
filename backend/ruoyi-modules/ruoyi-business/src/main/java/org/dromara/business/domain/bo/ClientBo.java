package org.dromara.business.domain.bo;

import org.dromara.business.domain.Client;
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
 * 客户业务对象 t_client
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Client.class, reverseConvertGenerate = false)
public class ClientBo extends BaseEntity {

    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空", groups = { EditGroup.class })
    private Long clientId;

    /**
     * 客户/品牌方名称
     */
    @NotBlank(message = "客户/品牌方名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String clientName;

    /**
     * 联系人
     */
    private String contact;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 客户等级
     */
    @NotBlank(message = "客户等级不能为空", groups = { AddGroup.class, EditGroup.class })
    private String level;

    /**
     * 信用状态
     */
    @NotBlank(message = "信用状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String creditStatus;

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
     * 逻辑删除
     */
    private Long deleted;


}
