package com.odev.pca.service;

import com.odev.pca.annotation.ValidateData;

/** Ön işleme: Z-skor standardizasyonu (ortalama 0, standart sapma 1). */
public class PreprocessingService {

    @ValidateData
    public double[][] standardize(double[][] data) {
        int n = data.length, d = data[0].length;
        double[][] out = new double[n][d];
        for (int j = 0; j < d; j++) {
            double mean = 0;
            for (double[] r : data) mean += r[j];
            mean /= n;
            double ss = 0;
            for (double[] r : data) ss += (r[j] - mean) * (r[j] - mean);
            double std = Math.sqrt(ss / (n - 1));
            if (std == 0) std = 1; // sabit sütun -> bölme hatasını önle
            for (int i = 0; i < n; i++) out[i][j] = (data[i][j] - mean) / std;
        }
        return out;
    }
}
