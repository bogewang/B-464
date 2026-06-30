package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.ErrorCode;
import com.pms.dto.RoleDTO;
import com.pms.entity.Role;
import com.pms.exception.BusinessException;
import com.pms.mapper.RoleMapper;
import com.pms.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 角色服务实现
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private static final Logger log = LoggerFactory.getLogger(RoleServiceImpl.class);

    @Override
    public List<Role> listAll() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Role::getSort);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Role createRole(RoleDTO dto) {
        log.info("创建角色: code={}, name={}", dto.getCode(), dto.getName());

        // 检查编码是否存在
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getCode, dto.getCode());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ErrorCode.ROLE_ALREADY_EXIST, "角色编码已存在");
        }

        Role role = new Role();
        BeanUtils.copyProperties(dto, role);

        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        if (role.getSort() == null) {
            role.setSort(0);
        }

        this.save(role);
        log.info("角色创建成功: id={}", role.getId());

        return role;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Role updateRole(Long id, RoleDTO dto) {
        log.info("更新角色: id={}", id);

        Role role = this.getById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_EXIST);
        }

        // 检查编码是否重复
        if (StringUtils.hasText(dto.getCode()) && !dto.getCode().equals(role.getCode())) {
            LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Role::getCode, dto.getCode());
            wrapper.ne(Role::getId, id);
            if (this.count(wrapper) > 0) {
                throw new BusinessException(ErrorCode.ROLE_ALREADY_EXIST, "角色编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, role, "id");
        this.updateById(role);

        log.info("角色更新成功: id={}", id);
        return role;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        log.info("删除角色: id={}", id);

        Role role = this.getById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_EXIST);
        }

        // 不允许删除admin角色
        if ("admin".equals(role.getCode())) {
            throw new BusinessException("不允许删除管理员角色");
        }

        // 删除角色权限关联
        baseMapper.deleteRolePermissions(id);

        this.removeById(id);
        log.info("角色删除成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        log.info("分配权限: roleId={}, permissionIds={}", roleId, permissionIds);

        Role role = this.getById(roleId);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_EXIST);
        }

        // 删除原有权限
        baseMapper.deleteRolePermissions(roleId);

        // 添加新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            baseMapper.insertRolePermissions(roleId, permissionIds);
        }

        log.info("权限分配成功: roleId={}", roleId);
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return baseMapper.findPermissionIdsByRoleId(roleId);
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        return baseMapper.findRolesByUserId(userId);
    }
}
