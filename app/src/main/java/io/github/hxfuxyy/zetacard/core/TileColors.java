package io.github.hxfuxyy.zetacard.core;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * [ZetaCardNext] 交通卡磚塊底色的格式轉換。
 *
 * <p>App 與模組之間一律以不透明的 ARGB {@code int} 傳遞顏色；文字格式為 {@code #RRGGBB}。
 * Wallet 的 Compose 以 {@code long} 表示顏色：sRGB 時高 32 位元是 ARGB、低 6 位元的色彩空間編號為 0。
 */
public final class TileColors {
    /** 沒有設定或無法取得顏色 */
    public static final int NONE = 0;
    private static final Pattern HEX = Pattern.compile("#?([0-9a-fA-F]{6})");
    private static final long COLOR_SPACE_MASK = 0x3FL;

    /** 選色器提供的預設顏色（不透明 ARGB） */
    public static final int[] PRESETS = {
        0xFF037515, 0xFF2E7D32, 0xFF00897B, 0xFF0277BD, 0xFF1565C0, 0xFF283593,
        0xFF6A1B9A, 0xFFAD1457, 0xFFE50273, 0xFFC62828, 0xFFEF6C00, 0xFFF9A825,
        0xFF6D4C41, 0xFF546E7A, 0xFF37474F, 0xFF212121,
    };

    private TileColors() { }

    /** 去掉透明度，確保是可顯示的不透明顏色；{@link #NONE} 保持不變 */
    public static int opaque(int argb) {
        return argb == NONE ? NONE : argb | 0xFF000000;
    }

    /** 轉成 {@code #RRGGBB}；{@link #NONE} 轉成空字串 */
    public static String format(int argb) {
        if (argb == NONE) return "";
        return String.format(Locale.ROOT, "#%06X", argb & 0xFFFFFF);
    }

    /**
     * 解析 {@code #RRGGBB} 或 {@code RRGGBB}。
     *
     * @return 不透明 ARGB；格式錯誤或空白時回傳 {@link #NONE}
     */
    public static int parse(String text) {
        if (text == null) return NONE;
        java.util.regex.Matcher match = HEX.matcher(text.trim());
        if (!match.matches()) return NONE;
        return 0xFF000000 | Integer.parseInt(match.group(1), 16);
    }

    /** ARGB 轉成 Compose 的 sRGB 顏色 {@code long} */
    public static long toCompose(int argb) {
        return ((long) argb & 0xFFFFFFFFL) << 32;
    }

    /**
     * Compose 顏色 {@code long} 轉回 ARGB。
     *
     * @return 不透明 ARGB；不是 sRGB 色彩空間時回傳 {@link #NONE}
     */
    public static int fromCompose(long color) {
        if ((color & COLOR_SPACE_MASK) != 0) return NONE;
        return opaque((int) (color >>> 32));
    }

    /** 選色器上文字或勾號該用深色還是淺色（依相對亮度） */
    public static boolean isLight(int argb) {
        double r = channel((argb >> 16) & 0xFF);
        double g = channel((argb >> 8) & 0xFF);
        double b = channel(argb & 0xFF);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b > 0.4;
    }

    private static double channel(int value) {
        double c = value / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
