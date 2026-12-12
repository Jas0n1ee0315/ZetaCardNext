package io.github.hxfuxyy.zetacard.core;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * [ZetaCardNext] 卡面是 Wallet 內建圖片資源的卡片（例如日本交通卡 Suica、PASMO）。
 *
 * <p>Google Wallet 26.48.1036750752 的交通卡卡面不是網址，而是 APK 內的 {@code drawable/suica_card_art}、
 * {@code drawable/pasmo_card_art}。資源編號每個 Wallet 版本都可能不同，所以用資源名稱組成固定的來源字串，
 * 再像網址卡片一樣以 {@link CardIds#fromSource} 算出卡片 ID。只接受名稱以 {@code _card_art} 結尾的資源，
 * 避免把 Wallet 的一般圖示當成卡片。
 */
public final class ResourceCards {
    public static final String SOURCE_PREFIX = "android.resource://com.google.android.apps.walletnfcrel/drawable/";
    private static final String SUFFIX = "_card_art";
    private static final Pattern CARD_ART = Pattern.compile("[a-z0-9_]{1,64}" + SUFFIX);

    private ResourceCards() { }

    /** 資源名稱是否為卡面圖片（例如 {@code suica_card_art}） */
    public static boolean isCardArt(String entryName) {
        return entryName != null && CARD_ART.matcher(entryName).matches();
    }

    /** 由資源名稱組成來源字串，用於卡片 ID 與卡片清單 */
    public static String source(String entryName) {
        if (!isCardArt(entryName)) throw new IllegalArgumentException("Not a card art resource: " + entryName);
        return SOURCE_PREFIX + entryName;
    }

    /** 來源字串是否為內建資源卡片 */
    public static boolean isSource(String source) {
        return source != null && source.startsWith(SOURCE_PREFIX) && isCardArt(source.substring(SOURCE_PREFIX.length()));
    }

    /** 卡片清單上顯示的預設名稱，例如 {@code pasmo_card_art} → {@code PASMO} */
    public static String label(String entryName) {
        String name = isCardArt(entryName) ? entryName.substring(0, entryName.length() - SUFFIX.length()) : "";
        if (name.equals("suica")) return "Suica";
        if (name.isEmpty()) return CardLabels.DEFAULT;
        return name.replace('_', ' ').toUpperCase(Locale.ROOT);
    }
}
