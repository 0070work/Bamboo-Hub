import axios from 'axios';

// 创建axios实例
const service = axios.create({
  // 使用相对路径，通过 Vue CLI 代理转发到后端
  baseURL: '/api',
  // 请求超时时间
  timeout: 5000,
  // 允许跨域携带 Cookie（用于 Session）
  withCredentials: true,
});

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 在发送请求之前做些什么
    // 从sessionStorage获取用户信息（会话级别，关闭浏览器后清除）
    const userStr = sessionStorage.getItem('user');
    if (userStr) {
      const user = JSON.parse(userStr);
      // 添加认证头，使用简单的Bearer token方案
      // 由于后端没有实现JWT，我们使用用户ID作为简单token
      config.headers['Authorization'] = 'Bearer ' + user.id;
    }
    return config;
  },
  (error) => {
    // 对请求错误做些什么
    console.log(error);
    return Promise.reject(error);
  },
);

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    // 对响应数据做点什么
    return response.data;
  },
  (error) => {
    // 对响应错误做点什么
    console.log('err' + error);
    return Promise.reject(error);
  },
);

export default service;
