package com.mycompany.starent.view;

import java.awt.Color;
import java.awt.Font;

/** Warna dan font aplikasi (tema outdoor: krem + hijau). */
public final class Theme {
    public static final Color BG         = new Color(0xF5F2EB); // krem
    public static final Color SIDEBAR    = new Color(0x2E3B36); // hijau gelap
    public static final Color SIDE_HOVER = new Color(0x3F5049);
    public static final Color ACCENT     = new Color(0x5E8C73); // hijau sage
    public static final Color DANGER     = new Color(0xB5483C);
    public static final Color WARN       = new Color(0xC98A2B);
    public static final Color TEXT       = new Color(0x2B2B2B);
    public static final Color MUTED      = new Color(0x7A7A72);
    public static final Color LINE       = new Color(0xE2DDD2);
    public static final Color CARD       = Color.WHITE;

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font BODY  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BIG   = new Font("Segoe UI", Font.BOLD, 26);

    private Theme() { }
}
