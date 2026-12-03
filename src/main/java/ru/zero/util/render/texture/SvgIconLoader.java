package ru.zero.util.render.texture;
/** Optional SVG texture loader. A negative id selects the UI's built-in fallback icon. */
public final class SvgIconLoader {
   private SvgIconLoader() {}
   public static int load(String resourcePath, int size) { return -1; }
}
