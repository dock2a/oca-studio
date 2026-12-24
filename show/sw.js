const C="oca-show-v5",F=["./","index.html","manifest.webmanifest","icone-192.png","icone-512.png","av-social.webp","av-universitario.webp","av-show.webp","oi-show.webp"];
self.addEventListener("install",e=>e.waitUntil(caches.open(C).then(c=>c.addAll(F)).then(()=>self.skipWaiting())));
self.addEventListener("activate",e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(n=>n.startsWith("oca-show-")&&n!==C).map(n=>caches.delete(n)))).then(()=>clients.claim())));
self.addEventListener("fetch",e=>{if(e.request.method!=="GET")return;
 const net=fetch(e.request,{cache:"no-cache"}).then(r=>{if(r.ok){const x=r.clone();e.waitUntil(caches.open(C).then(c=>c.put(e.request,x)))}return r});
 e.waitUntil(net.catch(()=>{}));e.respondWith(caches.match(e.request,{ignoreSearch:true}).then(m=>m||net))});
