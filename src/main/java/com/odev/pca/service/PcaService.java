package com.odev.pca.service;

import com.odev.pca.annotation.ValidateData;
import com.odev.pca.model.PcaResult;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.Covariance;

import java.util.Arrays;

/**
 * PCA adımları:
 * 1) Veriyi merkezle  2) Kovaryans matrisini hesapla  3) Özdeğer/özvektör ayrışımı
 * 4) Özdeğerleri büyükten küçüğe sırala  5) İlk k bileşene projeksiyon yap.
 */
public class PcaService {

    @ValidateData
    public PcaResult fit(double[][] data, int k) {
        int n = data.length, d = data[0].length;

        // 1) Merkezleme
        double[][] centered = new double[n][d];
        for (int j = 0; j < d; j++) {
            double mean = 0;
            for (double[] r : data) mean += r[j];
            mean /= n;
            for (int i = 0; i < n; i++) centered[i][j] = data[i][j] - mean;
        }
        RealMatrix x = new Array2DRowRealMatrix(centered, false);

        // 2) Kovaryans matrisi
        RealMatrix cov = new Covariance(x).getCovarianceMatrix();

        // 3) Özdeğer ayrışımı
        EigenDecomposition ed = new EigenDecomposition(cov);
        double[] vals = ed.getRealEigenvalues();

        // 4) Büyükten küçüğe sıralama
        Integer[] idx = new Integer[d];
        for (int i = 0; i < d; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare(vals[b], vals[a]));

        double[] sortedVals = new double[d];
        double total = 0;
        for (int i = 0; i < d; i++) {
            sortedVals[i] = vals[idx[i]];
            total += sortedVals[i];
        }
        double[] ratio = new double[d];
        for (int i = 0; i < d; i++) ratio[i] = sortedVals[i] / total;

        // 5) İlk k bileşen ve projeksiyon
        double[][] comps = new double[k][];
        for (int i = 0; i < k; i++) {
            double[] v = ed.getEigenvector(idx[i]).toArray();
            comps[i] = normalizeSign(v);
        }
        RealMatrix w = new Array2DRowRealMatrix(comps, false).transpose(); // d x k
        double[][] projected = x.multiply(w).getData();

        return new PcaResult(projected, comps, sortedVals, ratio);
    }

    /** İşaret belirsizliğini gidermek için en büyük mutlak değerli elemanı pozitif yapar. */
    private double[] normalizeSign(double[] v) {
        int maxIdx = 0;
        for (int i = 1; i < v.length; i++) {
            if (Math.abs(v[i]) > Math.abs(v[maxIdx])) maxIdx = i;
        }
        if (v[maxIdx] < 0) {
            double[] r = new double[v.length];
            for (int i = 0; i < v.length; i++) r[i] = -v[i];
            return r;
        }
        return v;
    }
}
