const axios = require('axios');

// 先登录获取token
const loginData = {
  username: 'admin',
  password: 'admin123'
};

axios.post('http://localhost:8080/api/user/login', loginData)
  .then(loginResponse => {
    console.log('登录成功:', loginResponse.data);
    
    // 使用登录成功的token获取用户列表
    axios.get('http://localhost:8080/api/user/list?page=1&limit=10')
      .then(response => {
        console.log('用户列表响应:', response.data);
      })
      .catch(error => {
        console.error('用户列表错误:', error.response ? error.response.data : error.message);
      });
  })
  .catch(error => {
    console.error('登录错误:', error.response ? error.response.data : error.message);
  });