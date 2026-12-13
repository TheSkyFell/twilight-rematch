package com.mintmachine.rematch;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Twilight Rematch: a Rematch Sigil used inside a conquered Twilight Forest boss lair puts the boss's spawner back
 * and marks the lair as not conquered, so the boss can be fought again.
 */
@Mod(TwilightRematch.MOD_ID)
public final class TwilightRematch {
    public static final String MOD_ID = "twilight_rematch";

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredItem<RematchSigilItem> REMATCH_SIGIL = ITEMS.registerItem("rematch_sigil",
            RematchSigilItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
    /** Transitional item for the Create sequenced-assembly recipe. */
    public static final DeferredItem<Item> INCOMPLETE_REMATCH_SIGIL = ITEMS.registerSimpleItem("incomplete_rematch_sigil",
            new Item.Properties().stacksTo(1));

    public TwilightRematch(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(TwilightRematch::addToTabs);
        NeoForge.EVENT_BUS.addListener(TwilightRematch::addReloadListeners);
        NeoForge.EVENT_BUS.register(LairRecorder.class);
    }

    private static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(REMATCH_SIGIL.get());
        }
    }

    private static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(RematchBosses.INSTANCE);
    }
}
