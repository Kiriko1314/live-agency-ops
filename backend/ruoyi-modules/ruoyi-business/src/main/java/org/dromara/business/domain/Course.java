package org.dromara.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 培训课程目录对象 t_course
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
@Data
@TableName("t_course")
public class Course {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    /** 必修/选修 */
    private String type;

    private Integer durationMin;

    private Integer required;

    private Integer passScore;

    private String cover;

    private String description;

    private Date createdAt;
}