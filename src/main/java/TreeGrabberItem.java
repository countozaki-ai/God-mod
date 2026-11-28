package com.countozaki.treeyeeter;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public class TreeGrabberItem extends Item {
    private static final String DATA_KEY = "TreeYeeterData";
    private static final int MAX_LOGS = 192;
    private static final int LEAF_RADIUS = 6;

    public TreeGrabberItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack held = context.getItemInHand();
        if (player == null || level.isClientSide()) return InteractionResult.SUCCESS;
        if (held.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
            player.displayClientMessage(Component.literal("Throw the tree you're already holding first!"), true);
            return InteractionResult.CONSUME;
        }
        BlockPos origin = context.getClickedPos();
        if (!level.getBlockState(origin).is(BlockTags.LOGS)) return InteractionResult.PASS;

        Set<BlockPos> logs = collectLogs(level, origin);
        if (logs.isEmpty()) return InteractionResult.PASS;
        Set<BlockPos> leaves = collectLeaves(level, logs);
        String woodId = BuiltInRegistries.BLOCK.getKey(level.getBlockState(origin).getBlock()).toString();
        boolean oak = woodId.contains("oak");

        // Save the exact block layout and block states so the captured item can render
        // as the actual tree, not as a flat icon.
        ListTag blockData = new ListTag();
        Set<BlockPos> allTreeBlocks = new HashSet<>();
        allTreeBlocks.addAll(logs);
        allTreeBlocks.addAll(leaves);
        for (BlockPos pos : allTreeBlocks) {
            BlockState state = level.getBlockState(pos);
            CompoundTag entry = new CompoundTag();
            entry.putInt("x", pos.getX() - origin.getX());
            entry.putInt("y", pos.getY() - origin.getY());
            entry.putInt("z", pos.getZ() - origin.getZ());
            entry.putInt("state", Block.getId(state));
            blockData.add(entry);
        }

        // Remove only the connected tree parts after the full collection is known.
        for (BlockPos pos : leaves) level.removeBlock(pos, false);
        for (BlockPos pos : logs) level.removeBlock(pos, false);

        int apples = oak ? Math.max(0, leaves.size() / 28) : 0;
        CompoundTag tag = new CompoundTag();
        tag.putInt("logs", logs.size());
        tag.putInt("leaves", leaves.size());
        tag.putInt("apples", apples);
        tag.putString("wood", woodId);
        tag.put("blocks", blockData);
        ItemStack treeItem = new ItemStack(TreeYeeter.TREE_BUNDLE.get());
        treeItem.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.of(tag));
        treeItem.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                Component.literal("the fuck u doin with a tree..."));
        player.setItemInHand(context.getHand(), treeItem);
        player.displayClientMessage(Component.literal("Tree captured as an item: " + logs.size()
                + " logs, " + leaves.size() + " leaves. YEET IT!"), true);
        return InteractionResult.CONSUME;
    }

    private static Set<BlockPos> collectLogs(Level level, BlockPos start) {
        Set<BlockPos> found = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        while (!queue.isEmpty() && found.size() < MAX_LOGS) {
            BlockPos pos = queue.removeFirst();
            if (!found.add(pos)) continue;
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!found.contains(next) && level.getBlockState(next).is(BlockTags.LOGS)) queue.addLast(next.immutable());
            }
        }
        return found;
    }

    private static Set<BlockPos> collectLeaves(Level level, Set<BlockPos> logs) {
        Set<BlockPos> leaves = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> checked = new HashSet<>();
        for (BlockPos log : logs) {
            for (int x = -LEAF_RADIUS; x <= LEAF_RADIUS; x++)
                for (int y = -LEAF_RADIUS; y <= LEAF_RADIUS; y++)
                    for (int z = -LEAF_RADIUS; z <= LEAF_RADIUS; z++) {
                        BlockPos p = log.offset(x, y, z);
                        if (checked.add(p) && level.getBlockState(p).is(BlockTags.LEAVES)) leaves.add(p.immutable());
                    }
        }
        return leaves;
    }
}
