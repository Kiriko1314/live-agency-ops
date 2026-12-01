import { useUserStore } from '@/store/modules/user';

/**
 * 直播提醒里的“整改闭环”入口按角色分流：
 * - 内容操作员：去内容素材修改话术（整改由运营侧发起）
 * - 其他角色（复核员/经理/管理员）：去整改任务看板；经理为只读视角
 */
export function rectifyEntry() {
  const userStore = useUserStore();
  const roles = userStore.roles || [];
  if (roles.includes('operator')) {
    return { label: '去修改素材', path: '/liveOps/materials' };
  }
  return { label: '去整改闭环', path: '/complianceCenter/rectify' };
}