package com.pms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class Permission extends BaseEntity {

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限类型 menu-菜单 button-按钮 api-接口
     */
    private String type;

    /**
     * 路径/URL
     */
    private String path;

    /**
     * 图标
     */
    private String icon;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}
