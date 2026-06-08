package com.example.examplemod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRegistry {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "entitymod");

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "entitymod");

    public static final RegistryObject<EntityType<AgotiEntity>> AGOTI = ENTITY_TYPES.register("agoti",
            () -> EntityType.Builder.of(AgotiEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("agoti"));

    public static final RegistryObject<EntityType<AldryxEntity>> ALDRYX = ENTITY_TYPES.register("aldryx",
            () -> EntityType.Builder.of(AldryxEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("aldryx"));

    public static final RegistryObject<EntityType<SolazarEntity>> SOLAZAR = ENTITY_TYPES.register("solazar",
            () -> EntityType.Builder.of(SolazarEntity::new, MobCategory.MONSTER).sized(0.6F, 2.2F).build("solazar"));

    public static final RegistryObject<EntityType<NikusaEntity>> NIKUSA = ENTITY_TYPES.register("nikusa",
            () -> EntityType.Builder.of(NikusaEntity::new, MobCategory.CREATURE).sized(0.6F, 2.4F).build("nikusa"));

    public static final RegistryObject<Item> AGOTI_SPAWN_EGG = ITEMS.register("agoti_spawn_egg",
            () -> new ForgeSpawnEggItem(AGOTI, 0x000000, 0x555555, new Item.Properties()));

    public static final RegistryObject<Item> ALDRYX_SPAWN_EGG = ITEMS.register("aldryx_spawn_egg",
            () -> new ForgeSpawnEggItem(ALDRYX, 0xAA0000, 0xFF5555, new Item.Properties()));

    public static final RegistryObject<Item> SOLAZAR_SPAWN_EGG = ITEMS.register("solazar_spawn_egg",
            () -> new ForgeSpawnEggItem(SOLAZAR, 0x0000AA, 0x5555FF, new Item.Properties()));

    public static final RegistryObject<Item> NIKUSA_SPAWN_EGG = ITEMS.register("nikusa_spawn_egg",
            () -> new ForgeSpawnEggItem(NIKUSA, 0xFFC0CB, 0xFFFFFF, new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        ENTITY_TYPES.register(eventBus);
    }
}
