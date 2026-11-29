package com.odev.pca.service;

import com.odev.pca.model.PcaResult;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** PCA sonuçlarını PNG olarak kaydeden görselleştirme servisi. */
public class VisualizationService {

    static {
        System.setProperty("java.awt.headless", "true");
    }

    /** PC1 - PC2 saçılım grafiği (türlere göre renkli). */
    public void saveScatterPlot(PcaResult r, String[] labels, String path) throws IOException {
        Map<String, XYSeries> series = new LinkedHashMap<>();
        for (int i = 0; i < r.projected().length; i++) {
            series.computeIfAbsent(labels[i], XYSeries::new)
                    .add(r.projected()[i][0], r.projected()[i][1]);
        }
        XYSeriesCollection ds = new XYSeriesCollection();
        series.values().forEach(ds::addSeries);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Iris - PCA (PC1 vs PC2)",
                String.format("PC1 (%%%.1f)", r.explainedRatio()[0] * 100),
                String.format("PC2 (%%%.1f)", r.explainedRatio()[1] * 100),
                ds, PlotOrientation.VERTICAL, true, true, false);
        ChartUtils.saveChartAsPNG(new File(path), chart, 900, 650);
    }

    /** Scree grafiği: bileşen başına ve kümülatif açıklanan varyans. */
    public void saveScreePlot(PcaResult r, String path) throws IOException {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        double cum = 0;
        for (int i = 0; i < r.explainedRatio().length; i++) {
            double pct = r.explainedRatio()[i] * 100;
            cum += pct;
            ds.addValue(pct, "Açıklanan varyans (%)", "PC" + (i + 1));
            ds.addValue(cum, "Kümülatif (%)", "PC" + (i + 1));
        }
        JFreeChart chart = ChartFactory.createBarChart(
                "Scree Grafiği", "Temel Bileşen", "Varyans (%)",
                ds, PlotOrientation.VERTICAL, true, true, false);
        ChartUtils.saveChartAsPNG(new File(path), chart, 800, 550);
    }
}
