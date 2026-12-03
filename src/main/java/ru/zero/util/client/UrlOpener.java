package ru.zero.util.client;
import net.minecraft.util.Util;
/** Opens external links using Minecraft's platform abstraction. */
public final class UrlOpener {
   private UrlOpener() {}
   public static void open(String url) {
      if (url != null && !url.isBlank()) Util.getOperatingSystem().open(url);
   }
}
