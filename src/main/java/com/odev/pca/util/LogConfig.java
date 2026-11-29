package com.odev.pca.util;

import java.io.File;
import java.io.IOException;
import java.util.logging.*;

/** Log yapılandırması: konsol + logs/pca.log dosyası. */
public final class LogConfig {

    private LogConfig() {}

    public static void init() throws IOException {
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "%1$tF %1$tT.%1$tL | %4$-7s | %3$-22s | %5$s%6$s%n");
        new File("logs").mkdirs();

        LogManager.getLogManager().reset();
        Logger root = Logger.getLogger("");
        root.setLevel(Level.INFO);

        ConsoleHandler console = new ConsoleHandler();
        console.setFormatter(new SimpleFormatter());
        console.setLevel(Level.INFO);
        root.addHandler(console);

        FileHandler file = new FileHandler("logs/pca.log", true);
        file.setEncoding("UTF-8");
        file.setFormatter(new SimpleFormatter());
        file.setLevel(Level.ALL);
        root.addHandler(file);
    }
}
