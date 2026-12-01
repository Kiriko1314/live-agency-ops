package org.dromara.business.domain.bo;

import org.dromara.business.domain.ScoreDetail;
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
 * 画像评分明细(追加型)业务对象 t_score_detail
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ScoreDetail.class, reverseConvertGenerate = false)
public class ScoreDetailBo extends BaseEntity {

    /**
     * 明细ID
     */
    @NotNull(message = "明细ID不能为空", groups = { EditGroup.class })
    private Long detailId;

    /**
     * 主播ID
     */
    @NotNull(message = "主播ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long anchorId;

    /**
     * 事件类型
     */
    @NotBlank(message = "事件类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String eventType;

    /**
     * 分值变化
     */
    @NotNull(message = "分值变化不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long delta;

    /**
     * 来源ID(违规项/整改/标注ID)
     */
    private Long sourceId;

    /**
     * 发生时间
     */
    @NotNull(message = "发生时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date createdAt;


}
