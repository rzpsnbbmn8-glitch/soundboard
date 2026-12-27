package sb;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;

public class Soundboard implements ClientModInitializer {
    static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("soundboard");

    @Override
    public void onInitializeClient() {
        try { Files.createDirectories(DIR); } catch (Exception e) { e.printStackTrace(); }
        KeyMapping open = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.soundboard.open", InputConstants.KEY_N, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.gui.setScreen(new BoardScreen());
        });
    }
}
