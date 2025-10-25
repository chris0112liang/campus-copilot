package com.smartcampus.common.model.vo;

import lombok.Data;
import java.util.List;

/**
 * 菜单树形结构VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于前端菜单树展示，包含children字段支持树形结构
 */
@Data
public class MenuTreeVO {

    /**
     * 菜单ID
     */
    private Long id;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 菜单类型（1-目录，2-菜单，3-按钮）
     */
    private Integer type;

    /**
     * 权限标识
     */
    private String perms;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 菜单状态（0-禁用，1-启用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 子菜单列表
     */
    private List<MenuTreeVO> children;

    /**
     * 是否有子菜单
     */
    private Boolean hasChildren;

    /**
     * 路由名称（用于前端路由）
     */
    private String name;

    /**
     * 路由元信息
     */
    private RouteMeta meta;

    /**
     * 路由元信息内部类
     */
    @Data
    public static class RouteMeta {
        private String title;
        private String icon;
        private Boolean keepAlive;
        private Boolean hidden;
        private String permission;

        public RouteMeta(String title, String icon) {
            this.title = title;
            this.icon = icon;
            this.keepAlive = true;
            this.hidden = false;
        }
    }

    /**
     * 获取路由名称（从路径中提取）
     */
    public String getName() {
        if (name != null) {
            return name;
        }
        if (path != null && !path.isEmpty()) {
            String[] parts = path.split("/");
            return parts[parts.length - 1];
        }
        return null;
    }

    /**
     * 获取路由元信息
     */
    public RouteMeta getMeta() {
        if (meta == null) {
            meta = new RouteMeta(menuName, icon);
        }
        if (perms != null && !perms.isEmpty()) {
            meta.setPermission(perms);
        }
        return meta;
    }

    /**
     * 判断是否有子菜单
     */
    public Boolean getHasChildren() {
        if (hasChildren != null) {
            return hasChildren;
        }
        return children != null && !children.isEmpty();
    }
}