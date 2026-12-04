package com.example.pos_bridge.printer;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;

import org.springframework.stereotype.Component;

@Component
public class EscPosBuilder {

    private static final Charset CP858 = Charset.forName("Cp858");

public byte[] build(PrintJob job) {


    ByteArrayOutputStream out = new ByteArrayOutputStream();

    out.writeBytes(new byte[] { 0x1B, 0x40 });         // ESC @  (inicializar)
    out.writeBytes(new byte[] { 0x1B, 0x74, 0x13 });   // ESC t 19 (CP858)

    for (PrintLine line : job.lines()) {
        writeLine(out, line);
    }

    if (job.cut()) {
        writeCut(out);
    }

    return out.toByteArray();
}

private byte[] alignCode(Align align) {
    if (align == null) {
        return new byte[] { 0x1B, 0x61, 0x00 };
    }
    return switch (align) {
        case LEFT   -> new byte[] { 0x1B, 0x61, 0x00 };
        case CENTER -> new byte[] { 0x1B, 0x61, 0x01 };
        case RIGHT  -> new byte[] { 0x1B, 0x61, 0x02 };
    };
}


private void writeLine(ByteArrayOutputStream out, PrintLine line) {
    out.writeBytes(alignCode(line.align()));                          //   ESC a n
    out.writeBytes(new byte[] { 0x1B, 0x45, (byte) (line.bold() ? 1 : 0) }); // ESC E n
    out.writeBytes(line.text().getBytes(CP858));                          //    texto
    out.write(0x0A);                                                      //       salto
    out.writeBytes(new byte[] { 0x1B, 0x61, 0x00 });                // restablecer alineación
    out.writeBytes(new byte[] { 0x1B, 0x45, 0x00 });                      // restablecer negrita
}


private void writeCut(ByteArrayOutputStream out) {
out.writeBytes(new byte[] { 0x0A, 0x0A, 0x0A });
out.writeBytes(new byte[] { 0x1D, 0x56, 0x42, 0x00 });
}
        
}




