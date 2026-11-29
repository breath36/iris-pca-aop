package com.odev.pca.model;

/**
 * PCA çıktısı.
 *
 * @param projected      n x k boyutlu yeni koordinatlar (skorlar)
 * @param components     k x d boyutlu temel bileşen (özvektör) matrisi
 * @param eigenvalues    tüm özdeğerler (büyükten küçüğe)
 * @param explainedRatio her bileşenin açıkladığı varyans oranı
 */
public record PcaResult(double[][] projected, double[][] components,
                        double[] eigenvalues, double[] explainedRatio) {

    public int k() {
        return components.length;
    }

    @Override
    public String toString() {
        return "PcaResult[k=" + k() + ", n=" + projected.length + "]";
    }
}
