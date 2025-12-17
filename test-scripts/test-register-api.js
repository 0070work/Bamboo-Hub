const axios = require('axios');

// 测试注册API
const registerData = {
  username: 'testuser',
  password: 'test123',
  realName: '测试用户',
  email: 'test@example.com',
  phone: '13800138009'
};

axios.post('http://localhost:8080/api/user/register', registerData)
  .then(response => {
    console.log('注册成功:', response.data);
  })
  .catch(error => {
    console.error('注册失败:', error.response ? error.response.data : error.message);
  });