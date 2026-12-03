# POS Frontend

Pantalla de cobro (React + TypeScript) con **modo offline** para un punto de venta.

## Stack
Vite, React, TypeScript (strict), Dexie (IndexedDB), vite-plugin-pwa, Vitest.

## Funciones
- Login con JWT, sesión persistente con expiración.
- Escaneo de código de barras (el lector actúa como teclado) y carrito con `useReducer`.
- Calculadora de totales en TS con **paridad probada** contra la del servidor.
- Cobro con id de venta generado en el cliente (idempotente).
- Ticket imprimible a 80 mm.
- **Offline:** PWA instalable, catálogo local, cola de ventas pendientes,
  sincronización automática al volver la conexión, manejo de rechazos
  (reintentar/descartar).

## Decisiones de diseño
- El servidor es la fuente de verdad; offline se usa el total calculado
  localmente y al sincronizar se registran las diferencias.
- `/api` nunca se cachea.
- Detección de caída por tipo de error, no solo `navigator.onLine`.

## Ejecutar
​```bash
npm install
npm run dev        # requiere el backend en :8080
npm run build && npm run preview   # para probar el service worker
npx vitest run
​```

## Limitaciones
Token en `sessionStorage`, sin validación de respuestas (Zod pendiente),
caja fija, sin ticket para ventas offline.
