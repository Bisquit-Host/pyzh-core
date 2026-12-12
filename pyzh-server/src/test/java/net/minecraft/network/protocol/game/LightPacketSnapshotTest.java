package net.minecraft.network.protocol.game;

import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;
import java.util.BitSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.bukkit.support.environment.LeafTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@LeafTest
class LightPacketSnapshotTest {
    @Test
    void customListenersCanReuseTheirBackingArray() {
        LevelLightEngine engine = mock(LevelLightEngine.class);
        LayerLightEventListener reader = mock(LayerLightEventListener.class);
        when(engine.getLightSectionCount()).thenReturn(1);
        when(engine.getLayerListener(LightLayer.SKY)).thenReturn(reader);
        byte[] bytes = new byte[2048];
        when(reader.getDataLayerData(any())).thenReturn(new DataLayer(bytes));
        var packet = new ClientboundLightUpdatePacketData(new ChunkPos(0, 0), engine, null, new BitSet());
        bytes[0] = 15;
        assertEquals(0, packet.skyUpdates().getFirst()[0]);
    }

    @Test
    void packetsOwnTheirSkyAndBlockLightAfterTheChunkChanges() {
        Level level = mock(Level.class);
        LightChunkGetter source = mock(LightChunkGetter.class);
        ChunkAccess chunk = mock(ChunkAccess.class);
        when(source.getLevel()).thenReturn(level);
        when(level.getSectionsCount()).thenReturn(1);
        when(level.moonrise$getAnyChunkIfLoaded(0, 0)).thenReturn(chunk);
        when(chunk.getPersistedStatus()).thenReturn(ChunkStatus.FULL);
        when(chunk.starlight$getSkyEmptinessMap()).thenReturn(new boolean[1]);
        SWMRNibbleArray light = new SWMRNibbleArray(new byte[2048]);
        SWMRNibbleArray[] layers = {new SWMRNibbleArray(), light, new SWMRNibbleArray(null, true)};
        when(chunk.starlight$getSkyNibbles()).thenReturn(layers);
        when(chunk.starlight$getBlockNibbles()).thenReturn(layers);
        LevelLightEngine engine = new LevelLightEngine(source, true, true);
        ChunkPos pos = new ChunkPos(0, 0);

        light.set(0, 7);
        light.updateVisible();
        var first = new ClientboundLightUpdatePacketData(pos, engine, null, null);
        light.set(0, 12);
        light.updateVisible();
        var second = new ClientboundLightUpdatePacketData(pos, engine, new BitSet(), null);
        assertEquals(BitSet.valueOf(new long[]{2}), first.skyYMask());
        assertEquals(BitSet.valueOf(new long[]{1}), first.emptyBlockYMask());
        assertTrue(second.skyUpdates().isEmpty());
        assertEquals(7, first.skyUpdates().getFirst()[0]);
        assertEquals(7, first.blockUpdates().getFirst()[0]);
        assertEquals(12, second.blockUpdates().getFirst()[0]);
        first.skyUpdates().getFirst()[0] = 3;
        assertEquals(7, first.blockUpdates().getFirst()[0]);
        assertEquals(12, light.getVisible(0));
    }
}
