package de.maexle.skyblockcounter;

import de.maexle.skyblockcounter.command.SkyblockCounterCommand;
import de.maexle.skyblockcounter.gui.SkyblockCounterConfigScreen;
import de.maexle.skyblockcounter.waypoint.WaypointRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class SkyblockCounterClient implements ClientModInitializer {

    private static final KeyMapping.Category SKYCOUNTER_CATEGORY = KeyMapping.Category.register(SkyblockCounter.id("general"));
    private static KeyMapping toggleHudKey;
    public static KeyMapping openConfigKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyblockcounter.togglehud",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                SKYCOUNTER_CATEGORY
        ));
        openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyblockcounter.open_config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                SKYCOUNTER_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleHudKey.consumeClick()) {
                boolean currentVisible = SkyblockCounterService.isGuiVisible();
                SkyblockCounterService.setGuiVisible(!currentVisible);
            }
            if (openConfigKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.setScreenAndShow(new SkyblockCounterConfigScreen(null));
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            SkyblockCounterCommand.register(dispatcher);
        });

        SkyblockCounterService serviceInstance = new SkyblockCounterService();
        serviceInstance.startEventTracking();

        LevelRenderEvents.BEFORE_GIZMOS.register(WaypointRenderer::renderWaypoints);
    }
}
