package io.github.hxfuxyy.zetacard.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class CardRegistry {
    private CardRegistry() { }

    public static final class Entry {
        public final String id;
        public final String label;
        public final String stockUrl;
        public final long lastSeen;
        /** [ZetaCardNext] 交通卡磚塊的原始底色（不透明 ARGB）；不是交通卡或未知時為 {@link TileColors#NONE} */
        public final int tileColor;

        public Entry(String id, String label, String stockUrl) {
            this(id, label, stockUrl, 0L);
        }

        public Entry(String id, String label, String stockUrl, long lastSeen) {
            this(id, label, stockUrl, lastSeen, TileColors.NONE);
        }

        public Entry(String id, String label, String stockUrl, long lastSeen, int tileColor) {
            this.id = id;
            this.label = label == null ? "" : label;
            this.stockUrl = stockUrl == null ? "" : stockUrl;
            this.lastSeen = Math.max(0L, lastSeen);
            this.tileColor = TileColors.opaque(tileColor);
        }
    }

    public static List<Entry> parse(String text) {
        if (text == null || text.isEmpty()) return Collections.emptyList();
        List<Entry> entries = new ArrayList<>();
        for (String line : text.split("\n")) {
            String[] parts = line.split("\t", -1);
            String id = parts[0].trim();
            if (!CardIds.isValid(id)) continue;
            String label = parts.length > 1 ? CardLabels.forImport(parts[1]) : CardLabels.DEFAULT;
            String stockUrl = parts.length > 2 ? parts[2].trim() : "";
            long lastSeen = 0L;
            int tileColor = TileColors.NONE;
            if (parts.length > 3) {
                // [ZetaCardNext] 1.6.2-next 把底色放在第 4 欄；之後與 ZetaCard 1.7 一致：第 4 欄時間、第 5 欄底色
                if (parts[3].trim().startsWith("#")) tileColor = TileColors.parse(parts[3]);
                else lastSeen = parseTime(parts[3]);
            }
            if (parts.length > 4) tileColor = TileColors.parse(parts[4]);
            entries.add(new Entry(id, label, stockUrl, lastSeen, tileColor));
        }
        return entries;
    }

    public static String format(Collection<Entry> entries) {
        StringBuilder out = new StringBuilder();
        for (Entry entry : entries) {
            if (!CardIds.isValid(entry.id)) continue;
            out.append(entry.id).append('\t')
                    .append(field(entry.label)).append('\t')
                    .append(field(entry.stockUrl)).append('\t')
                    .append(entry.lastSeen).append('\t')
                    .append(TileColors.format(entry.tileColor)).append('\n');
        }
        return out.toString();
    }

    public static java.util.Set<String> seenSince(Collection<Entry> entries, long since) {
        java.util.Set<String> ids = new java.util.LinkedHashSet<>();
        for (Entry entry : entries) if (entry.lastSeen > 0 && entry.lastSeen >= since) ids.add(entry.id);
        return ids;
    }

    private static long parseTime(String value) {
        try {
            return Math.max(0L, Long.parseLong(value.trim()));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static String field(String value) {
        return CardLabels.stripControl(value);
    }
}
