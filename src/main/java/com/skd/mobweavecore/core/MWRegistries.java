// Port of Multi Mob Core by Daveyx0 (CC BY-NC 3.0). The original work has been modified (ported to Fabric 26.1.2).
package com.skd.mobweavecore.core;

import java.util.function.Function;

import com.skd.mobweavecore.MobweaveCore;
import com.skd.mobweavecore.common.capabilities.TameableEntityHandler;
import com.skd.mobweavecore.common.capabilities.VariantEntityHandler;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
            .buildAndRegister(Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "tameable"));

    /** Variant data every entity in {@code MMVariantEntries} can carry. */
    public static final AttachmentType<VariantEntityHandler> VARIANT = AttachmentRegistry.<VariantEntityHandler>builder()
            .initializer(VariantEntityHandler::new)
            .persistent(VariantEntityHandler.CODEC)
            .copyOnDeath()
            .buildAndRegister(Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "variant"));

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
                Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "breaking_colored"), PARTICLE_BREAKING_COLORED);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MobweaveCore.MODID, "large_flame"), PARTICLE_LARGE_FLAME);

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
        Identifier id = Identifier.fromNamespaceAndPath(MobweaveCore.MODID, name);
        EntityType<T> type = EntityType.Builder.of(factory, category)
                .sized(width, height)
                .clientTrackingRange(trackingRange)
                .updateInterval(updateInterval)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, id));
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
        RegistryHolder<EntityType<T>> holder = new RegistryHolder<>(id, type);

        if (eggColors != null && eggColors.length == 2) {
            Identifier eggId = Identifier.fromNamespaceAndPath(MobweaveCore.MODID, name + "_spawn_egg");
            // 26.1.2 spawn eggs store their entity type in a data component; the old
            // background/foreground colours have no equivalent and are ignored.
            Item egg = new SpawnEggItem(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, eggId))
                    .spawnEgg((EntityType<? extends Mob>) type));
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

    /**
     * Convenience accessor for the base item class of the library. Since 1.21.2 an item needs its id in its
     * {@link Item.Properties} before it is constructed, so the supplier must call {@code setId}; prefer the
     * {@code Function} overload below, which does it for you.
     */
    public static RegistryHolder<Item> registerItem(String name, java.util.function.Supplier<? extends Item> supplier) {
        Identifier id = Identifier.fromNamespaceAndPath(MobweaveCore.MODID, name);
        Item item = supplier.get();
        Registry.register(BuiltInRegistries.ITEM, id, item);
        return new RegistryHolder<>(id, item);
    }

    /** Registers an item built from properties that already carry the item id. */
    public static RegistryHolder<Item> registerItem(String name, Function<Item.Properties, ? extends Item> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(MobweaveCore.MODID, name);
        Item item = factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
        Registry.register(BuiltInRegistries.ITEM, id, item);
        return new RegistryHolder<>(id, item);
    }
}
