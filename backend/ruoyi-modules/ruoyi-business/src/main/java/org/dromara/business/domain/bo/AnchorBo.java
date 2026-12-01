package org.dromara.business.domain.bo;

import org.dromara.business.domain.Anchor;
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
 * 主播档案业务对象 t_anchor
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Anchor.class, reverseConvertGenerate = false)
public class AnchorBo extends BaseEntity {

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { EditGroup.class })
    private Long anchorId;

    /**
     * 姓名/艺名
     */
    @NotBlank(message = "姓名/艺名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 性别
     */
    @NotNull(message = "性别不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long gender;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 主要直播平台
     */
    private String platform;

    /**
     * 主类目
     */
    private String category;

    /**
     * 等级
     */
    @NotBlank(message = "等级不能为空", groups = { AddGroup.class, EditGroup.class })
    private String level;

    /**
     * 签约状态
     */
    @NotBlank(message = "签约状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String signStatus;

    /**
     * 合规分（新增时可不传，默认 100，由审查/整改事件自动扣减）
     */
    private Long riskScore;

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
