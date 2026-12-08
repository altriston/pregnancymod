package com.pregnancymod.network;

import com.pregnancymod.PregnancyMod;
import com.pregnancymod.entity.ChildEntity;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Клиент -> сервер: начать или закончить песню (в том числе когда песня доиграла до конца). */
public record ChildSongPayload(int entityId, boolean singing) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ChildSongPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PregnancyMod.MODID, "child_song"));

    public static final StreamCodec<ByteBuf, ChildSongPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ChildSongPayload::entityId,
            ByteBufCodecs.BOOL, ChildSongPayload::singing,
            ChildSongPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChildSongPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            Entity entity = player.level().getEntity(payload.entityId());
            if (!(entity instanceof ChildEntity child) || !child.isAlive()) {
                return;
            }
            // начать песню можно только рядом; сообщение "песня закончилась" принимаем и издалека
            double maxDistSq = payload.singing() ? 100.0D : 1024.0D;
            if (player.distanceToSqr(child) > maxDistSq) {
                return;
            }
            child.setSinging(payload.singing());
        });
    }
}
