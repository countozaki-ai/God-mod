package com.countozaki.treeyeeter;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TreeBundleItem extends Item {
    public TreeBundleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        CustomData data = held.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (data == null) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.literal("This tree item has no tree data."), true);
            }
            return InteractionResultHolder.pass(held);
        }

        if (!level.isClientSide()) {
            ItemStack projectileStack = held.copyWithCount(1);
            ItemEntity projectile = new ItemEntity(level, player.getX(), player.getEyeY() - 0.15,
                    player.getZ(), projectileStack);
            Vec3 look = player.getLookAngle();
            projectile.setDeltaMovement(look.scale(1.45).add(0, 0.18, 0));
            projectile.setPickUpDelay(40);
            level.addFreshEntity(projectile);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.WOOD_BREAK,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.65F);
            level.addParticle(ParticleTypes.CLOUD, player.getX(), player.getEyeY() - 0.2,
                    player.getZ(), 0, 0.02, 0);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
    }
}
