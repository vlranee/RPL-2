package com.mycompany.starent.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format angka dan tanggal Indonesia. */
public final class Format {
    public static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd MMMM yyyy", ID);
    private static final DateTimeFormatter TGL_PENDEK = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);

    private Format() { }

    public static String rupiah(long n) {
        return "Rp" + NumberFormat.getIntegerInstance(ID).format(n);
    }

    /** Versi ringkas untuk tabel sempit, mis. 03 Des 2026. */
    public static String tanggalPendek(LocalDate d) {
        return d == null ? "-" : d.format(TGL_PENDEK);
    }

    public static String tanggal(LocalDate d) {
        return d == null ? "-" : d.format(TGL);
    }
}
