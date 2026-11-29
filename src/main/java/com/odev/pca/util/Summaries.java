package com.odev.pca.util;

/** Log mesajlarında büyük dizileri kısa özet olarak göstermek için yardımcı sınıf. */
public final class Summaries {

    private Summaries() {}

    public static String of(Object o) {
        if (o == null) return "null";
        if (o instanceof double[][] m) return "double[" + m.length + "][" + (m.length == 0 ? 0 : m[0].length) + "]";
        if (o instanceof double[] a) return "double[" + a.length + "]";
        if (o instanceof String[] a) return "String[" + a.length + "]";
        return o.toString();
    }

    public static String of(Object[] args) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(of(args[i]));
        }
        return sb.append(")").toString();
    }
}
