package milk.client;

import milk.client.gui.ClickGuiScreen;
import milk.client.module.Module;
import milk.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MilkClient implements ClientModInitializer {
    public static final String NAME = "Milk Client";
    public static final long START = System.currentTimeMillis();
    public static ModuleManager modules;
    private static KeyBinding openGui;
    private static boolean started = false;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        MilkConfig.load();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.milkclient.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.milkclient"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!started && client.options != null) {
                started = true;
                MilkConfig.applyPending();
            }
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            if (client.player == null || client.world == null) return;
            for (Module m : modules.all()) {
                if (m.isEnabled()) m.onTick(client);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            for (Module m : modules.all()) {
                if (m.isEnabled() && !m.isPersistent()) modules.set(m, false);
            }
            MilkConfig.save();
            if (client.options != null) client.options.write();
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
            int y = 4;
            for (Module m : modules.all()) {
                if (m.isEnabled() && m.hasHud()) {
                    y += m.renderHud(context, mc, 4, y);
                }
            }
        });
    }
}
