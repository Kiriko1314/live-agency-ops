package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 处罚案例库对象 t_law_case
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_law_case")
public class LawCase extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 案例ID
     */
    @TableId(value = "case_id")
    private Long caseId;

    /**
     * 依据法条ID(→t_law_clause)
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
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}
