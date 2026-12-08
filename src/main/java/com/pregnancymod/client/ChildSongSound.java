package com.pregnancymod.client;

import com.pregnancymod.ModSounds;
import com.pregnancymod.entity.ChildEntity;
import com.pregnancymod.network.ChildSongPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

/** Песня, которая звучит из ребёнка и следует за ним. Сообщает серверу, когда доиграла. */
public class ChildSongSound extends AbstractTickableSoundInstance {
    private final ChildEntity child;
    private int age;

    public ChildSongSound(ChildEntity child) {
        super(ModSounds.SONG.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.child = child;
        this.looping = false;
        this.delay = 0;
        this.volume = 1.5F;
        this.pitch = 1.0F;
        this.x = child.getX();
        this.y = child.getY();
        this.z = child.getZ();
    }

    @Override
    public void tick() {
        this.age++;
        if (this.child.isRemoved() || !this.child.isAlive() || !this.child.isSinging()) {
            this.stop();
            return;
        }
        this.x = this.child.getX();
        this.y = this.child.getY();
        this.z = this.child.getZ();

        // Песня доиграла (или файла нет): сообщаем серверу, чтобы кнопка снова стала "Спеть песню".
        if (this.age > 20 && !Minecraft.getInstance().getSoundManager().isActive(this)) {
            this.stop();
            if (Minecraft.getInstance().getConnection() != null) {
                PacketDistributor.sendToServer(new ChildSongPayload(this.child.getId(), false));
            }
        }
    }
}
