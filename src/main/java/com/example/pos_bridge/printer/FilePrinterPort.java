package com.example.pos_bridge.printer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.pos_bridge.config.BridgeProperties;

@Component
public class FilePrinterPort implements PrinterPort {

    private static final Logger log = LoggerFactory.getLogger(FilePrinterPort.class);
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final Path outputDir;

    public FilePrinterPort(BridgeProperties props) {
        this.outputDir = Path.of(props.printerOutputDir());
    }

    @Override
    public void send(byte[] data) {
        try {
            Files.createDirectories(outputDir);
            String nombre = "ticket-" + LocalDateTime.now().format(FORMAT) + ".bin";
            Path file = outputDir.resolve(nombre);
            Files.write(file, data);
            log.info("Ticket escrito en {} ({} bytes)", file.toAbsolutePath(), data.length);
        } catch (IOException e) {
            throw new PrinterException("No se pudo escribir en " + outputDir, e); 
        }
    }
}