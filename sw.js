// Gör VisuAList öppningsbar utan nät. Nätet först, sparad kopia som reserv.
const N = 'visualist-14', F = ['./', 'app.js', 'lager.js', 'manifest.webmanifest', 'ikoner/ikon-192.png'];
self.addEventListener('install', e => { self.skipWaiting(); e.waitUntil(caches.open(N).then(c => c.addAll(F))) });
self.addEventListener('activate', e => e.waitUntil(caches.keys().then(k => Promise.all(k.filter(x => x.startsWith('visualist-') && x !== N).map(x => caches.delete(x)))).then(() => clients.claim())));
self.addEventListener('fetch', e => { const u = new URL(e.request.url); if (e.request.method !== 'GET' || u.origin !== location.origin) return;
  e.respondWith(caches.open(N).then(async c => { const spar = await c.match(e.request, { ignoreSearch: true }) || (e.request.mode === 'navigate' ? await c.match('./') : null); const nytt = fetch(e.request, { cache: 'no-cache' }).then(r => { if (r.ok) c.put(e.request, r.clone()); return r }); if (spar) { e.waitUntil(nytt.catch(() => {})); return spar } return nytt })) });
