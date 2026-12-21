package dev.flake;

import dev.flake.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.List;

public class FlakeClient implements ClientModInitializer {
    public static final SafeAnchor SAFE_ANCHOR = new SafeAnchor();
    public static final List<FModule> MODULES = List.of(
        new AutoTotem(), new AutoTrap(), new Anchor(), SAFE_ANCHOR, new AutoCrystal());

    static KeyBinding openKey;

    /** True when combat modules are currently allowed to act. */
    public static boolean allowed() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return !Config.singleplayerOnly || mc.isInSingleplayer();
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.flake.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.create(Identifier.of("flake", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new FlakeGui());
            if (mc.player == null || mc.world == null || !allowed()) return;
            for (FModule m : MODULES) if (m.enabled) m.tick();
        });
    }
}
