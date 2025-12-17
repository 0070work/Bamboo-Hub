const axios = require('axios');

// 测试登录API
const loginData = {
  username: 'admin',
  password: 'admin123'
};

console.log('正在测试登录API...');

axios.post('http://localhost:8085/api/user/login', loginData)
  .then(response => {
    console.log('登录成功!');
    console.log('响应数据:', response.data);
  })
  .catch(error => {
    console.error('登录失败:');
    if (error.response) {
      console.error('状态码:', error.response.status);
      console.error('响应头:', error.response.headers);
      console.error('响应数据:', error.response.data);
    } else if (error.request) {
      console.error('请求已发送但未收到响应:', error.request);
    } else {
      console.error('请求配置错误:', error.message);
    }
  });