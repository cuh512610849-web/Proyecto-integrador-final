package com.bossrush.render;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Utilidades para construir sprites pixel art a partir de filas de texto y una paleta. */
public final class PixelArt {
    private PixelArt() { }

    public static BufferedImage fromRows(String[] rows, Map<Character, Integer> palette) {
        int w = 0;
        for (String r : rows) {
            w = Math.max(w, r.length());
        }
        BufferedImage img = new BufferedImage(w, rows.length, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                Integer argb = palette.get(rows[y].charAt(x));
                if (argb != null) {
                    img.setRGB(x, y, argb);
                }
            }
        }
        return img;
    }

    public static BufferedImage flipHorizontal(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                out.setRGB(src.getWidth() - 1 - x, y, src.getRGB(x, y));
            }
        }
        return out;
    }

    public static int argb(int rgb) {
        return 0xFF000000 | rgb;
    }
}
