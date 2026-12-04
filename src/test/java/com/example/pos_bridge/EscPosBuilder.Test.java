package com.example.pos_bridge;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.util.HexFormat;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.pos_bridge.printer.Align;
import com.example.pos_bridge.printer.EscPosBuilder;
import com.example.pos_bridge.printer.PrintJob;
import com.example.pos_bridge.printer.PrintLine;

class EscPosBuilderTest {

    private final EscPosBuilder builder = new EscPosBuilder();

    @Test
    void lineaSimpleConCorte() {
        PrintJob job = new PrintJob(
                List.of(new PrintLine("Hola", Align.LEFT, false)), true);

        byte[] result = builder.build(job);

        byte[] expected = HexFormat.of()
                .parseHex("1b401b74131b61001b4500486f6c610a1b61001b45000a0a0a1d564200");
        assertArrayEquals(expected, result);
    }
}