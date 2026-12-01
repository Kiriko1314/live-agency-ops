package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 主播资质证照对象 t_anchor_cert
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_anchor_cert")
public class AnchorCert extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 证照ID
     */
    @TableId(value = "cert_id")
    private Long certId;

    /**
     * 主播ID(→t_anchor)
     */
    private Long anchorId;

    /**
     * 证照类型(身份证/行业资质/平台认证)
     */
    private String certType;

    /**
     * 证照编号
     */
    private String certNo;

    /**
     * 签发日期
     */
    private Date issueDate;

    /**
     * 到期日期
     */
    private Date expireDate;

    /**
     * 到期提醒是否已发 0否 1是
     */
    private Long remindFlag;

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
