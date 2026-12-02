package com.example.pos_bridge.ws;

import org.springframework.format.Printer;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.example.pos_bridge.protocol.Response;
import com.example.pos_bridge.protocol.ErrorCode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import com.example.pos_bridge.printer.PrinterPort;
import com.example.pos_bridge.printer.PrinterException;


@Component
public class BridgeWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(BridgeWebSocketHandler.class);
    private final JsonMapper mapper;
    private final PrinterPort printer;

    public BridgeWebSocketHandler(JsonMapper mapper, PrinterPort printer) {
        this.mapper = mapper;
        this.printer = printer;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("Conexión abierta: {}", session.getId());
    }

    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
    
    JsonNode root = parse(session, message.getPayload());
    if (root == null) return;
    JsonNode idNode = root.path("id");
    JsonNode typeNode = root.path("type");

    if (!idNode.isTextual() || idNode.asText().isBlank()){
 
    sendError(session, null, ErrorCode.BAD_REQUEST, "Falta id (texto no vacío)");
    return;
    }
    String id = idNode.asText();

    if (!typeNode.isTextual() || typeNode.asText().isBlank()) {
    sendError(session, id, ErrorCode.BAD_REQUEST, "Falta type");
    return;
    }
    String type = typeNode.asText();

    dispatch(session, id, type, root.path( "payload"));
    }
        private JsonNode parse(WebSocketSession session, String text) {
        try {
        return mapper.readTree(text);
    } catch (JacksonException e) {
        sendError(session, null, ErrorCode.BAD_JSON, "El mensaje no es JSON válido");
        return null;
    }
        

        }

 private void sendError(WebSocketSession session, String id, ErrorCode code, String message) {
    send(session, Response.error(id, code, message));
}
private void send(WebSocketSession session, Response response) {
    try {
        session.sendMessage(new TextMessage(mapper.writeValueAsString(response)));
    } catch (IOException e) {
        log.warn("No se pudo enviar a la sesión {}", session.getId(), e);
    }
}

    private void dispatch(WebSocketSession session, String id, String type, JsonNode payload) {
    try {
    switch (type) {
        case "ping" -> send(session, Response.ok(id));
        case "print" -> handlePrint(session, id);
        case "openDrawer", "readScale" ->
                sendError(session, id, ErrorCode.NOT_IMPLEMENTED, "Aún no implementado: " + type);
        default -> sendError(session, id, ErrorCode.UNKNOWN_TYPE, "Tipo desconocido: " + type);
    }
} catch (Exception e) {
    log.error("Error procesando {}", type, e);
    sendError(session, id, ErrorCode.INTERNAL, "Error interno");
}


}
private void handlePrint(WebSocketSession session, String id) {
    try {
        printer.send("hola".getBytes(StandardCharsets.US_ASCII));
        send(session, Response.ok(id));
    } catch (PrinterException e) {
        log.error("Fallo de impresión", e);
        sendError(session, id, ErrorCode.PRINTER_ERROR, "No se pudo imprimir");
    }
}  

}




/* 
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
    System.out.println("conectado "+session.getId());
}
*/
