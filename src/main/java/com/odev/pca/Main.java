package com.odev.pca;

import com.odev.pca.exception.DataValidationException;
import com.odev.pca.model.IrisDataset;
import com.odev.pca.model.PcaResult;
import com.odev.pca.service.*;
import com.odev.pca.util.LogConfig;
import com.odev.pca.util.MetricsRegistry;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class Main {

    public static void main(String[] args) throws Exception {
        LogConfig.init();
        Logger log = Logger.getLogger("Main");
        Files.createDirectories(Path.of("output"));

        DataLoaderService loader = new DataLoaderService();
        DatasetInfoService info = new DatasetInfoService();
        PreprocessingService prep = new PreprocessingService();
        PcaService pca = new PcaService();
        VisualizationService viz = new VisualizationService();

        // 1) Yükleme + özet
        IrisDataset ds = loader.load("/iris.csv");
        System.out.println(info.describe(ds));

        // 2) Ön işleme + PCA
        double[][] scaled = prep.standardize(ds.features());
        PcaResult result = pca.fit(scaled, 2);

        System.out.println("=== PCA SONUÇLARI ===");
        for (int i = 0; i < result.eigenvalues().length; i++) {
            System.out.printf("PC%d  özdeğer=%.4f  açıklanan varyans=%%%.2f%n",
                    i + 1, result.eigenvalues()[i], result.explainedRatio()[i] * 100);
        }
        System.out.println("PC1 vektörü: " + java.util.Arrays.toString(result.components()[0]));
        System.out.println("PC2 vektörü: " + java.util.Arrays.toString(result.components()[1]));
        System.out.println();

        // 3) Görselleştirme
        viz.saveScatterPlot(result, ds.labels(), "output/pca_scatter.png");
        viz.saveScreePlot(result, "output/pca_scree.png");

        // 4) Hata yönetimi gösterimi (bilerek hatalı girdiler)
        log.info("--- Hata yönetimi demosu başlıyor ---");
        try {
            pca.fit(new double[][]{{1.0, Double.NaN}, {2.0, 3.0}}, 1);
        } catch (DataValidationException e) {
            log.warning("Beklenen doğrulama hatası yakalandı: " + e.getMessage());
        }
        try {
            pca.fit(scaled, 10);
        } catch (DataValidationException e) {
            log.warning("Beklenen doğrulama hatası yakalandı: " + e.getMessage());
        }
        try {
            loader.load("/olmayan.csv");
        } catch (Exception e) {
            log.warning("Beklenen G/Ç hatası yakalandı: " + e.getMessage());
        }

        // 5) Performans raporu
        System.out.println(MetricsRegistry.get().report());
        MetricsRegistry.get().writeCsv(Path.of("output", "performance_report.csv"));
        log.info("Tamamlandı. Çıktılar: output/, loglar: logs/pca.log");
    }
}
