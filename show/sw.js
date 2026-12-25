const C="oca-show-v17",F=["./","index.html","manifest.webmanifest","icone-192.png","icone-512.png","av-social.webp","av-universitario.webp","av-show.webp","oi-show.webp"];
self.addEventListener("install",e=>e.waitUntil(caches.open(C).then(c=>c.addAll(F.map(u=>new Request(u,{cache:"reload"})))).then(()=>self.skipWaiting())));
self.addEventListener("activate",e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(n=>n.startsWith("oca-show-")&&n!==C).map(n=>caches.delete(n)))).then(()=>clients.claim())));
/* a tela do app vem da internet quando dá (até 3 s); sem sinal, usa a cópia salva */
self.addEventListener("fetch",e=>{if(e.request.method!=="GET")return;
 const saved=()=>caches.match(e.request,{ignoreSearch:true});
 const net=fetch(e.request,{cache:"no-cache"}).then(r=>{if(r.ok){const x=r.clone();e.waitUntil(caches.open(C).then(c=>c.put(e.request,x)))}return r});
 e.waitUntil(net.catch(()=>{}));
 if(e.request.mode==="navigate")e.respondWith(Promise.race([net,new Promise((ok,no)=>setTimeout(no,3000))]).then(r=>{if(!r.ok)throw 0;return r}).catch(()=>saved().then(m=>m||net)));
 else e.respondWith(saved().then(m=>m||net))});
