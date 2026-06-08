package com.example.examplemod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(ExampleMod.MODID)
public class ExampleMod {
    public static final String MODID = "entitymod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ExampleMod(FMLJavaModLoadingContext context) {
        IEventBus contextBus = context.getModEventBus();
        com.example.examplemod.ModRegistry.register(contextBus);
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEventSubscriber {
        @SubscribeEvent
        public static void entityAttributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent event) {
            event.put(com.example.examplemod.ModRegistry.AGOTI.get(), com.example.examplemod.AgotiEntity.createAttributes().build());
            event.put(com.example.examplemod.ModRegistry.ALDRYX.get(), com.example.examplemod.AldryxEntity.createAttributes().build());
            event.put(com.example.examplemod.ModRegistry.SOLAZAR.get(), com.example.examplemod.SolazarEntity.createAttributes().build());
            event.put(com.example.examplemod.ModRegistry.NIKUSA.get(), com.example.examplemod.NikusaEntity.createAttributes().build());
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            // NoopRenderer работает со всеми типами мобов без конфликтов и ошибок дженериков
            event.registerEntityRenderer(com.example.examplemod.ModRegistry.AGOTI.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            event.registerEntityRenderer(com.example.examplemod.ModRegistry.ALDRYX.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            event.registerEntityRenderer(com.example.examplemod.ModRegistry.SOLAZAR.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            event.registerEntityRenderer(com.example.examplemod.ModRegistry.NIKUSA.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        }
    }
}
