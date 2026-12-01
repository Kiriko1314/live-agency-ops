import type { Router } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/modules/user';

/** 当前角色是否注册了该页面路由 */
export function hasRoute(router: Router, path?: string): boolean {
  if (!path) return false;
  const resolved = router.resolve(path);
  // 注意：根路由里注册了 /:pathMatch(.*)* 的 404 兜底，未命中的地址也会 matched，
  // 必须排除它，否则“检查 matched 长度”会把所有不存在的页面都判成可访问。
  return resolved.matched.length > 0 && !resolved.matched.some((r) => String(r.path).includes(':pathMatch'));
}

/** 按候选顺序取当前角色实际可访问的第一个入口 */
export function firstRoute(router: Router, paths: string[]): string {
  return paths.find((p) => hasRoute(router, p)) || '';
}

/** 可跳转判断：兼容带查询串的地址，如 /liveOps/room?sessionId=1 */
export function canOpen(router: Router, path?: string): boolean {
  if (!path) return false;
  return hasRoute(router, String(path).split('?')[0]);
}

/** 过滤当前角色无法访问的操作按钮，避免出现点了只弹提示的死入口 */
export function availableActions<T extends { path?: string }>(router: Router, actions: T[]): T[] {
  return actions.filter((a) => canOpen(router, a.path));
}

/**
 * 统一跳转：先确认当前角色已注册该路由，避免动态菜单裁剪后直接 404。
 * 返回 true 表示已经发起跳转。
 */
export function safePush(router: Router, path?: string, query?: Record<string, any>): boolean {
  if (!path) {
    ElMessage.warning('当前角色没有对应处理入口，请到角色工作台处理');
    return false;
  }
  if (!canOpen(router, path)) {
    ElMessage.warning('当前角色没有该页面的访问权限');
    return false;
  }
  router.push(query ? { path: String(path).split('?')[0], query } : path);
  return true;
}

/** 内容素材入口：操作员去素材页，经理去只读素材页，复核员去审查队列 */
export function materialBoardPath(router: Router): string {
  const roles = useUserStore().roles || [];
  if (roles.includes('operator') || roles.includes('admin') || roles.includes('superadmin')) {
    return firstRoute(router, ['/liveOps/materials', '/operationManage/materialRo']);
  }
  if (roles.includes('rechecker')) {
    return firstRoute(router, ['/complianceCenter/workbench', '/complianceCenter/rectify']);
  }
  return firstRoute(router, ['/operationManage/materialRo', '/liveOps/materials']);
}

/** 预警入口：操作员没有预警中心权限时退到我的待办 */
export function alertsBoardPath(router: Router): string {
  return firstRoute(router, ['/liveOps/alerts', '/mine/todo']);
}

/** 整改入口：操作员走素材修改，复核员/经理走整改看板 */
export function rectifyBoardPath(router: Router): string {
  return firstRoute(router, ['/complianceCenter/rectify', '/liveOps/materials', '/mine/todo']);
}

/**
 * 合规驾驶舱里的概念节点在部分角色下没有同名页面，
 * 这里按角色退到语义最接近的可访问页面，避免指向未注册路由。
 */
export function compliancePath(router: Router, path: string): string {
  switch (path) {
    case '/liveOps/materials':
      return materialBoardPath(router);
    case '/complianceCenter/workbench':
      return firstRoute(router, [
        '/complianceCenter/workbench',
        '/complianceCenter/rectify',
        '/complianceCenter/violation'
      ]);
    case '/complianceCenter/dashboard':
      return firstRoute(router, ['/complianceCenter/dashboard', '/complianceCenter/violationAnalysis']);
    case '/complianceCenter/rule':
      return firstRoute(router, ['/complianceCenter/rule', '/complianceCenter/violation']);
    case '/complianceCenter/rectify':
      return rectifyBoardPath(router);
    default:
      return path;
  }
}