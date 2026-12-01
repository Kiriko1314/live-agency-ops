package org.dromara.business.domain.bo;

import org.dromara.business.domain.Profile;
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
 * 主播合规画像业务对象 t_profile
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Profile.class, reverseConvertGenerate = false)
public class ProfileBo extends BaseEntity {

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { EditGroup.class })
    private Long anchorId;

    /**
     * 综合合规分
     */
    @NotNull(message = "综合合规分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long totalScore;

    /**
     * 内容违规维度分
     */
    @NotNull(message = "内容违规维度分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long dimViolation;

    /**
     * 整改时效维度分
     */
    @NotNull(message = "整改时效维度分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long dimRectify;

    /**
     * 复核推翻维度分
     */
    @NotNull(message = "复核推翻维度分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long dimOverturn;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
