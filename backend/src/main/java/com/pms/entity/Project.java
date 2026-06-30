package com.pms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * 项目实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_project")
public class Project extends BaseEntity {

    /**
     * 项目名称
     */
    private String name;

    /**
     * 所属公司
     */
    private String company;

    /**
     * 负责人
     */
    private String manager;

    /**
     * 项目类型 research-研发 construction-建设 consulting-咨询 other-其他
     */
    private String type;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 项目预算
     */
    private BigDecimal budget;

    /**
     * 项目地点
     */
    private String location;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 优先级 1-低 2-中 3-高
     */
    private Integer priority;

    /**
     * 项目状态 0-草稿 1-进行中 2-已完成 3-已归档
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
