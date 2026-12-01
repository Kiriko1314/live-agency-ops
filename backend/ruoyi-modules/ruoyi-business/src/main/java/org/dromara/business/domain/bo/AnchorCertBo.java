package org.dromara.business.domain.bo;

import org.dromara.business.domain.AnchorCert;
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
 * 主播资质证照业务对象 t_anchor_cert
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = AnchorCert.class, reverseConvertGenerate = false)
public class AnchorCertBo extends BaseEntity {

    /**
     * 证照ID
     */
    @NotNull(message = "证照ID不能为空", groups = { EditGroup.class })
    private Long certId;

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long anchorId;

    /**
     * 证照类型
     */
    @NotBlank(message = "证照类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String certType;

    /**
     * 证照编号
     */
    private String certNo;

    /**
     * 签发日期
     */
    private Date issueDate;

    /**
     * 到期日期
     */
    private Date expireDate;

    /**
     * 到期已提醒
     */
    @NotNull(message = "到期已提醒不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long remindFlag;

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
