package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 法规条款库对象 t_law_clause
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_law_clause")
public class LawClause extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 法条ID
     */
    @TableId(value = "clause_id")
    private Long clauseId;

    /**
     * 法规名称
     */
    private String lawName;

    /**
     * 条款号
     */
    private String articleNo;

    /**
     * 条款全文
     */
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
     * 逻辑删除 0否 1是
     */
    private Long deleted;


}
