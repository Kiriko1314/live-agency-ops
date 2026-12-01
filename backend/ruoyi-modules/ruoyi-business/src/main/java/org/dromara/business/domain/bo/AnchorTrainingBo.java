package org.dromara.business.domain.bo;

import org.dromara.business.domain.AnchorTraining;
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
 * 主播培训考核记录业务对象 t_anchor_training
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = AnchorTraining.class, reverseConvertGenerate = false)
public class AnchorTrainingBo extends BaseEntity {

    /**
     * 培训记录ID
     */
    @NotNull(message = "培训记录ID不能为空", groups = { EditGroup.class })
    private Long trainingId;

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long anchorId;

    /**
     * 培训主题
     */
    @NotBlank(message = "培训主题不能为空", groups = { AddGroup.class, EditGroup.class })
    private String theme;

    /**
     * 培训日期
     */
    @NotNull(message = "培训日期不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date trainDate;

    /**
     * 讲师/组织人
     */
    private String trainer;

    /**
     * 考核结果
     */
    private String result;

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
