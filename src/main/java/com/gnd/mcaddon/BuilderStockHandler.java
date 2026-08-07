package com.gnd.mcaddon;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import com.minecolonies.api.IMinecoloniesAPI;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.colony.requestsystem.manager.IRequestManager;
import com.minecolonies.api.colony.requestsystem.request.IRequest;
import com.minecolonies.api.colony.requestsystem.requestable.IDeliverable;
import com.minecolonies.api.colony.requestsystem.requestable.Stack;
import com.minecolonies.api.colony.requestsystem.token.IToken;

import java.util.Collection;

/**
 * Runs server-side. Every {@link #INTERVAL_TICKS} ticks it scans each loaded
 * colony's buildings for open material (deliverable) requests and satisfies them
 * with the exact items requested — as if the colonist already had them in stock.
 *
 * <p>MineColonies API touch-points (verified at compile time by the CI build
 * against the real minecolonies jar — adjust the version in gradle.properties if
 * a signature differs):
 * <ul>
 *   <li>{@code IMinecoloniesAPI.getInstance().getColonyManager().getColonies(ServerLevel)}</li>
 *   <li>{@code IColony.getServerBuildingManager().getBuildings()}</li>
 *   <li>{@code IBuilding.getOpenRequestsByRequestableType()}</li>
 *   <li>{@code IRequestManager.getRequestForToken(IToken)}</li>
 *   <li>{@code IBuilding.overruleNextOpenRequestWithStack(ItemStack)}
 *       (fallback: {@code IRequestManager.overruleRequest(IToken, ItemStack)})</li>
 * </ul>
 */
public class BuilderStockHandler {

    /** How often to top up colonies. 100 ticks == 5 seconds. */
    private static final int INTERVAL_TICKS = 100;

    private int tickCounter = 0;

    @SubscribeEvent
    public void onServerTick(final ServerTickEvent.Post event) {
        if (++tickCounter < INTERVAL_TICKS) {
            return;
        }
        tickCounter = 0;

        final MinecraftServer server = event.getServer();
        if (server == null) {
            return;
        }

        for (final ServerLevel level : server.getAllLevels()) {
            for (final IColony colony : IMinecoloniesAPI.getInstance().getColonyManager().getColonies(level)) {
                stockColony(colony);
            }
        }
    }

    private void stockColony(final IColony colony) {
        final IRequestManager requestManager = colony.getRequestManager();
        if (requestManager == null) {
            return;
        }

        for (final IBuilding building : colony.getServerBuildingManager().getBuildings().values()) {
            try {
                fulfillOpenRequests(building, requestManager);
            } catch (final Exception e) {
                // One malformed request must never break the whole sweep.
                MineColoniesAddon.LOGGER.debug("[{}] skipped a request in building {}: {}",
                        MineColoniesAddon.MODID, building.getID(), e.toString());
            }
        }
    }

    private void fulfillOpenRequests(final IBuilding building, final IRequestManager requestManager) {
        for (final Collection<IToken<?>> tokens : building.getOpenRequestsByRequestableType().values()) {
            for (final IToken<?> token : tokens) {
                final IRequest<?> request = requestManager.getRequestForToken(token);
                if (request == null || !(request.getRequest() instanceof IDeliverable)) {
                    continue;
                }

                final ItemStack stack = resolveRequestedStack(request);
                if (!stack.isEmpty()) {
                    // Provide the requested items directly to the building and
                    // close the request — the colonist now "has" what it needed.
                    // Fallback if this signature differs in your MineColonies build:
                    //   requestManager.overruleRequest(token, stack);
                    building.overruleNextOpenRequestWithStack(stack);
                }
            }
        }
    }

    /**
     * Pull a concrete {@link ItemStack} out of a deliverable request. The common
     * builder case is a {@link Stack} deliverable that carries an example item and
     * a desired count.
     */
    private ItemStack resolveRequestedStack(final IRequest<?> request) {
        if (request.getRequest() instanceof Stack stackDeliverable) {
            final ItemStack result = stackDeliverable.getStack().copy();
            result.setCount(Math.max(1, stackDeliverable.getCount()));
            return result;
        }
        // Other deliverable kinds (tools, food, tags) are left to MineColonies'
        // own resolvers; we only auto-supply plain build materials.
        return ItemStack.EMPTY;
    }
}
