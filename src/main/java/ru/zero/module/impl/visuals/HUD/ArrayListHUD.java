package ru.zero.module.impl.visuals.HUD;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import ru.zero.Zero;
import ru.zero.module.api.Category;
import ru.zero.module.api.Module;
import ru.zero.module.impl.visuals.HUD.HudEditor;
import ru.zero.util.other.ScaleUtil;
import ru.zero.util.render.core.Renderer2D;
import ru.zero.util.render.math.animation.Translate;
import ru.zero.util.render.text.FontRegistry;

@Environment(EnvType.CLIENT)
public class ArrayListHUD {
   public static ArrayList<Module> modules = new ArrayList<>();
   private static final Map<Module, CachedText> TEXT_CACHE = new IdentityHashMap<>();

   private static CachedText cachedText(Module module, Renderer2D renderer) {
      String name = module.getDisplayName();
      CachedText cached = TEXT_CACHE.get(module);
      if (cached == null || !cached.name.equals(name)) {
         float width = renderer.measureText(FontRegistry.INTER_MEDIUM, name, 32.0F).width;
         float height = renderer.measureText(FontRegistry.INTER_MEDIUM, name, 32.0F).height;
         cached = new CachedText(name, width, height);
         TEXT_CACHE.put(module, cached);
      }
      return cached;
   }

   private static final class CachedText {
      final String name;
      final float width;
      final float height;
      CachedText(String name, float width, float height) {
         this.name = name;
         this.width = width;
         this.height = height;
      }
   }

   public static float deltaTime() {
      return MinecraftClient.getInstance().getCurrentFps() > 0.0F ? 1.0F / MinecraftClient.getInstance().getCurrentFps() : 1.0F;
   }

   public static void arraylist(Renderer2D r2) {
      modules.clear();
      if (Zero.get != null && Zero.get.manager != null) {
         for (Module m : Zero.get.manager.module) {
            if (m.category != Category.Visuals && m.enable) {
               modules.add(m);
            }
         }
      }

      if (modules.isEmpty()) {
         ScaleUtil.scale_post(r2);
      } else {
         ScaleUtil.scale_pre(r2);
         // Widths are cached per module/name. Measuring both strings inside
         // the comparator caused dozens of font-layout calls every frame.
         modules.sort((f1, f2) -> Float.compare(cachedText(f2, r2).width, cachedText(f1, r2).width));
         int count = 0;
         int x = 10;
         int y = 120;

         for (Module mx : modules) {
            Translate translate = mx.a;
            float offset = count * 24;
            translate.interpolate(10.0F, offset, 15.0F * deltaTime());
            float posX = translate.getX() + x;
            mx.isRender = posX > -10.0F;
            if (translate.getX() <= 0.1F && translate.getX() >= -0.1F) {
               mx.isRender = true;
            }

            count++;
         }

         count = 0;
         float maxModuleWidth = 0.0F;

         for (Module mx : modules) {
            Translate translate = mx.a;
            if (mx.isRender) {
               count++;
               maxModuleWidth = Math.max(maxModuleWidth, cachedText(mx, r2).width + 12.0F);
            }
         }

         if (count > 0) {
            HudEditor.registerRect(x + 10.0F, y + 5.0F, maxModuleWidth, Math.max(34.0F, count * 24.0F));
         }

         count = 0;

         for (Module mxx : modules) {
            Translate translate = mxx.a;
            if (mxx.isRender) {
               r2.rect(
                  translate.getX() + x,
                  translate.getY() + y + 5.0F,
                  cachedText(mxx, r2).width + 12.0F,
                  34.0F,
                  8.0F,
                  Renderer2D.ColorUtil.replAlpha(Renderer2D.ColorUtil.getBackGroundColor(1, 1), 200)
               );
               count++;
            }
         }

         count = 0;

         for (Module mxxx : modules) {
            Translate translate = mxxx.a;
            if (mxxx.isRender) {
               r2.rect(
                  translate.getX() + x + 1.0F,
                  translate.getY() + y + 5.0F + 1.0F,
                  cachedText(mxxx, r2).width + 12.0F - 2.0F,
                  32.0F,
                  7.0F,
                  Renderer2D.ColorUtil.replAlpha(Renderer2D.ColorUtil.getBackGroundColor(1, 1), 200)
               );
               count++;
            }
         }

         count = 0;

         for (Module mxxxx : modules) {
            Translate translate = mxxxx.a;
            if (mxxxx.isRender) {
               float rectY = translate.getY() + y + 5.0F;
               float rectHeight = 34.0F;
               CachedText textCache = cachedText(mxxxx, r2);
               float textY = rectY + rectHeight / 2.0F - textCache.height * 0.05F + 5.0F;

               // One glyph batch per module instead of one renderer submission per character.
               // This avoids multiplying draw calls by the length of every enabled module name.
               int baseColor = Renderer2D.ColorUtil.getMainColor(16, 0);
               int color1 = Renderer2D.ColorUtil.multDark(baseColor, 0.7F);
               int red = (int)(((color1 >> 16 & 0xFF) + (Math.min(255, (int)((baseColor >> 16 & 0xFF) * 1.3F)))) * 0.5F);
               int green = (int)(((color1 >> 8 & 0xFF) + (Math.min(255, (int)((baseColor >> 8 & 0xFF) * 1.3F)))) * 0.5F);
               int blue = (int)(((color1 & 0xFF) + (Math.min(255, (int)((baseColor & 0xFF) * 1.3F)))) * 0.5F);
               int colorModuleText = 0xFF000000 | red << 16 | green << 8 | blue;
               r2.text(FontRegistry.INTER_MEDIUM, translate.getX() + x + 6.0F, textY, 32.0F, textCache.name, colorModuleText);
               count++;
            }
         }

         ScaleUtil.scale_post(r2);
         r2.popScale();
      }
   }
}
