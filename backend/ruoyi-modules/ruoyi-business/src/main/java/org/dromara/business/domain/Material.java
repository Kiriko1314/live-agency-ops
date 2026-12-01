package org.dromara.business.domain;

import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serial;

/**
 * 内容素材对象 t_material
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_material")
public class Material extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 素材ID
     */
    @TableId(value = "material_id")
    private Long materialId;

    /**
     * 归属主播(→t_anchor)
     * 注：原注释写的「提交人(→t_user)」与数据实际不符——133 条素材的 owner_id 全部命中
     *     t_anchor.anchor_id（AnalysisMapper 也是按 anchor 关联取主播名），画像维度同样按主播聚合。
     */
    private Long ownerId;

    /**
     * 类型(文案/话术)
     */
    private String type;

    /**
     * 素材正文
     */
    private String content;

    /**
     * 版本号
     */
    @Version
    private Long version;

    /**
     * SimHash指纹(64位)
     */
    private Long simhash;

    /**
     * 审核状态(未提交/待初审/待复核/待审批/已归档/已驳回)
     */
    private String reviewStatus;

    /**
     * 合规自检结果(operator 送审前自检产出)
     */
    private String selfCheckResult;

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
