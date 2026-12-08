package com.pregnancymod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    private ModSounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, PregnancyMod.MODID);

    /** Песня ребёнка. Файл: assets/pregnancymod/sounds/song.ogg (см. sounds.json). */
    public static final DeferredHolder<SoundEvent, SoundEvent> SONG =
            SOUNDS.register("child.song", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(PregnancyMod.MODID, "child.song")));
}
