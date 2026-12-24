// 離線支援：有網絡時取最新版本，沒有網絡或網絡太慢時使用已儲存的版本。
// 帳目儲存在 localStorage，不經這裏處理。
const CACHE = 'jausou-3';
const FILES = ['./', 'vue-3.3.4.js', 'manifest.json', 'icon-192.png', 'icon-512.png', 'icon-maskable-512.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(FILES.map(f => new Request(f, { cache: 'reload' })))).then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  // 同一網域可能有其他網站，只清理本 app 的舊快取
  e.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(k => k.startsWith('jausou-') && k !== CACHE).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});

const isFont = url => url.hostname === 'fonts.googleapis.com' || url.hostname === 'fonts.gstatic.com';
const keep = async (key, res) => { if (res.ok) await (await caches.open(CACHE)).put(key, res.clone()); return res; };

self.addEventListener('message', e => {
  const urls = (Array.isArray(e.data) ? e.data : []).filter(u => isFont(new URL(u)));
  e.waitUntil(Promise.all(urls.map(async u => { try { if (!await caches.match(u)) await keep(u, await fetch(u)); } catch (x) { /* 下次再試 */ } })));
});

self.addEventListener('fetch', e => {
  const url = new URL(e.request.url), home = new URL('./', self.registration.scope);
  if (e.request.method !== 'GET') return;
  if (e.request.mode === 'navigate') {
    if (url.pathname !== home.pathname && url.pathname !== home.pathname + 'index.html') return;
    const fresh = fetch(e.request.url, { cache: 'no-cache' }).then(res => keep(home.href, res));
    e.waitUntil(fresh.catch(() => {}));
    e.respondWith((async () => {
      const saved = await caches.match(home.href);
      if (!saved) return fresh;
      const slow = new Promise(done => setTimeout(done, 3000, saved));
      return Promise.race([fresh.then(res => res.ok ? res : saved, () => saved), slow]);
    })());
  } else if (isFont(url) || (url.origin === self.location.origin && url.pathname.startsWith(home.pathname))) {
    e.respondWith(caches.match(e.request.url).then(saved => saved || fetch(e.request.url).then(res => keep(e.request.url, res))));
  }
});
