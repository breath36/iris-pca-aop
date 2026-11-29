package com.odev.pca.aspect;

import com.odev.pca.exception.DataValidationException;
import com.odev.pca.model.IrisDataset;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import java.util.logging.Logger;

/**
 * Veri doğrulama: @ValidateData ile işaretli metotlar çalışmadan ÖNCE parametreleri kontrol eder.
 * Kontroller: null, boş, dikdörtgen olmayan matris, NaN/Infinity, k aralığı, etiket uyumu.
 */
@Aspect
public class ValidationAspect {

    private static final Logger LOG = Logger.getLogger("ValidationAspect");

    @Before("execution(@com.odev.pca.annotation.ValidateData * *(..))")
    public void validate(JoinPoint jp) {
        Object[] args = jp.getArgs();
        String method = jp.getSignature().getName();
        double[][] matrix = null;

        for (Object arg : args) {
            if (arg == null) throw new DataValidationException(method + ": null parametre");
            if (arg instanceof double[][] m) {
                checkMatrix(m);
                matrix = m;
            } else if (arg instanceof IrisDataset ds) {
                checkMatrix(ds.features());
                if (ds.labels() == null || ds.labels().length != ds.rows())
                    throw new DataValidationException("Etiket sayısı örnek sayısıyla uyuşmuyor");
                if (ds.featureNames() == null || ds.featureNames().length != ds.cols())
                    throw new DataValidationException("Özellik adı sayısı sütun sayısıyla uyuşmuyor");
            }
        }
        for (Object arg : args) {
            if (arg instanceof Integer k && matrix != null && (k < 1 || k > matrix[0].length))
                throw new DataValidationException("Bileşen sayısı k=" + k + " geçersiz (1.." + matrix[0].length + ")");
        }
        LOG.info("Doğrulama başarılı: " + method);
    }

    private void checkMatrix(double[][] m) {
        if (m == null || m.length == 0) throw new DataValidationException("Veri matrisi boş");
        int d = m[0].length;
        if (d == 0) throw new DataValidationException("Veri matrisinde sütun yok");
        for (int i = 0; i < m.length; i++) {
            if (m[i] == null || m[i].length != d)
                throw new DataValidationException("Satır " + i + " beklenen uzunlukta değil (dikdörtgen olmayan matris)");
            for (int j = 0; j < d; j++) {
                if (Double.isNaN(m[i][j]) || Double.isInfinite(m[i][j]))
                    throw new DataValidationException("Geçersiz değer (NaN/Inf) konum [" + i + "][" + j + "]");
            }
        }
    }
}
