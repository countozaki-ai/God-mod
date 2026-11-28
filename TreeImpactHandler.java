package com.countozaki.treeyeeter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class TreeImpactHandler {
    private TreeImpactHandler() {}

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof ItemEntity itemEntity) || entity.level().isClientSide()) return;
        ItemStack stack = itemEntity.getItem();
        if (!stack.is(TreeYeeter.TREE_BUNDLE.get())) return;
        CustomData custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (custom == null) return;
        // Give the thrown tree a moment to travel before checking for impact/rest.
        if (itemEntity.tickCount < 8) return;
        Vec3 motion = itemEntity.getDeltaMovement();
        if (!itemEntity.onGround() && motion.horizontalDistanceSqr() > 0.012 && Math.abs(motion.y) > 0.12) return;
        if (!(entity.level() instanceof ServerLevel level)) return;

        CompoundTag tag = custom.copyTag();
        int logs = Math.max(1, Math.min(192, tag.getInt("logs")));
        int leaves = Math.max(0, Math.min(1152, tag.getInt("leaves")));
        int apples = Math.max(0, Math.min(32, tag.getInt("apples")));
        String woodId = tag.getString("wood");
        String woodPath = woodId.substring(woodId.indexOf(':') + 1).replace("stripped_", "");
        String namespace = woodId.contains(":") ? woodId.substring(0, woodId.indexOf(':')) : "minecraft";
        String plankPath = woodPath.replace("_log", "_planks").replace("_wood", "_planks")
                .replace("_stem", "_planks").replace("_hyphae", "_planks");
        var plank = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(namespace, plankPath));
        if (plank == Items.AIR) plank = Items.OAK_PLANKS;
        String saplingPath = woodPath.replace("_log", "").replace("_wood", "").replace("_stem", "").replace("_hyphae", "") + "_sapling";
        var sapling = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(namespace, saplingPath));

        BlockPos pos = itemEntity.blockPosition();
        int plankCount = logs * 4;
        while (plankCount > 0) {
            int amount = Math.min(64, plankCount);
            level.addFreshEntity(new ItemEntity(level, itemEntity.getX(), itemEntity.getY() + 0.25, itemEntity.getZ(), new ItemStack(plank, amount)));
            plankCount -= amount;
        }
        int saplings = leaves == 0 || sapling == Items.AIR ? 0 : Math.max(1, leaves / 18);
        for (int i = 0; i < saplings; i++) {
            level.addFreshEntity(new ItemEntity(level, itemEntity.getX(), itemEntity.getY() + 0.3, itemEntity.getZ(), new ItemStack(sapling)));
        }
        for (int i = 0; i < apples; i++) {
            level.addFreshEntity(new ItemEntity(level, itemEntity.getX(), itemEntity.getY() + 0.3, itemEntity.getZ(), new ItemStack(Items.APPLE)));
        }
        level.sendParticles(ParticleTypes.CLOUD, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), 24, 0.55, 0.35, 0.55, 0.08);
        level.sendParticles(ParticleTypes.CRIT, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), 12, 0.45, 0.35, 0.45, 0.12);
        itemEntity.discard();
    }
}
