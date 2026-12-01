package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 变体映射对象 t_variant_map
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_variant_map")
public class VariantMap extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 映射ID
     */
    @TableId(value = "map_id")
    private Long mapId;

    /**
     * 变体形式(谐音/拼音/拆字/emoji写法)
     */
    private String variantForm;

    /**
     * 还原标准形式
     */
    private String standardForm;

    /**
     * 种类(谐音/拼音/拆字/emoji)
     */
    private String kind;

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
