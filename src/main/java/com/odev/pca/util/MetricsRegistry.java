package com.odev.pca.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Metot bazında performans metriklerini (çağrı, süre, bellek, hata) toplar. */
public final class MetricsRegistry {

    private static final MetricsRegistry INSTANCE = new MetricsRegistry();

    public static MetricsRegistry get() {
        return INSTANCE;
    }

    private static final class Stat {
        long calls, errors, totalNs, maxNs, memDeltaBytes;
        long minNs = Long.MAX_VALUE;
    }

    private final Map<String, Stat> stats = new LinkedHashMap<>();

    private MetricsRegistry() {}

    public synchronized void recordCall(String method, long ns, long memDelta) {
        Stat s = stats.computeIfAbsent(method, k -> new Stat());
        s.calls++;
        s.totalNs += ns;
        s.minNs = Math.min(s.minNs, ns);
        s.maxNs = Math.max(s.maxNs, ns);
        s.memDeltaBytes += memDelta;
    }

    public synchronized void recordError(String method) {
        stats.computeIfAbsent(method, k -> new Stat()).errors++;
    }

    public synchronized String report() {
        StringBuilder sb = new StringBuilder("=== PERFORMANS RAPORU ===\n");
        sb.append(String.format("%-36s %6s %6s %10s %10s %10s %12s%n",
                "Metot", "Çağrı", "Hata", "Ort(ms)", "Min(ms)", "Maks(ms)", "Bellek(KB)"));
        long grand = 0;
        for (var e : stats.entrySet()) {
            Stat s = e.getValue();
            double avg = s.calls == 0 ? 0 : s.totalNs / 1e6 / s.calls;
            double min = s.calls == 0 ? 0 : s.minNs / 1e6;
            sb.append(String.format("%-36s %6d %6d %10.3f %10.3f %10.3f %12.1f%n",
                    e.getKey(), s.calls, s.errors, avg, min, s.maxNs / 1e6, s.memDeltaBytes / 1024.0));
            grand += s.totalNs;
        }
        sb.append(String.format("Toplam ölçülen süre: %.3f ms%n", grand / 1e6));
        return sb.toString();
    }

    public synchronized void writeCsv(Path path) throws IOException {
        StringBuilder sb = new StringBuilder("method,calls,errors,avg_ms,min_ms,max_ms,total_ms,mem_delta_kb\n");
        for (var e : stats.entrySet()) {
            Stat s = e.getValue();
            double avg = s.calls == 0 ? 0 : s.totalNs / 1e6 / s.calls;
            double min = s.calls == 0 ? 0 : s.minNs / 1e6;
            sb.append(String.format(Locale.US, "%s,%d,%d,%.4f,%.4f,%.4f,%.4f,%.1f%n",
                    e.getKey(), s.calls, s.errors, avg, min, s.maxNs / 1e6, s.totalNs / 1e6, s.memDeltaBytes / 1024.0));
        }
        Files.createDirectories(path.toAbsolutePath().getParent());
        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }
}
