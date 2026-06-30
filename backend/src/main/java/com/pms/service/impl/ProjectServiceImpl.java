package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.ErrorCode;
import com.pms.common.PageResult;
import com.pms.dto.ProjectDTO;
import com.pms.dto.ProjectQueryDTO;
import com.pms.entity.Project;
import com.pms.exception.BusinessException;
import com.pms.mapper.ProjectMapper;
import com.pms.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 项目服务实现
 */
@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    @Override
    public PageResult<Project> queryPage(ProjectQueryDTO query) {
        log.info("查询项目列表: {}", query);

        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();

        // 项目名称模糊查询
        if (StringUtils.hasText(query.getName())) {
            wrapper.like(Project::getName, query.getName());
        }
        // 所属公司模糊查询
        if (StringUtils.hasText(query.getCompany())) {
            wrapper.like(Project::getCompany, query.getCompany());
        }
        // 负责人模糊查询
        if (StringUtils.hasText(query.getManager())) {
            wrapper.like(Project::getManager, query.getManager());
        }
        // 项目类型
        if (StringUtils.hasText(query.getType())) {
            wrapper.eq(Project::getType, query.getType());
        }
        // 项目状态
        if (query.getStatus() != null) {
            wrapper.eq(Project::getStatus, query.getStatus());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Project::getCreateTime);

        Page<Project> page = new Page<>(query.getPageNum(), query.getPageSize());
        Page<Project> result = this.page(page, wrapper);

        log.info("查询到 {} 条项目记录", result.getTotal());
        return PageResult.of(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Project createProject(ProjectDTO dto) {
        log.info("创建项目: {}", dto.getName());

        // 检查项目名称是否重复
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getName, dto.getName());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ErrorCode.PROJECT_ALREADY_EXIST, "项目名称已存在");
        }

        Project project = new Project();
        BeanUtils.copyProperties(dto, project);

        // 生成项目编码
        project.setCode(generateCode());

        // 默认状态为草稿
        if (project.getStatus() == null) {
            project.setStatus(0);
        }
        // 默认优先级为中
        if (project.getPriority() == null) {
            project.setPriority(2);
        }

        this.save(project);
        log.info("项目创建成功: id={}, code={}", project.getId(), project.getCode());

        return project;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Project updateProject(Long id, ProjectDTO dto) {
        log.info("更新项目: id={}", id);

        Project project = this.getById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_EXIST);
        }

        // 检查项目名称是否重复（排除自身）
        if (StringUtils.hasText(dto.getName()) && !dto.getName().equals(project.getName())) {
            LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Project::getName, dto.getName());
            wrapper.ne(Project::getId, id);
            if (this.count(wrapper) > 0) {
                throw new BusinessException(ErrorCode.PROJECT_ALREADY_EXIST, "项目名称已存在");
            }
        }

        BeanUtils.copyProperties(dto, project, "id", "code");
        this.updateById(project);

        log.info("项目更新成功: id={}", id);
        return project;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id) {
        log.info("删除项目: id={}", id);

        Project project = this.getById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_EXIST);
        }

        this.removeById(id);
        log.info("项目删除成功: id={}", id);
    }

    @Override
    public Project getProjectById(Long id) {
        Project project = this.getById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_EXIST);
        }
        return project;
    }

    @Override
    public String generateCode() {
        // 生成格式: PRJ + 年月日 + 4位序号
        String prefix = "PRJ" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询当天最大编码
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Project::getCode, prefix);
        wrapper.orderByDesc(Project::getCode);
        wrapper.last("LIMIT 1");
        
        Project lastProject = this.getOne(wrapper);
        
        int seq = 1;
        if (lastProject != null && lastProject.getCode() != null) {
            String lastCode = lastProject.getCode();
            if (lastCode.length() >= prefix.length() + 4) {
                try {
                    seq = Integer.parseInt(lastCode.substring(prefix.length())) + 1;
                } catch (NumberFormatException e) {
                    // 忽略解析错误
                }
            }
        }
        
        return prefix + String.format("%04d", seq);
    }
}
