package com.odev.pca.service;

import com.odev.pca.model.IrisDataset;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** classpath üzerindeki CSV dosyasından Iris veri setini yükler. */
public class DataLoaderService {

    public IrisDataset load(String resourcePath) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Kaynak bulunamadı: " + resourcePath);
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String[] header = br.readLine().split(",");
            String[] featureNames = new String[header.length - 1];
            System.arraycopy(header, 0, featureNames, 0, featureNames.length);

            List<double[]> rows = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");
                double[] row = new double[featureNames.length];
                for (int i = 0; i < row.length; i++) {
                    row[i] = Double.parseDouble(p[i].trim());
                }
                rows.add(row);
                labels.add(p[p.length - 1].trim());
            }
            return new IrisDataset(rows.toArray(new double[0][]),
                    labels.toArray(new String[0]), featureNames);
        }
    }
}
