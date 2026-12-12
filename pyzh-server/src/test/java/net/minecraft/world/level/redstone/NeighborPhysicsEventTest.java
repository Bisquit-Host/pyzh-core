package net.minecraft.world.level.redstone;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.support.environment.LeafTest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@LeafTest
class NeighborPhysicsEventTest {
    @Test
    void airUpdatesKeepDistinctPositionsAndDirectionOrderWithPhysicsListeners() {
        final ServerLevel level = mock(ServerLevel.class);
        final CraftServer server = mock(CraftServer.class);
        final PluginManager plugins = mock(PluginManager.class);
        when(level.getCraftServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(plugins);
        when(level.enabledFeatures()).thenReturn(FeatureFlagSet.of());
        when(level.getBlockState(any())).thenReturn(Blocks.AIR.defaultBlockState());
        level.hasPhysicsEvent = true;

        final BlockPos source = new BlockPos(-4, 64, 15);
        new CollectingNeighborUpdater(level, 100).updateNeighborsAtExceptFromFacing(source, Blocks.REDSTONE_WIRE, Direction.UP, null);
        final var events = ArgumentCaptor.forClass(BlockPhysicsEvent.class);
        verify(plugins, times(5)).callEvent(events.capture());
        assertEquals(
            Arrays.stream(NeighborUpdater.UPDATE_ORDER).filter(d -> d != Direction.UP).map(source::relative).toList(),
            events.getAllValues().stream().map(event -> event.getBlock()).map(block -> new BlockPos(block.getX(), block.getY(), block.getZ())).toList()
        );
    }
}
