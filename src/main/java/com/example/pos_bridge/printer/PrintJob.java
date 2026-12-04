package com.example.pos_bridge.printer;
import java.util.List;

public record PrintJob(List<PrintLine> lines, boolean cut) { }
