package net.minecraft.world.level.block;

import ca.spottedleaf.moonrise.common.util.TickThread;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.bukkit.TreeType;
import org.bukkit.support.environment.LeafTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@LeafTest
class SaplingTreeTypeTest {
    @Test
    void parallelWorldWithNoTreeTypeDoesNotBorrowAnotherWorldsValue() throws Exception {
        final TreeType global = SaplingBlock.treeType;
        try {
            SaplingBlock.setTreeTypeRT(TreeType.BIRCH);
            final FutureTask<Void> task = new FutureTask<>(() -> {
                assertNull(SaplingBlock.getTreeTypeRT());
                SaplingBlock.setTreeTypeRT(TreeType.JUNGLE);
                assertEquals(TreeType.JUNGLE, SaplingBlock.getTreeTypeRT());
                SaplingBlock.setTreeTypeRT(null);
                assertNull(SaplingBlock.getTreeTypeRT());
                return null;
            });
            new TickThread.ServerLevelTickThread(task, "sapling-tree-type-test").start();
            task.get(10, TimeUnit.SECONDS);
            assertEquals(TreeType.BIRCH, SaplingBlock.getTreeTypeRT());
        } finally {
            SaplingBlock.treeType = global;
        }
    }
}
