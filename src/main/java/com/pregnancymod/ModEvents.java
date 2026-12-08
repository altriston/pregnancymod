package com.pregnancymod;

import com.pregnancymod.entity.ChildEntity;
import com.pregnancymod.network.ChildSongPayload;
import com.pregnancymod.network.UpdateChildPayload;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = PregnancyMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModRegistry.CHILD.get(), ChildEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(UpdateChildPayload.TYPE, UpdateChildPayload.STREAM_CODEC, UpdateChildPayload::handle);
        registrar.playToServer(ChildSongPayload.TYPE, ChildSongPayload.STREAM_CODEC, ChildSongPayload::handle);
    }
}
