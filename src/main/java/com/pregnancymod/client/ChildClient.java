package com.pregnancymod.client;

import com.pregnancymod.entity.ChildEntity;

import net.minecraft.client.Minecraft;

/** Клиентские вызовы, вынесенные отдельно, чтобы выделенный сервер не загружал клиентский код. */
public final class ChildClient {
    private ChildClient() {}

    public static void startSong(ChildEntity child) {
        Minecraft.getInstance().getSoundManager().play(new ChildSongSound(child));
    }

    public static void openScreen(ChildEntity child) {
        Minecraft.getInstance().setScreen(new ChildScreen(child));
    }
}
