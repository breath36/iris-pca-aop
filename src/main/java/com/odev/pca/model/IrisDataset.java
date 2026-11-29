package com.odev.pca.model;

/** Iris veri setini temsil eden değişmez (immutable) veri taşıyıcı. */
public record IrisDataset(double[][] features, String[] labels, String[] featureNames) {

    public int rows() {
        return features.length;
    }

    public int cols() {
        return features.length == 0 ? 0 : features[0].length;
    }

    @Override
    public String toString() {
        return "IrisDataset[" + rows() + "x" + cols() + "]";
    }
}
