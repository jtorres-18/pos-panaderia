# Frontend

Pantalla de la caja en Angular: abrir caja, vender (efectivo o transferencia), cobrar e imprimir, y cerrar caja con arqueo.

```bash
npm ci
npm start          # http://localhost:4200, con /api enrutado al backend en localhost:8080 (proxy.conf.json)
npm run test:ci    # pruebas unitarias (Vitest)
npm run build
```

En Docker, Nginx sirve la pantalla y enruta `/api` al backend (`nginx.conf`).
