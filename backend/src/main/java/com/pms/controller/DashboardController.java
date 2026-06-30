package com.pms.controller;

import com.pms.common.Result;
import com.pms.entity.Project;
import com.pms.service.FileRecordService;
import com.pms.service.ProjectService;
import com.pms.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @Autowired
    private FileRecordService fileRecordService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        log.info("获取仪表盘统计数据");
        
        Map<String, Object> stats = new HashMap<>();
        
        // 项目统计
        long totalProjects = projectService.count();
        stats.put("totalProjects", totalProjects);
        
        // 用户统计
        long totalUsers = userService.count();
        stats.put("totalUsers", totalUsers);
        
        // 文件统计
        long totalFiles = fileRecordService.count();
        stats.put("totalFiles", totalFiles);
        
        // 项目状态分布
        List<Project> allProjects = projectService.list();
        Map<Integer, Long> statusDistribution = allProjects.stream()
                .collect(Collectors.groupingBy(Project::getStatus, Collectors.counting()));
        
        stats.put("draftProjects", statusDistribution.getOrDefault(0, 0L));
        stats.put("activeProjects", statusDistribution.getOrDefault(1, 0L));
        stats.put("completedProjects", statusDistribution.getOrDefault(2, 0L));
        stats.put("archivedProjects", statusDistribution.getOrDefault(3, 0L));
        
        // 项目类型分布
        Map<String, Long> typeDistribution = allProjects.stream()
                .collect(Collectors.groupingBy(p -> p.getType() != null ? p.getType() : "other", Collectors.counting()));
        stats.put("projectTypeDistribution", typeDistribution);
        
        // 最新项目列表（前5个）
        List<Project> recentProjects = allProjects.stream()
                .limit(5)
                .collect(Collectors.toList());
        stats.put("recentProjects", recentProjects);
        
        return Result.success(stats);
    }
}
