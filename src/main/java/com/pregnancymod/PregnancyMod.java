package com.pregnancymod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(PregnancyMod.MODID)
public class PregnancyMod {
    public static final String MODID = "pregnancymod";

    /** Длительность беременности в игровых днях. */
    public static final int PREGNANCY_DAYS = 10;
    /** Максимальная дистанция для /impregnate, в блоках. */
    public static final double MAX_DISTANCE = 1.0D;

    public PregnancyMod(IEventBus modEventBus) {
        ModRegistry.ENTITIES.register(modEventBus);
        ModRegistry.ATTACHMENTS.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
    }
}
