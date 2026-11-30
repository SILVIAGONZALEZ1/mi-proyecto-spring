const CACHE_NAME = 'mini-ilovepdf-v1';
const ARCHIVOS_CACHE = [
    '/',
    '/index.html',
    '/styles.css',
    '/app.js',
    '/manifest.json'
];

self.addEventListener('install', event => {
    event.waitUntil(
        caches.open(CACHE_NAME).then(cache => cache.addAll(ARCHIVOS_CACHE))
    );
});

self.addEventListener('fetch', event => {
    // Las peticiones POST a la API van directo a la red; el resto intenta caché primero
    if (event.request.method !== 'GET') return;

    event.respondWith(
        caches.match(event.request).then(respuesta => {
            return respuesta || fetch(event.request);
        })
    );
});
