package ru.zero.util.render.texture;
/** Optional Discord avatar provider; returns no texture when no provider is bundled. */
public final class DiscordAvatarTexture {
   private DiscordAvatarTexture() {}
   public static int getTextureId() { return -1; }
}
