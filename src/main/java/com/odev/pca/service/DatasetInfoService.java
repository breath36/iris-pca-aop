package com.odev.pca.service;

import com.odev.pca.annotation.ValidateData;
import com.odev.pca.model.IrisDataset;

import java.util.LinkedHashMap;
import java.util.Map;

/** Veri setinin neleri kapsadığını özetleyen betimleyici istatistikler üretir. */
public class DatasetInfoService {

    @ValidateData
    public String describe(IrisDataset ds) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== VERİ SETİ ÖZETİ ===\n");
        sb.append(String.format("Örnek sayısı   : %d%n", ds.rows()));
        sb.append(String.format("Özellik sayısı : %d (%s)%n", ds.cols(), String.join(", ", ds.featureNames())));

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String l : ds.labels()) counts.merge(l, 1, Integer::sum);
        sb.append("Sınıf dağılımı : ").append(counts).append("\n\n");

        sb.append(String.format("%-14s %8s %8s %8s %8s%n", "Özellik", "Min", "Max", "Ort.", "Std"));
        for (int j = 0; j < ds.cols(); j++) {
            double min = Double.MAX_VALUE, max = -Double.MAX_VALUE, sum = 0;
            for (double[] r : ds.features()) {
                min = Math.min(min, r[j]);
                max = Math.max(max, r[j]);
                sum += r[j];
            }
            double mean = sum / ds.rows();
            double ss = 0;
            for (double[] r : ds.features()) ss += (r[j] - mean) * (r[j] - mean);
            double std = Math.sqrt(ss / (ds.rows() - 1));
            sb.append(String.format("%-14s %8.2f %8.2f %8.2f %8.2f%n", ds.featureNames()[j], min, max, mean, std));
        }
        return sb.toString();
    }
}
