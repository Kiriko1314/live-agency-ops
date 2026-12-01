package org.dromara.business.domain.bo;

import org.dromara.business.domain.LawCase;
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
 * 处罚案例库业务对象 t_law_case
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = LawCase.class, reverseConvertGenerate = false)
public class LawCaseBo extends BaseEntity {

    /**
     * 案例ID
     */
    @NotNull(message = "案例ID不能为空", groups = { EditGroup.class })
    private Long caseId;

    /**
     * 依据法条ID
     */
    private Long clauseId;

    /**
     * 处罚机关
     */
    private String authority;

    /**
     * 处罚文书编号
     */
    private String penaltyDocNo;

    /**
     * 案例摘要
     */
    private String summary;

    /**
     * 公布日期
     */
    private Date publishDate;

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
