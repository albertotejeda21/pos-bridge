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
origen configurable, 
 sin cabecera Origin el handshake pasa.


### 2.2 Token
 método URL:  debido a su facilidad 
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
{ "id": "abc-1", "type": "result", "ok": true, "error": null }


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
Reglas:
- El `id` de la respuesta es el de la petición.
- La respuesta siempre incluye las cuatro claves: `id`, `type`, `ok`, `error`.
- En éxito, `error` es `null`.
- Si el texto no es JSON válido (`BAD_JSON`), no se puede leer el `id`: la respuesta lleva `"id": null`.
- `message` es para humanos; el front debe decidir por `code`.

## 5. Tipos de petición

### 5.1 ping
- Payload: ninguno.
- Respuesta: `{ "id": "<id>", "type": "result", "ok": true }`

### 5.2 print

Imprime un ticket con líneas ya formateadas. El puente no interpreta ventas.

```json
{ "id": "p1", "type": "print",
  "payload": {
    "lines": [
      { "text": "MI TIENDA", "align": "center", "bold": true },
      { "text": "Coca 600ml   2 x 18.00   36.00" }
    ],
    "cut": true
  } }
```

| Campo            | Tipo     | Obligatorio | Descripción |
|------------------|----------|-------------|-------------|
| payload.lines    | arreglo  | sí          | 1 a 200 líneas |
| lines[].text     | string   | sí          | Texto de la línea; puede ser "" (línea en blanco) |
| lines[].align    | string   | no          | `left` (por defecto), `center`, `right` |
| lines[].bold     | boolean  | no          | Por defecto `false` |
| payload.cut      | boolean  | no          | Corta el papel al final. Por defecto `true` |

Reglas:
- `lines` ausente, vacío o con más de 200 elementos: `BAD_REQUEST`.
- `align` con otro valor: `BAD_REQUEST`.
- El texto se codifica en CP858; los caracteres sin equivalente se imprimen como `?`.
- El ancho de la línea lo decide el front (la impresora no ajusta el texto).

Respuesta de éxito: `{ "id": "p1", "type": "result", "ok": true, "error": null }`

Errores: `BAD_REQUEST` (payload inválido), `PRINTER_ERROR` (fallo al escribir en la impresora o simulador).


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
| UNAUTHORIZED | Token ausente o incorrecto. Se rechaza en el handshake con HTTP 401; no hay mensaje JSON | No llega a abrirse | |
| INTERNAL     | Error inesperado del puente (el detalle va al log, no al cliente) | Sí                     |
| NOT_IMPLEMENTED | `type` válido pero aún sin implementar (`print`, `openDrawer`, `readScale`) | Sí |




## 7. Ejemplos

### ping válido
```
-> {"id":"1","type":"ping"}
<- {"id":"1","type":"result","ok":true,"error":null}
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

### Tipo válido sin implementar
```
-> {"id":"4","type":"print"}
<- {"id":"4","type":"result","ok":false,"error":{"code":"NOT_IMPLEMENTED","message":"Aún no implementado: print"}}
```


### Token incorrecto

```
-> GET /ws?token=malo   (Upgrade: websocket)
<- HTTP/1.1 401
```
En el navegador: el WebSocket se cierra con code 1006, sin motivo.
 
 ## 8. Cambios

- v1: `ping` y manejo de errores.