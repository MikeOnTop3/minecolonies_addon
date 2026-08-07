package com.gnd.mcaddon;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/**
 * MineColonies Stocked Builders.
 *
 * A small MineColonies addon for Minecraft 1.21.1 (NeoForge). It watches every
 * colony's builder huts and quietly fulfills the building-material requests they
 * raise, so the colonists behave as if they already have everything they need to
 * build — no hand-delivering resources.
 */
@Mod(MineColoniesAddon.MODID)
public class MineColoniesAddon {

    public static final String MODID = "minecolonies_addon";
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor is invoked by FML. NeoForge injects the mod event bus.
    public MineColoniesAddon(final IEventBus modEventBus) {
        // Game (not mod-lifecycle) events go on the global NeoForge bus.
        NeoForge.EVENT_BUS.register(new BuilderStockHandler());
        LOGGER.info("[{}] loaded — builders will be kept stocked.", MODID);
    }
}
