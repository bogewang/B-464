package com.pms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 项目DTO
 */
@Data
public class ProjectDTO {

    private Long id;

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称不能超过100个字符")
    private String name;

    @NotBlank(message = "所属公司不能为空")
    @Size(max = 100, message = "所属公司不能超过100个字符")
    private String company;

    @NotBlank(message = "负责人不能为空")
    @Size(max = 50, message = "负责人不能超过50个字符")
    private String manager;

    @NotBlank(message = "项目类型不能为空")
    private String type;

    @Size(max = 500, message = "项目描述不能超过500个字符")
    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal budget;

    @Size(max = 200, message = "项目地点不能超过200个字符")
    private String location;

    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String contactPhone;

    @Size(max = 100, message = "联系邮箱不能超过100个字符")
    private String contactEmail;

    private Integer priority;

    private Integer status;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
