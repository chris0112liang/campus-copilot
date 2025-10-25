/**
 * 路由元信息
 */
export interface RouteMeta {
  /** 标题 */
  title: string
  /** 图标 */
  icon?: string
  /** 是否缓存 */
  keepAlive?: boolean
  /** 是否隐藏 */
  hidden?: boolean
  /** 权限标识 */
  permission?: string
}

/**
 * 菜单树形结构VO (用于前端路由生成)
 */
export interface MenuTreeVO {
  /** 菜单ID */
  id: number
  /** 菜单名称 */
  menuName: string
  /** 父菜单ID */
  parentId: number
  /** 路由路径 */
  path: string
  /** 组件路径 */
  component?: string
  /** 菜单图标 */
  icon?: string
  /** 菜单类型：1目录，2菜单，3按钮 */
  type: 1 | 2 | 3
  /** 权限标识 */
  perms?: string
  /** 显示顺序 */
  orderNum: number
  /** 菜单状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 子菜单列表 */
  children?: MenuTreeVO[]
  /** 是否有子菜单 */
  hasChildren?: boolean
  /** 路由名称（用于前端路由） */
  name?: string
  /** 路由元信息 */
  meta?: RouteMeta
}
