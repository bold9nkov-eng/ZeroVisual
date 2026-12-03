package ru.zero.module.impl.visuals.HUD;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import ru.zero.event.input.MouseButtonEvent;
import ru.zero.util.render.core.Renderer2D;

/**
 * Optional media HUD placeholder.
 * The media/lyrics integration was removed from the source snapshot; keep the HUD hooks
 * harmless so the rest of the client can compile and run without a media provider.
 */
@Environment(EnvType.CLIENT)
public final class MusicHUD {
   private MusicHUD() {}
   public static void setLyricsEnabled(boolean enabled) {}
   public static void render(Renderer2D renderer) {}
   public static void onMouseButton(MouseButtonEvent event) {}
}
