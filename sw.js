// همیشه اول نسخه‌ی تازه از اینترنت؛ بدون اینترنت از حافظه
const C='wild-earth';
const FILES=['./','index.html','manifest.webmanifest','icon-192.png','icon-512.png'];
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(C).then(c=>c.addAll(FILES.map(f=>new Request(f,{cache:'reload'})))))});
self.addEventListener('activate',e=>e.waitUntil(self.clients.claim()));
self.addEventListener('fetch',e=>{const q=e.request;if(q.method!=='GET'||new URL(q.url).origin!==location.origin||q.url.includes('version.json'))return;
 // صداها یک بار دانلود می‌شن و از حافظه پخش می‌شن
 if(q.url.includes('/sfx/')){e.respondWith(caches.match(q).then(m=>m||fetch(q).then(r=>{if(r.ok){const k=r.clone();caches.open(C).then(c=>c.put(q,k))}return r})));return}
 e.respondWith(fetch(q,{cache:'no-cache'}).then(r=>{if(r.ok){const k=r.clone();caches.open(C).then(c=>c.put(q,k))}return r}).catch(()=>caches.match(q,{ignoreSearch:true}).then(m=>m||caches.match('index.html'))))});
