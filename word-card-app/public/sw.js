const CACHE_NAME = 'word-card-app-v1';
const urlsToCache = [
  '/',
  '/index.html',
  '/bundle.js'
];

self.addEventListener('install', event => {
  // 预缓存所有重要资源
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then(cache => {
        console.log('Opened cache');
        return cache.addAll(urlsToCache).catch(error => {
          console.error('Failed to cache:', error);
        });
      })
  );
});

self.addEventListener('fetch', event => {
  // 只缓存同源的HTTP/HTTPS请求，忽略chrome-extension等特殊协议
  if (!event.request.url.startsWith('http')) {
    return;
  }

  event.respondWith(
    caches.match(event.request)
      .then(response => {
        // 如果缓存中有响应，直接返回
        if (response) {
          return response;
        }
        
        // 否则发起网络请求
        return fetch(event.request).then(response => {
          // 检查是否是有效响应
          if (!response || response.status !== 200 || response.type !== 'basic') {
            return response;
          }
          
          // 克隆响应，因为response是流只能被消费一次
          const responseToCache = response.clone();
          
          caches.open(CACHE_NAME)
            .then(cache => {
              // 确保只缓存HTTP/HTTPS请求
              if (event.request.url.startsWith('http')) {
                cache.put(event.request, responseToCache);
              }
            });
            
          return response;
        }).catch(() => {
          // 如果获取失败，返回缓存的页面
          if (event.request.mode === 'navigate') {
            return caches.match('/index.html');
          }
        });
      })
    );
});

self.addEventListener('activate', event => {
  const cacheWhitelist = [CACHE_NAME];
  
  event.waitUntil(
    caches.keys().then(cacheNames => {
      return Promise.all(
        cacheNames.map(cacheName => {
          if (cacheWhitelist.indexOf(cacheName) === -1) {
            return caches.delete(cacheName);
          }
        })
      );
    })
  );
});