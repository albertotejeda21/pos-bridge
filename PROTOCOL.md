# Protocolo pos-bridge

Versión: 1
Transporte: WebSocket de texto, mensajes JSON (UTF-8)
Endpoint: ws://127.0.0.1:9100/ws

## 1. Principios

- El cliente (navegador) inicia siempre: el puente solo responde, nunca envía mensajes sin una petición previa.
- El puente no conoce ventas: recibe datos ya formateados.
- Un error en un mensaje no cierra la conexión, salvo 
`UNAUTHORIZED`.
- Cada petición recibe exactamente una respuesta con el mismo `id`.

## 2. Seguridad

### 2.1 Origen
Pendiente (Bloque 2): origen permitido, configurable en `application.yml`.
Una conexión con otro origen es rechazada con HTTP 403.

### 2.2 Token
Pendiente (Bloque 3): método elegido y justificación.
Token ausente o incorrecto: se responde `UNAUTHORIZED` y se cierra la
conexión con `POLICY_VIOLATION`.

## 3. Formato de petición

```json
{ "id": "abc-1", "type": "ping", "payload": {} }
```

| Campo   | Tipo   | Obligatorio | Descripción                                        |
|---------|--------|-------------|----------------------------------------------------|
| id      | string | sí          | Lo genera el cliente; texto no vacío, único por petición en vuelo |
| type    | string | sí          | `ping`, `print`, `openDrawer` o `readScale`        |
| payload | objeto | no          | Datos del tipo; puede faltar (p. ej. en `ping`)    |

## 4. Formato de respuesta

### Éxito
```json
{ "id": "abc-1", "type": "result", "ok": true }
```

### Error
```json
{ "id": "abc-1", "type": "result", "ok": false,
  "error": { "code": "UNKNOWN_TYPE", "message": "Tipo desconocido: dance" } }
```

Reglas:
- El `id` de la respuesta es el de la petición.
- Si el texto no es JSON válido (`BAD_JSON`), no se puede leer el `id`: la respuesta lleva `"id": null`.
- Los campos con valor `null` se omiten, salvo `id` en `BAD_JSON`.
- `message` es para humanos; el front debe decidir por `code`.

## 5. Tipos de petición

### 5.1 ping
- Payload: ninguno.
- Respuesta: `{ "id": "<id>", "type": "result", "ok": true }`

### 5.2 print
Pendiente (Día 3).

### 5.3 openDrawer
Pendiente.

### 5.4 readScale
Pendiente.

## 6. Códigos de error

| Código       | Cuándo ocurre                                                   | ¿Conexión sigue abierta? |
|--------------|-----------------------------------------------------------------|--------------------------|
| BAD_JSON     | El texto no es JSON válido (`hola`)                             | Sí                       |
| BAD_REQUEST  | Es JSON, pero falta `type`, no es texto, o `id` falta/inválido  | Sí                       |
| UNKNOWN_TYPE | `type` existe pero no es `ping`, `print`, `openDrawer` ni `readScale` | Sí                 |
| UNAUTHORIZED | Token ausente o incorrecto                                      | No (POLICY_VIOLATION)    |
| INTERNAL     | Error inesperado del puente (el detalle va al log, no al cliente) | Sí                     |

## 7. Ejemplos

### ping válido
```
-> {"id":"1","type":"ping"}
<- {"id":"1","type":"result","ok":true}
```

### JSON inválido
```
-> hola
<- {"id":null,"type":"result","ok":false,"error":{"code":"BAD_JSON","message":"El mensaje no es JSON válido"}}
```

### Falta type
```
-> {"id":"2"}
<- {"id":"2","type":"result","ok":false,"error":{"code":"BAD_REQUEST","message":"Falta el campo type"}}
```

### Tipo desconocido
```
-> {"id":"3","type":"dance"}
<- {"id":"3","type":"result","ok":false,"error":{"code":"UNKNOWN_TYPE","message":"Tipo desconocido: dance"}}
```

### Token incorrecto
(pendiente)
## 8. Cambios

- v1: `ping` y manejo de errores.