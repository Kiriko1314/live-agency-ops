package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 操作日志轻量映射（只读，供业务侧操作审计页使用）
 *
 * @author zhaohaibo
 * @date 2026-11-09
 */
@Data
@TableName("sys_oper_log")
public class OperLogLite {

    @TableId(value = "oper_id")
    private Long operId;

    private String title;

    private Integer businessType;

    private String operName;

    private String deptName;

    private String operUrl;

    private String requestMethod;

    private String operParam;

    private String jsonResult;

    private Integer status;

    private String errorMsg;

    private Date operTime;

    private Long costTime;
}
