const CACHE_NAME = 'convertx-v2';
const ASSETS = [
  './',
  './index.html',
  './manifest.json',
  './offline_assets/pdf.min.js',
  './offline_assets/pdf.worker.min.js',
  './offline_assets/jspdf.umd.min.js',
  './offline_assets/jszip.min.js',
  './offline_assets/pdf-lib.min.js',
  './offline_assets/tesseract.min.js',
  './offline_assets/worker.min.js',
  './offline_assets/tesseract-core.wasm.js'
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then(cache => cache.addAll(ASSETS))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys().then(keys => {
      return Promise.all(
        keys.filter(key => key !== CACHE_NAME).map(key => caches.delete(key))
      );
    })
  );
});

self.addEventListener('fetch', event => {
  event.respondWith(
    caches.match(event.request)
      .then(response => response || fetch(event.request))
  );
});
