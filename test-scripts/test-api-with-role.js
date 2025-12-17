const axios = require('axios');

// 先登录获取用户信息
const loginData = {
  username: 'admin',
  password: 'admin123'
};

axios.post('http://localhost:8080/api/user/login', loginData)
  .then(loginResponse => {
    console.log('登录成功:', loginResponse.data);
    
    // 使用登录成功的用户信息访问用户列表
    // 注意：在实际前端应用中，我们会将用户信息存储在localStorage中
    // 后端通过检查用户角色来决定是否允许访问
    axios.get('http://localhost:8080/api/user/list?page=1&limit=10')
      .then(response => {
        console.log('用户列表响应:', response.data);
      })
      .catch(error => {
        console.error('用户列表错误:', error.response ? error.response.data : error.message);
        if (error.response) {
          console.error('错误状态码:', error.response.status);
        }
      });
  })
  .catch(error => {
    console.error('登录错误:', error.response ? error.response.data : error.message);
  });