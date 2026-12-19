package com.example.kataloglaptop;

import java.util.Locale;

/** Pemformat teks angka sesuai kebiasaan Indonesia. */
public final class Format {

    private Format() {}

    /** 7499000 -> "Rp 7.499.000" */
    public static String rupiah(int value) {
        return "Rp " + String.format(Locale.US, "%,d", value).replace(',', '.');
    }

    /** 8000000 -> "8", 8500000 -> "8,5" */
    public static String juta(int value) {
        double d = value / 1000000.0;
        if (d == Math.floor(d)) return String.valueOf((int) d);
        return String.valueOf(d).replace('.', ',');
    }

    /** 15.6 -> "15,6 inci", 14.0 -> "14 inci" */
    public static String inci(double inch) {
        String n = (inch == Math.floor(inch)) ? String.valueOf((int) inch)
                : String.valueOf(inch).replace('.', ',');
        return n + " inci";
    }

    /** 1.3 -> "1,3 kg" */
    public static String kg(double kg) {
        return String.valueOf(kg).replace('.', ',') + " kg";
    }

    public static String lower(String s) {
        return s.toLowerCase(new Locale("id", "ID"));
    }
}
