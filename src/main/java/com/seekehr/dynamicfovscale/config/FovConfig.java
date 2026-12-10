package com.seekehr.dynamicfovscale.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class FovConfig {
    public static final float MIN_SCALE = 0.0F;
    public static final float MAX_SCALE = 2.0F;

    public static boolean enabled = true;
    /** 1.0 = vanilla effect, 0.0 = no FOV change, 2.0 = double. */
    public static float sprintScale = 1.0F;
    public static float flyScale = 1.0F;
    public static float speedScale = 1.0F;

    private static Configuration config;

    private FovConfig() {}

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        enabled = config.getBoolean("enabled", Configuration.CATEGORY_GENERAL, true, "Enable custom dynamic FOV scaling");
        sprintScale = config.getFloat("sprintScale", Configuration.CATEGORY_GENERAL, 1.0F, MIN_SCALE, MAX_SCALE, "Sprinting FOV scale (1.0 = vanilla)");
        flyScale = config.getFloat("flyScale", Configuration.CATEGORY_GENERAL, 1.0F, MIN_SCALE, MAX_SCALE, "Flying FOV scale (1.0 = vanilla)");
        speedScale = config.getFloat("speedScale", Configuration.CATEGORY_GENERAL, 1.0F, MIN_SCALE, MAX_SCALE, "Speed effect FOV scale (1.0 = vanilla)");
        if (config.hasChanged()) config.save();
    }

    public static void save() {
        if (config == null) return;
        config.get(Configuration.CATEGORY_GENERAL, "enabled", true).set(enabled);
        config.get(Configuration.CATEGORY_GENERAL, "sprintScale", 1.0D).set(sprintScale);
        config.get(Configuration.CATEGORY_GENERAL, "flyScale", 1.0D).set(flyScale);
        config.get(Configuration.CATEGORY_GENERAL, "speedScale", 1.0D).set(speedScale);
        config.save();
    }

    public static void reset() {
        enabled = true;
        sprintScale = 1.0F;
        flyScale = 1.0F;
        speedScale = 1.0F;
    }

    public static float clamp(float v) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, v));
    }
}
