package jp.kosam.tabibitokobo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = TabibitoKobo.MOD_ID, value = Dist.CLIENT)
public final class ClientDynamicLight {
    private static final int LIGHT_LEVEL = 12;
    private static ClientLevel lightLevel;
    private static BlockPos lightPosition;

    private ClientDynamicLight() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            // During disconnect/world teardown the renderer may already be gone.
            // Forget the old position instead of mutating the stale ClientLevel.
            forgetLight();
            return;
        }
        if (shaderPackIsActive()) {
            clearLight(level);
            return;
        }

        boolean holdingLantern = minecraft.player.getMainHandItem().is(TabibitoKobo.HAND_LANTERN.get())
                || minecraft.player.getOffhandItem().is(TabibitoKobo.HAND_LANTERN.get());
        if (!holdingLantern) {
            clearLight(level);
            return;
        }

        BlockPos next = BlockPos.containing(minecraft.player.getX(), minecraft.player.getY() + 0.1, minecraft.player.getZ());
        if (level != lightLevel) {
            // The previous world's renderer may have been disposed already.
            forgetLight();
        } else if (!next.equals(lightPosition)) {
            clearLight(level);
        }

        if (level.getBlockState(next).isAir()) {
            level.setBlock(next, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, LIGHT_LEVEL), 3);
            lightLevel = level;
            lightPosition = next;
        }
    }

    private static void clearLight(ClientLevel activeLevel) {
        if (lightLevel == activeLevel && lightPosition != null
                && lightLevel.getBlockState(lightPosition).is(Blocks.LIGHT)) {
            lightLevel.setBlock(lightPosition, Blocks.AIR.defaultBlockState(), 3);
        }
        forgetLight();
    }

    private static void forgetLight() {
        lightLevel = null;
        lightPosition = null;
    }

    private static boolean shaderPackIsActive() {
        try {
            Class<?> irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = irisApi.getMethod("getInstance").invoke(null);
            return (Boolean) irisApi.getMethod("isShaderPackInUse").invoke(iris);
        } catch (ClassNotFoundException ignored) {
            return false;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
