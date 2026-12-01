const TokenKey = 'Admin-Token';

// 登录态按窗口隔离：sessionStorage 只在当前标签页/窗口内有效，
// 同一浏览器开多个窗口可分别登录不同角色，互不顶号（刷新本窗口仍保留）
const tokenStorage = useStorage<null | string>(TokenKey, null, sessionStorage);

export const getToken = () => tokenStorage.value;

export const setToken = (access_token: string) => (tokenStorage.value = access_token);

export const removeToken = () => (tokenStorage.value = null);
