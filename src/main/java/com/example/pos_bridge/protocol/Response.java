package com.example.pos_bridge.protocol;
public record Response(String id, String type, boolean ok, ErrorInfo error) {



    public static Response ok(String id) {
        return new Response(id, "result", true, null);
    }

  public static Response error(String id, ErrorCode code, String message) {
        return new Response(id, "result", false, new ErrorInfo(code, message));
    }
}