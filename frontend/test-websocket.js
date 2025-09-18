const WebSocket = require('ws');

// 创建两个WebSocket客户端模拟两个用户
const user1 = new WebSocket('ws://129.204.45.65/websocket-handler');
const user2 = new WebSocket('ws://129.204.45.65/websocket-handler');

console.log('正在连接WebSocket服务器...');

// 用户1事件处理
user1.on('open', function open() {
  console.log('用户1: 连接已建立');
  // 发送欢迎消息
  user1.send('你好，我是用户1!');
});

user1.on('message', function incoming(data) {
  console.log('用户1收到消息:', data.toString());
});

user1.on('close', function close() {
  console.log('用户1: 连接已关闭');
});

user1.on('error', function error(err) {
  console.log('用户1: 连接错误', err);
});

// 用户2事件处理
user2.on('open', function open() {
  console.log('用户2: 连接已建立');
  // 发送欢迎消息
  user2.send('你好，我是用户2!');
});

user2.on('message', function incoming(data) {
  console.log('用户2收到消息:', data.toString());
});

user2.on('close', function close() {
  console.log('用户2: 连接已关闭');
});

user2.on('error', function error(err) {
  console.log('用户2: 连接错误', err);
});

// 模拟聊天过程
setTimeout(() => {
  user1.send('用户1: 你好用户2！');
}, 2000);

setTimeout(() => {
  user2.send('用户2: 你好用户1！');
}, 3000);

setTimeout(() => {
  user1.send('用户1: 今天天气怎么样？');
}, 4000);

setTimeout(() => {
  user2.send('用户2: 天气很好，适合出去走走！');
}, 5000);

// 10秒后关闭连接
setTimeout(() => {
  user1.close();
  user2.close();
  console.log('聊天结束');
}, 10000);