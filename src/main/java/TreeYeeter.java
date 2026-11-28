package com.countozaki.treeyeeter;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

@Mod(TreeYeeter.MOD_ID)
public final class TreeYeeter {
    public static final String MOD_ID = "treeyeeter";
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredItem<Item> TREE_GRABBER = ITEMS.register("tree_grabber",
            () -> new TreeGrabberItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> TREE_BUNDLE = ITEMS.register("tree_bundle",
            () -> new TreeBundleItem(new Item.Properties().stacksTo(1)));

    public TreeYeeter(IEventBus modBus) {
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.register(TreeImpactHandler.class);
    }
}
