package com.pms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class Permission extends BaseEntity {

    private String name;

    private String type;

    private String path;

    private String icon;

    private Long parentId;

    private Integer sort;

    private Integer status;

    @TableField(exist = false)
    private List<Permission> children;
}
