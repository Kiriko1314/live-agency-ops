package org.dromara.business.domain.bo;

import org.dromara.business.domain.LawClause;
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
 * 法规条款库业务对象 t_law_clause
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = LawClause.class, reverseConvertGenerate = false)
public class LawClauseBo extends BaseEntity {

    /**
     * 法条ID
     */
    @NotNull(message = "法条ID不能为空", groups = { EditGroup.class })
    private Long clauseId;

    /**
     * 法规名称
     */
    @NotBlank(message = "法规名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String lawName;

    /**
     * 条款号
     */
    private String articleNo;

    /**
     * 条款全文
     */
    @NotBlank(message = "条款全文不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fullText;

    /**
     * 适用违规类别
     */
    private String category;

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
