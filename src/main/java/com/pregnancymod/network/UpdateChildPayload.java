package com.pregnancymod.network;

import com.pregnancymod.PregnancyMod;
import com.pregnancymod.entity.ChildEntity;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Клиент -> сервер: новое имя ребёнка и режим "следовать / стоять". */
public record UpdateChildPayload(int entityId, String name, boolean following) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateChildPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PregnancyMod.MODID, "update_child"));

    public static final StreamCodec<ByteBuf, UpdateChildPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, UpdateChildPayload::entityId,
            ByteBufCodecs.STRING_UTF8, UpdateChildPayload::name,
            ByteBufCodecs.BOOL, UpdateChildPayload::following,
            UpdateChildPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateChildPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            Entity entity = player.level().getEntity(payload.entityId());
            if (!(entity instanceof ChildEntity child) || !child.isAlive() || player.distanceToSqr(child) > 100.0D) {
                return;
            }

            String name = payload.name().trim();
            if (name.length() > 32) {
                name = name.substring(0, 32);
            }
            if (name.isEmpty()) {
                child.setCustomName(null);
                child.setCustomNameVisible(false);
            } else {
                child.setCustomName(Component.literal(name));
                child.setCustomNameVisible(true);
            }

            if (payload.following()) {
                child.setFollowTarget(player.getUUID());
            }
            child.setFollowing(payload.following());
        });
    }
}
