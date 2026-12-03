package ru.zero.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import ru.zero.Zero;
import ru.zero.ui.gui.GuiClient;

/**
 * Uses Fabric's own end-client-tick callback instead of the custom event bus.
 * This keeps the menu keybind independent from Zero's render/event pipeline.
 */
@Environment(EnvType.CLIENT)
public final class MenuKeyHandler {
   private static boolean registered;
   private static int lastBoundKey = Integer.MIN_VALUE;

   private MenuKeyHandler() {}

   public static void register() {
      if (registered) return;
      registered = true;
      ClientTickEvents.END_CLIENT_TICK.register(MenuKeyHandler::onClientTick);
   }

   private static void onClientTick(MinecraftClient client) {
      if (!Zero.isModInitialized() || Zero.get == null || ZeroKeyBindings.OPEN_MENU == null || client == null) {
         return;
      }

      int boundKey = ZeroKeyBindings.getBoundKeyCode();
      if (boundKey != lastBoundKey) {
         lastBoundKey = boundKey;
         ZeroKeyBindings.syncToMenuModule();
      }

      while (ZeroKeyBindings.OPEN_MENU.wasPressed()) {
         if (client.currentScreen instanceof GuiClient) {
            client.setScreen(null);
         } else if (client.currentScreen == null) {
            GuiClient gui = Zero.get.getGuiClient();
            if (gui != null) {
               client.setScreen(gui);
               if (client.mouse != null) client.mouse.unlockCursor();
            }
         }
      }
   }
}
