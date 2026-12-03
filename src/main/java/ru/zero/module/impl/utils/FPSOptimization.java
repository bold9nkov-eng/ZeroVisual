package ru.zero.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import ru.zero.module.api.Category;
import ru.zero.module.api.IModule;
import ru.zero.module.api.Module;
import ru.zero.module.api.setting.Setting;
import ru.zero.module.api.setting.impl.BooleanSetting;
import ru.zero.module.api.setting.impl.SliderSetting;
import ru.zero.util.render.core.RenderFrameMetrics;

/**
 * Central performance policy for expensive visual modules.
 * Every option is opt-in except adaptive quality, which is enabled by default.
 */
@IModule(
      name = "FPS Optimization",
      description = "Отдельный центр оптимизации FPS для визуальных модулей",
      category = Category.FPS,
      bind = -1
)
@Environment(EnvType.CLIENT)
public final class FPSOptimization extends Module {
   public static final BooleanSetting adaptiveQuality = new BooleanSetting("Умное качество по FPS", true);
   public static final BooleanSetting reduceTrajectorySteps = new BooleanSetting("Упрощать траектории", true);
   public static final BooleanSetting trajectoryParticles = new BooleanSetting("Частицы траекторий", true);
   public static final BooleanSetting limitProjectiles = new BooleanSetting("Лимит снарядов", true);
   public static final BooleanSetting throttleEntityScan = new BooleanSetting("Реже сканировать сущности", true);
   public static final BooleanSetting entityCulling = new BooleanSetting("Отсечение невидимых сущностей", true);
   public static final BooleanSetting limitEspDistance = new BooleanSetting("Ограничить дальность ESP", false);
   public static final BooleanSetting espGlow = new BooleanSetting("Свечение ESP", true);
   public static final BooleanSetting hudShadows = new BooleanSetting("Тени HUD", true);
   public static final BooleanSetting hudBlur = new BooleanSetting("Размытие HUD", true);
   public static final BooleanSetting menuBlur = new BooleanSetting("Размытие меню", true);
   public static final BooleanSetting hudAnimations = new BooleanSetting("Анимации HUD", true);
   public static final BooleanSetting cosmeticDetail = new BooleanSetting("Детализация косметики", true);
   public static final BooleanSetting trailParticles = new BooleanSetting("Частицы следов", true);
   public static final BooleanSetting hitParticles = new BooleanSetting("Частицы попаданий", true);
   public static final BooleanSetting targetEffects = new BooleanSetting("Эффекты цели", true);
   public static final BooleanSetting weatherEffects = new BooleanSetting("Погодные эффекты", true);
   public static final BooleanSetting worldFog = new BooleanSetting("Туман мира", true);
   public static final BooleanSetting pauseInMenus = new BooleanSetting("Пауза визуалов в меню", false);
   public static final BooleanSetting showPerformance = new BooleanSetting("Монитор производительности", false);

   public static final SliderSetting targetFps = new SliderSetting("Целевой FPS", 60.0F, 30.0F, 240.0F, 5.0F, false);
   public static final SliderSetting maxProjectileCount = new SliderSetting("Макс. снарядов", 12.0F, 4.0F, 32.0F, 1.0F, false);
   public static final SliderSetting maxEspDistance = new SliderSetting("Дальность ESP", 48.0F, 16.0F, 128.0F, 4.0F, false);

   public FPSOptimization() {
      this.addSettings(new Setting[] {
            adaptiveQuality, reduceTrajectorySteps, trajectoryParticles, limitProjectiles,
            throttleEntityScan, entityCulling, limitEspDistance, espGlow, hudShadows,
            hudBlur, menuBlur, hudAnimations, cosmeticDetail, trailParticles, hitParticles,
            targetEffects, weatherEffects, worldFog, pauseInMenus, showPerformance,
            targetFps, maxProjectileCount, maxEspDistance
      });
   }

   private static FPSOptimization instance() {
      if (ru.zero.Zero.get == null || ru.zero.Zero.get.manager == null) return null;
      return ru.zero.Zero.get.manager.get(FPSOptimization.class);
   }

   public static boolean active() {
      FPSOptimization module = instance();
      return module != null && module.enable;
   }

   public static double currentFps() {
      return RenderFrameMetrics.getInstance().snapshot().framesPerSecond();
   }

   public static int projectileSteps(int configured) {
      if (!active() || !reduceTrajectorySteps.get()) return configured;
      int steps = configured;
      if (adaptiveQuality.get()) {
         double fps = currentFps();
         if (fps > 0.0 && fps < targetFps.current) {
            double ratio = Math.max(0.30, Math.min(1.0, fps / targetFps.current));
            steps = (int) Math.round(steps * ratio);
         }
      }
      return Math.max(16, steps);
   }

   public static int projectileLimit() {
      if (!active() || !limitProjectiles.get()) return 24;
      int configured = Math.max(4, Math.round(maxProjectileCount.current));
      if (adaptiveQuality.get()) {
         double fps = currentFps();
         if (fps > 0.0 && fps < targetFps.current) {
            configured = Math.max(4, (int) Math.round(configured * Math.max(0.35, fps / targetFps.current)));
         }
      }
      return configured;
   }

   public static boolean renderTrajectoryParticles() {
      return !active() || trajectoryParticles.get();
   }

   public static boolean renderTrailParticles() {
      return !active() || trailParticles.get();
   }

   public static boolean renderHitParticles() {
      return !active() || hitParticles.get();
   }

   public static boolean renderTargetEffects() {
      return !active() || targetEffects.get();
   }

   public static boolean renderEspGlow() {
      return !active() || espGlow.get();
   }

   public static boolean renderHudShadows() {
      return !active() || hudShadows.get();
   }

   public static boolean renderHudBlur() {
      return !active() || hudBlur.get();
   }

   public static boolean renderMenuBlur() {
      return !active() || menuBlur.get();
   }

   public static boolean renderCosmeticDetail() {
      return !active() || cosmeticDetail.get();
   }

   public static double espDistanceSquared() {
      if (!active() || !limitEspDistance.get()) return Double.POSITIVE_INFINITY;
      double distance = Math.max(16.0, maxEspDistance.current);
      return distance * distance;
   }
}
