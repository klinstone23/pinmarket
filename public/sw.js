const CACHE = 'pinmarket-shell-v1'
const BASE = self.registration.scope

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE).then(cache => cache.add(new URL('./', BASE)))
  )
  self.skipWaiting()
})

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys().then(keys => Promise.all(
      keys.filter(key => key.startsWith('pinmarket-') && key !== CACHE)
          .map(key => caches.delete(key))
    ))
  )
  self.clients.claim()
})

self.addEventListener('fetch', event => {
  const request = event.request
  const url = new URL(request.url)

  if (request.method !== 'GET' || url.origin !== self.location.origin ||
      url.pathname.includes('/api/')) return

  if (request.mode === 'navigate') {
    event.respondWith(
      fetch(request).then(response => {
        if (response.ok) {
          const copy = response.clone()
          caches.open(CACHE).then(cache => cache.put(new URL('./', BASE), copy))
        }
        return response
      }).catch(async () => {
        return await caches.match(new URL('./', BASE)) ||
          new Response('PinMarket is offline. Please reconnect and try again.', {
            headers: { 'Content-Type': 'text/plain' },
            status: 503
          })
      })
    )
  }
})
