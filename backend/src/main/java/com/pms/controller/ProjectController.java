package com.pms.controller;

import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.dto.ProjectDTO;
import com.pms.dto.ProjectQueryDTO;
import com.pms.entity.Project;
import com.pms.service.ProjectService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 项目管理控制器
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

    @Autowired
    private ProjectService projectService;

    /**
     * 分页查询项目列表
     */
    @GetMapping
    public Result<PageResult<Project>> list(ProjectQueryDTO query) {
        log.info("查询项目列表: {}", query);
        PageResult<Project> result = projectService.queryPage(query);
        return Result.success(result);
    }

    /**
     * 获取项目详情
     */
    @GetMapping("/{id}")
    public Result<Project> getById(@PathVariable Long id) {
        log.info("获取项目详情: id={}", id);
        Project project = projectService.getProjectById(id);
        return Result.success(project);
    }

    /**
     * 创建项目
     */
    @PostMapping
    public Result<Project> create(@Valid @RequestBody ProjectDTO dto) {
        log.info("创建项目: {}", dto);
        Project project = projectService.createProject(dto);
        return Result.success("项目创建成功", project);
    }

    /**
     * 更新项目
     */
    @PutMapping("/{id}")
    public Result<Project> update(@PathVariable Long id, @Valid @RequestBody ProjectDTO dto) {
        log.info("更新项目: id={}, dto={}", id, dto);
        Project project = projectService.updateProject(id, dto);
        return Result.success("项目更新成功", project);
    }

    /**
     * 删除项目
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除项目: id={}", id);
        projectService.deleteProject(id);
        return Result.success("项目删除成功", null);
    }

    /**
     * 获取所有项目（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<java.util.List<Project>> listAll() {
        log.info("获取所有项目");
        return Result.success(projectService.list());
    }
}
