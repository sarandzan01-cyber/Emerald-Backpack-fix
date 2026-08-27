package dev.wandfix.emeraldbackpackfix;

import com.reggarf.mods.sophisticated_emerald_upgrade.compat.ModCompat;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;

/**
 * Small bridge mod: Sophisticated Emerald Upgrade adds a new backpack item
 * (EMERALD_BACKPACK) that extends Sophisticated Backpacks' BackpackItem class,
 * so it works fine through the GUI. But Sophisticated Backpacks registers the
 * IItemHandler capability with a hard-coded array of its own six vanilla-tier
 * backpack items (see ModItems.registerCapabilities()) - the emerald backpack
 * is never included there, and the addon itself never registers the
 * capability for it either.
 *
 * Result: any mod that reads inventories through the standard NeoForge
 * ItemHandler capability (e.g. Construction Wand KOTS) cannot see items
 * inside an equipped/held Emerald Backpack, even though the backpack's own
 * GUI works perfectly.
 *
 * This mod just registers the exact same capability provider that
 * Sophisticated Backpacks uses internally, but for the emerald backpack item.
 */
@Mod(EmeraldBackpackWandFix.MODID)
public class EmeraldBackpackWandFix {

    public static final String MODID = "emerald_backpack_wand_fix";

    public EmeraldBackpackWandFix() {
        // Nothing to do here - all the work happens in the mod-bus event below.
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD)
    public static class CapabilityRegistration {

        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.registerItem(
                    Capabilities.ItemHandler.ITEM,
                    (stack, ctx) -> {
                        IBackpackWrapper wrapper = BackpackWrapper.fromStack(stack);
                        if (wrapper.getContentsUuid().isEmpty()) {
                            return EmptyItemHandler.INSTANCE;
                        }
                        return wrapper.getInventoryForInputOutput();
                    },
                    ModCompat.EMERALD_BACKPACK.get()
            );
        }
    }
}
