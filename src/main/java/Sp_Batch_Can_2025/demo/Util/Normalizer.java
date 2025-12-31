package Sp_Batch_Can_2025.demo.Util;

public final class Normalizer {
    private Normalizer() {}

    public static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}