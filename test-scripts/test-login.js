// 测试登录API
const loginData = {
  username: 'admin',
  password: 'admin123'
};

fetch('http://localhost:8080/api/user/login', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify(loginData)
})
.then(response => response.json())
.then(data => {
  console.log('登录响应:', data);
})
.catch(error => {
  console.error('登录错误:', error);
});