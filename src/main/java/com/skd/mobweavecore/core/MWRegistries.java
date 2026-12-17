// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 1.21.1).
package com.skd.mobweavecore.core;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/**
 * All registries of the library. On Fabric everything is registered eagerly through
 * {@link Registry#register}, so consumer mods can call the public helpers from their own
 * {@code onInitialize} and use the returned holders straight away.
 */
public final class MWRegistries {

    /** Tameable data every entity in {@code MMTameableEntries} can carry. */
    public static final AttachmentType<TameableEntityHandler> TAMEABLE = AttachmentRegistry.<TameableEntityHandler>builder()
            .initializer(TameableEntityHandler::new)
            .persistent(TameableEntityHandler.CODEC)
            .copyOnDeath()
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "tameable"));

    /** Variant data every entity in {@code MMVariantEntries} can carry. */
    public static final AttachmentType<VariantEntityHandler> VARIANT = AttachmentRegistry.<VariantEntityHandler>builder()
            .initializer(VariantEntityHandler::new)
            .persistent(VariantEntityHandler.CODEC)
            .copyOnDeath()
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "variant"));

    /** Colored slime breaking particle, replacing the original {@code ParticleBreakingColored}. */
    public static final SimpleParticleType PARTICLE_BREAKING_COLORED = FabricParticleTypes.simple(false);

    /** Large flame particle, replacing the original {@code ParticleLargeFlame}. */
    public static final SimpleParticleType PARTICLE_LARGE_FLAME = FabricParticleTypes.simple(false);

    /** Attributes of every entity type registered through this class. */
    private static final java.util.Map<EntityType<?>, AttributeSupplier> ATTRIBUTES = new java.util.HashMap<>();

    private MWRegistries() {}

    public static void register() {
        // Attachments are registered by AttachmentRegistry.buildAndRegister above; particles and
        // all items/entities contributed by consumer mods are registered by the helpers below.
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "breaking_colored"), PARTICLE_BREAKING_COLORED);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, "large_flame"), PARTICLE_LARGE_FLAME);

        // No data component types are declared by the library; consumer mods register their own.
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
    public static <T extends Entity> RegistryHolder<EntityType<T>> registerEntity(
            String name, EntityType.EntityFactory<T> factory, net.minecraft.world.entity.MobCategory category,
            float width, float height, int trackingRange, int updateInterval, int[] eggColors) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, name);
        EntityType<T> type = EntityType.Builder.of(factory, category)
                .sized(width, height)
                .clientTrackingRange(trackingRange)
                .updateInterval(updateInterval)
                .build(id.toString());
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
        RegistryHolder<EntityType<T>> holder = new RegistryHolder<>(id, type);

        if (eggColors != null && eggColors.length == 2) {
            ResourceLocation eggId = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, name + "_spawn_egg");
            Item egg = new SpawnEggItem((EntityType<? extends Mob>) type,
                    eggColors[0], eggColors[1], new Item.Properties());
            Registry.register(BuiltInRegistries.ITEM, eggId, egg);
        }

        return holder;
    }

    /** Registers the attributes for an entity type, applied through FabricDefaultAttributeRegistry. */
    public static void registerAttributes(EntityType<?> entityType, AttributeSupplier attributes) {
        ATTRIBUTES.put(entityType, attributes);
        FabricDefaultAttributeRegistry.register((EntityType<? extends LivingEntity>) entityType, attributes);
    }

    public static java.util.Map<EntityType<?>, AttributeSupplier> getAttributes() {
        return java.util.Collections.unmodifiableMap(ATTRIBUTES);
    }

    /** Convenience accessor for the base item class of the library. */
    public static RegistryHolder<Item> registerItem(String name, java.util.function.Supplier<? extends Item> supplier) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MobweaveCore.MODID, name);
        Item item = supplier.get();
        Registry.register(BuiltInRegistries.ITEM, id, item);
        return new RegistryHolder<>(id, item);
    }
}
