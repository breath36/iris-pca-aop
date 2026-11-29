# Iris Veri Seti Üzerinde PCA ve AOP ile İzleme (Java)

Bu proje, Iris veri setine **Temel Bileşenler Analizi (PCA)** uygular ve işlem sürecini
**Aspect Oriented Programming (AspectJ)** ile zamanlama, doğrulama, loglama, hata yönetimi
ve performans metrikleri açısından izler.

## Grup Üyeleri
- Ad Soyad - Öğrenci No
- Ad Soyad - Öğrenci No
- Ad Soyad - Öğrenci No

## Gereksinimler
- JDK 17+
- Apache Maven 3.8+

## Çalıştırma
```bash
mvn clean compile exec:java
```
Çıktılar:
- `output/pca_scatter.png` – PC1/PC2 saçılım grafiği
- `output/pca_scree.png` – Scree grafiği
- `output/performance_report.csv` – metot bazlı performans metrikleri
- `logs/pca.log` – işlem logları

## Veri Seti
150 örnek, 4 sayısal özellik (sepal length/width, petal length/width) ve 3 sınıf
(Iris-setosa, Iris-versicolor, Iris-virginica); her sınıftan 50 örnek.

## PCA Adımları
1. Z-skor standardizasyonu (`PreprocessingService`)
2. Merkezleme ve kovaryans matrisi
3. Özdeğer/özvektör ayrışımı (Apache Commons Math)
4. Özdeğerlerin sıralanması ve açıklanan varyans oranları
5. İlk 2 bileşene projeksiyon ve görselleştirme

## Proje Yapısı
```
com.odev.pca
├── Main
├── model        IrisDataset, PcaResult
├── annotation   @ValidateData
├── exception    DataValidationException
├── service      DataLoader, DatasetInfo, Preprocessing, Pca, Visualization
├── aspect       Logging, Performance, Validation, ExceptionHandling
└── util         MetricsRegistry, LogConfig, Summaries
```

## AOP Tasarımı
| Aspect | Advice | Görev |
|---|---|---|
| `PerformanceAspect` | `@Around` | Süre ve bellek ölçümü, `MetricsRegistry`'e kayıt |
| `LoggingAspect` | `@Around` | Metot giriş/çıkış loglaması |
| `ValidationAspect` | `@Before` | `@ValidateData` metotlarında null, boş, NaN/Inf, k aralığı kontrolü |
| `ExceptionHandlingAspect` | `@AfterThrowing` | İstisnaları merkezi loglama ve hata sayacı |

Ortak pointcut: `execution(public * com.odev.pca.service..*.*(..))`.
Aspect sırası: ExceptionHandling > Validation > Logging > Performance (`@DeclarePrecedence`).
Weaving, `aspectj-maven-plugin` ile derleme zamanında yapılır.
