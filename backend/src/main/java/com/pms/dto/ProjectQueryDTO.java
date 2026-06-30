package com.pms.dto;

import lombok.Data;

/**
 * 项目查询DTO
 */
@Data
public class ProjectQueryDTO {

    /**
     * 项目名称（模糊查询）
     */
    private String name;

    /**
     * 所属公司（模糊查询）
     */
    private String company;

    /**
     * 负责人（模糊查询）
     */
    private String manager;

    /**
     * 项目类型
     */
    private String type;

    /**
     * 项目状态
     */
    private Integer status;

    /**
     * 当前页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
