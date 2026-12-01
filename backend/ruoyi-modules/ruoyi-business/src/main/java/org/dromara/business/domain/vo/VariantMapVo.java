package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.VariantMap;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 变体映射视图对象 t_variant_map
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = VariantMap.class)
public class VariantMapVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 映射ID
     */
    @ExcelProperty(value = "映射ID")
    private Long mapId;

    /**
     * 变体形式(谐音/拼音/拆字/emoji写法)
     */
    @ExcelProperty(value = "变体形式(谐音/拼音/拆字/emoji写法)")
    private String variantForm;

    /**
     * 还原标准形式
     */
    @ExcelProperty(value = "还原标准形式")
    private String standardForm;

    /**
     * 种类(谐音/拼音/拆字/emoji)
     */
    @ExcelProperty(value = "种类(谐音/拼音/拆字/emoji)")
    private String kind;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createdAt;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updatedAt;

    /**
     * 逻辑删除 0否 1是
     */
    @ExcelProperty(value = "逻辑删除 0否 1是")
    private Long deleted;


}
