package com.countozaki.treeyeeter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class TreeBundleRenderer extends BlockEntityWithoutLevelRenderer {
    public TreeBundleRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        CustomData custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (custom == null) return;

        CompoundTag data = custom.copyTag();
        if (!data.contains("blocks", CompoundTag.TAG_LIST)) return;
        ListTag blocks = data.getList("blocks", CompoundTag.TAG_COMPOUND);
        if (blocks.isEmpty()) return;

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag entry = blocks.getCompound(i);
            int x = entry.getInt("x"), y = entry.getInt("y"), z = entry.getInt("z");
            minX = Math.min(minX, x); maxX = Math.max(maxX, x);
            minY = Math.min(minY, y); maxY = Math.max(maxY, y);
            minZ = Math.min(minZ, z); maxZ = Math.max(maxZ, z);
        }

        // Keep the whole captured tree visible in the hand/inventory while preserving
        // its real block-by-block silhouette and textures.
        float scale = displayContext == ItemDisplayContext.GUI ? 0.075F : 0.12F;
        float centerX = (minX + maxX + 1) / 2.0F;
        float centerY = (minY + maxY + 1) / 2.0F;
        float centerZ = (minZ + maxZ + 1) / 2.0F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.48F, 0.5F);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-centerX, -centerY, -centerZ);

        var blockRenderer = Minecraft.getInstance().getBlockRenderer();
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag entry = blocks.getCompound(i);
            BlockState state = Block.stateById(entry.getInt("state"));
            if (state.isAir()) continue;
            poseStack.pushPose();
            poseStack.translate(entry.getInt("x"), entry.getInt("y"), entry.getInt("z"));
            blockRenderer.renderSingleBlock(state, poseStack, buffers, packedLight, packedOverlay);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
