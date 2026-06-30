package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.common.PageResult;
import com.pms.dto.ProjectDTO;
import com.pms.dto.ProjectQueryDTO;
import com.pms.entity.Project;

/**
 * 项目服务接口
 */
public interface ProjectService extends IService<Project> {

    /**
     * 分页查询项目
     */
    PageResult<Project> queryPage(ProjectQueryDTO query);

    /**
     * 创建项目
     */
    Project createProject(ProjectDTO dto);

    /**
     * 更新项目
     */
    Project updateProject(Long id, ProjectDTO dto);

    /**
     * 删除项目
     */
    void deleteProject(Long id);

    /**
     * 获取项目详情
     */
    Project getProjectById(Long id);

    /**
     * 生成项目编码
     */
    String generateCode();
}
