const axios = require('axios');

// 直接访问用户列表，不进行登录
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