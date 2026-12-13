package io.github.hxfuxyy.zetacard.wallet;

final class FakeWallet {
    private FakeWallet() { }

    static final class Pixels {
        int width;
    }

    abstract static class ImageModel {
    }

    static final class BitmapModel extends ImageModel {
        final Pixels bitmap;

        BitmapModel(Pixels bitmap) {
            this.bitmap = bitmap;
        }
    }

    static final class UrlModel extends ImageModel {
        final String url;
        final String description;
        final int width;

        UrlModel(String url, String description, int width) {
            this.url = url;
            this.description = description;
            this.width = width;
        }
    }

    /** Built-in drawable artwork, used by Japanese transit cards in Google Wallet 26.48. */
    static final class ResourceModel extends ImageModel {
        final int resId;

        ResourceModel(int resId) {
            this.resId = resId;
        }
    }

    abstract static class RemoteImage extends ImageModel {
    }

    static final class NestedUrlModel extends RemoteImage {
        final Object options;
        final String description;
        final String url;
        final Object extra;

        NestedUrlModel(String description, String url, Object options) {
            this.options = options;
            this.description = description;
            this.url = url;
            this.extra = null;
        }
    }

    static final class ThemedUrlModel extends RemoteImage {
        final String url;
        final Object options;
        final String themed;
        final boolean dark;
        final Object extra;

        ThemedUrlModel(String url, Object options) {
            this.url = url;
            this.options = options;
            this.themed = null;
            this.dark = false;
            this.extra = null;
        }
    }

    static final class CardState {
        final ImageModel art;
        final boolean selected;
        final boolean expired;
        final boolean locked;
        final String title;
        final String subtitle;
        final int color;
        final long stamp;
        final Object extra;
        final ColorModel defaultColor;

        CardState(ImageModel art, boolean selected, boolean expired, boolean locked, String title, String subtitle) {
            this.art = art;
            this.selected = selected;
            this.expired = expired;
            this.locked = locked;
            this.title = title;
            this.subtitle = subtitle;
            this.color = 0;
            this.stamp = 0;
            this.extra = null;
            this.defaultColor = null;
        }
    }

    /**
     * Wallet 26.48 resolves colors through a sealed model: {@code long a(Context)} returns a Compose color.
     * R8 drops the {@code abstract} flag from it, so this stand-in is a plain class too.
     */
    static class ColorModel {
        long resolve(android.content.Context context) {
            return 0L;
        }
    }

    static final class ComposeColor extends ColorModel {
        final long color;

        ComposeColor(long color) {
            this.color = color;
        }

        @Override
        long resolve(android.content.Context context) {
            return color;
        }
    }

    static final class ResourceColor extends ColorModel {
        final int colorResId;

        ResourceColor(int colorResId) {
            this.colorResId = colorResId;
        }

        @Override
        long resolve(android.content.Context context) {
            return 0L;
        }
    }

    /** Shaped like the transit card tile ({@code Balance}) that holds a card state and a background color. */
    static final class BalanceTile {
        final CardState cardArt;
        final Object title;
        final String amount;
        final ColorModel backgroundColor;
        final int notificationLevel;

        BalanceTile(CardState cardArt, Object title, String amount, ColorModel backgroundColor, int notificationLevel) {
            this.cardArt = cardArt;
            this.title = title;
            this.amount = amount;
            this.backgroundColor = backgroundColor;
            this.notificationLevel = notificationLevel;
        }
    }

    static final class KeyedState {
        final CardState state;
        final Object key;

        KeyedState(CardState state, Object key) {
            this.state = state;
            this.key = key;
        }
    }

    static final class Renderer {
        static void render(ImageModel model, String description, Object modifier, Object alignment, Object scale,
                float alpha, Object filter, Object composer, Object quality, int changed, int defaults) {
        }
    }

    static final class OtherRenderer {
        static void render(ImageModel model, String description, Object modifier, Object alignment, Object scale,
                float alpha, Object filter, Object composer, Object quality, int changed, int defaults) {
        }
    }

    static final class KeyedStateCopy {
        final CardState state;
        final Object key;

        KeyedStateCopy(CardState state, Object key) {
            this.state = state;
            this.key = key;
        }
    }

    static final class OverloadedRenderer {
        static void render(ImageModel model, String description, Object modifier, float alpha, Object alignment,
                Object scale, Object filter, Object composer, Object quality, int changed, int defaults) {
        }

        static void render(ImageModel model, String description, Object modifier, Object alignment, Object scale,
                float alpha, Object filter, Object composer, Object quality, int changed, int defaults) {
        }
    }

    static final class WeakRenderer {
        static void draw(ImageModel model, String description, Object modifier, float alpha, int changed, int defaults) {
        }
    }

    static final class Unrelated {
        final String name;
        final int count;

        Unrelated(String name, int count) {
            this.name = name;
            this.count = count;
        }

        static void notARenderer(int value, String text, float alpha, int a, int b, int c) {
        }
    }
}
