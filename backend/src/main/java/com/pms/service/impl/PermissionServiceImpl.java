package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.ErrorCode;
import com.pms.entity.Permission;
import com.pms.exception.BusinessException;
import com.pms.mapper.PermissionMapper;
import com.pms.service.PermissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    private static final Logger log = LoggerFactory.getLogger(PermissionServiceImpl.class);

    @Override
    public List<Permission> listAll() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Permission::getSort);
        return this.list(wrapper);
    }

    @Override
    public List<Permission> getMenuTree() {
        List<Permission> allMenus = baseMapper.findMenuPermissions();
        return buildTree(allMenus);
    }

    @Override
    public List<Permission> getPermissionsByRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Permission> allPermissions = baseMapper.findPermissionsByRoleIds(roleIds);
        return buildTree(allPermissions);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Permission createPermission(Permission permission) {
        log.info("创建权限: code={}, name={}", permission.getCode(), permission.getName());

        // 检查编码是否存在
        if (StringUtils.hasText(permission.getCode())) {
            LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Permission::getCode, permission.getCode());
            if (this.count(wrapper) > 0) {
                throw new BusinessException(ErrorCode.PERMISSION_NOT_EXIST, "权限编码已存在");
            }
        }

        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        if (permission.getSort() == null) {
            permission.setSort(0);
        }

        this.save(permission);
        log.info("权限创建成功: id={}", permission.getId());

        return permission;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Permission updatePermission(Long id, Permission permission) {
        log.info("更新权限: id={}", id);

        Permission existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.PERMISSION_NOT_EXIST);
        }

        // 检查编码是否重复
        if (StringUtils.hasText(permission.getCode()) && !permission.getCode().equals(existing.getCode())) {
            LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Permission::getCode, permission.getCode());
            wrapper.ne(Permission::getId, id);
            if (this.count(wrapper) > 0) {
                throw new BusinessException("权限编码已存在");
            }
        }

        permission.setId(id);
        this.updateById(permission);

        log.info("权限更新成功: id={}", id);
        return permission;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        log.info("删除权限: id={}", id);

        Permission permission = this.getById(id);
        if (permission == null) {
            throw new BusinessException(ErrorCode.PERMISSION_NOT_EXIST);
        }

        // 检查是否有子权限
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getParentId, id);
        if (this.count(wrapper) > 0) {
            throw new BusinessException("存在子权限，不能删除");
        }

        this.removeById(id);
        log.info("权限删除成功: id={}", id);
    }

    private List<Permission> buildTree(List<Permission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, List<Permission>> parentMap = permissions.stream()
                .collect(Collectors.groupingBy(p -> p.getParentId() != null ? p.getParentId() : 0L));

        List<Permission> roots = parentMap.getOrDefault(0L, new ArrayList<>());

        for (Permission root : roots) {
            root.setChildren(buildChildren(root.getId(), parentMap));
        }

        return roots;
    }

    private List<Permission> buildChildren(Long parentId, Map<Long, List<Permission>> parentMap) {
        List<Permission> children = parentMap.getOrDefault(parentId, new ArrayList<>());
        for (Permission child : children) {
            child.setChildren(buildChildren(child.getId(), parentMap));
        }
        return children.isEmpty() ? null : children;
    }
}
