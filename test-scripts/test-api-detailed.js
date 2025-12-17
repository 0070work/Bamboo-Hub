const axios = require('axios');

// 先登录获取用户信息
const loginData = {
  username: 'admin',
  password: 'admin123'
};

axios.post('http://localhost:8080/api/user/login', loginData)
  .then(loginResponse => {
    console.log('登录成功:', loginResponse.data);
    
    // 使用登录成功的用户信息直接访问用户列表（不需要JWT token，因为我们在前端存储了用户信息）
    axios.get('http://localhost:8080/api/user/list?page=1&limit=10')
      .then(response => {
        console.log('用户列表响应:', response.data);
      })
      .catch(error => {
        console.error('用户列表错误:', error.response ? error.response.data : error.message);
        if (error.response) {
          console.error('错误状态码:', error.response.status);
          console.error('错误头信息:', error.response.headers);
        }
      });
  })
  .catch(error => {
    console.error('登录错误:', error.response ? error.response.data : error.message);
  });