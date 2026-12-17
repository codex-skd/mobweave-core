// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Minecraft Forge 26.1.2).
package com.skd.mobweavecore.core;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.CapabilityTameableEntity;
import com.skd.mobweavecore.common.capabilities.CapabilityVariantEntity;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * All deferred registries of the library. Everything is registered on the mod event bus so
 * that consumer mods only have to construct {@link MobweaveCore} and use this registry.
 */
public final class MWRegistries {
    /** Registry of the entity types declared by this library (no entities are declared by default). */
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MobweaveCore.MODID);

    /** Registry of the base items of the library. */
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MobweaveCore.MODID);

    /** Tameable data every entity in {@code MMTameableEntries} can carry, exposed as a Forge capability. */
    public static final Capability<TameableEntityHandler> TAMEABLE = CapabilityTameableEntity.CAPABILITY;

    /** Variant data every entity in {@code MMVariantEntries} can carry, exposed as a Forge capability. */
    public static final Capability<VariantEntityHandler> VARIANT = CapabilityVariantEntity.CAPABILITY;

    /** Registry of the particles of the library. */
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MobweaveCore.MODID);

    /** Colored slime breaking particle, replacing the original {@code ParticleBreakingColored}. */
    public static final RegistryObject<SimpleParticleType> PARTICLE_BREAKING_COLORED = PARTICLES.register(
            "breaking_colored", () -> new SimpleParticleType(false));

    /** Large flame particle, replacing the original {@code ParticleLargeFlame}. */
    public static final RegistryObject<SimpleParticleType> PARTICLE_LARGE_FLAME = PARTICLES.register(
            "large_flame", () -> new SimpleParticleType(false));

    /** Registry of the data component types of the library. */
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MobweaveCore.MODID);

    /** Attributes of every entity type registered through this class. */
    private static final java.util.Map<EntityType<?>, AttributeSupplier> ATTRIBUTES = new java.util.HashMap<>();

    private MWRegistries() {}

    public static void register(BusGroup modBusGroup) {
        ENTITIES.register(modBusGroup);
        ITEMS.register(modBusGroup);
        PARTICLES.register(modBusGroup);
        DATA_COMPONENTS.register(modBusGroup);
    }

    /**
     * Registers an entity type and, when an egg is requested, the corresponding spawn egg item.
     *
     * @param name     registry name
     * @param factory  entity factory
     * @param category creature category
     * @param width    entity width
     * @param height   entity height
     * @param eggColors background/foreground colour of the spawn egg, or null for no egg
     */
    public static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> registerEntity(
            String name, EntityType.EntityFactory<T> factory, net.minecraft.world.entity.MobCategory category,
            float width, float height, int trackingRange, int updateInterval, int[] eggColors) {
        RegistryObject<EntityType<T>> holder = ENTITIES.register(name,
                () -> EntityType.Builder.of(factory, category)
                        .sized(width, height)
                        .clientTrackingRange(trackingRange)
                        .updateInterval(updateInterval)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE,
                                Identifier.fromNamespaceAndPath(MobweaveCore.MODID, name))));

        if (eggColors != null && eggColors.length == 2) {
            // 26.1.2 spawn eggs store their entity type in a data component; the old
            // background/foreground colours have no equivalent and are ignored.
            registerItem(name + "_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(
                    (EntityType<? extends net.minecraft.world.entity.Mob>) holder.get())));
        }

        return holder;
    }

    /** Registers the attributes for an entity type, applied when {@code EntityAttributeCreationEvent} fires. */
    public static void registerAttributes(EntityType<?> entityType, AttributeSupplier attributes) {
        ATTRIBUTES.put(entityType, attributes);
    }

    public static java.util.Map<EntityType<?>, AttributeSupplier> getAttributes() {
        return java.util.Collections.unmodifiableMap(ATTRIBUTES);
    }

    /**
     * Convenience accessor for the base item class of the library. Since 1.21.2 an item needs its id in its
     * {@link Item.Properties} before it is constructed, so the supplier must call {@code setId}; prefer the
     * {@code Function} overload below, which does it for you.
     */
    public static RegistryObject<Item> registerItem(String name, java.util.function.Supplier<? extends Item> supplier) {
        return ITEMS.register(name, supplier);
    }

    /** Registers an item built from properties that already carry the item id. */
    public static RegistryObject<Item> registerItem(String name, java.util.function.Function<Item.Properties, ? extends Item> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(ITEMS.key(name))));
    }
}
