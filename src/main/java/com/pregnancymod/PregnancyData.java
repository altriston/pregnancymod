package com.pregnancymod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Состояние беременности игрока. dueDay < 0 означает "не беременна".
 * dueDay - номер игрового дня (dayTime / 24000), начиная с которого срок считается прошедшим.
 */
public record PregnancyData(long dueDay, boolean notified) {
    public static final PregnancyData NONE = new PregnancyData(-1L, false);

    public static final Codec<PregnancyData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("due_day").forGetter(PregnancyData::dueDay),
            Codec.BOOL.fieldOf("notified").forGetter(PregnancyData::notified)
    ).apply(instance, PregnancyData::new));

    public boolean pregnant() {
        return dueDay >= 0;
    }

    public boolean isDue(long currentDay) {
        return pregnant() && currentDay >= dueDay;
    }
}
