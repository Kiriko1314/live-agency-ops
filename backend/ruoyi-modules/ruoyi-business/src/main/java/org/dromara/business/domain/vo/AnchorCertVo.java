package org.dromara.business.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.business.domain.AnchorCert;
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
 * 主播资质证照视图对象 t_anchor_cert
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AnchorCert.class)
public class AnchorCertVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 证照ID
     */
    @ExcelProperty(value = "证照ID")
    private Long certId;

    /**
     * 主播ID(→t_anchor)
     */
    @ExcelProperty(value = "主播ID(→t_anchor)")
    private Long anchorId;

    /**
     * 证照类型(身份证/行业资质/平台认证)
     */
    @ExcelProperty(value = "证照类型(身份证/行业资质/平台认证)")
    private String certType;

    /**
     * 证照编号
     */
    @ExcelProperty(value = "证照编号")
    private String certNo;

    /**
     * 签发日期
     */
    @ExcelProperty(value = "签发日期")
    private Date issueDate;

    /**
     * 到期日期
     */
    @ExcelProperty(value = "到期日期")
    private Date expireDate;

    /**
     * 到期提醒是否已发 0否 1是
     */
    @ExcelProperty(value = "到期提醒是否已发 0否 1是")
    private Long remindFlag;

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
