package milk.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private boolean persistent;
    private String group;
    public float anim = 0f;
    public float hover = 0f;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public boolean isPersistent() { return persistent; }
    public String getGroup() { return group; }

    public Module persistent() { this.persistent = true; return this; }
    public Module group(String g) { this.group = g; return this; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (value) onEnable(mc); else onDisable(mc);
    }

    public void onEnable(MinecraftClient mc) {}
    public void onDisable(MinecraftClient mc) {}
    public void onTick(MinecraftClient mc) {}

    public boolean hasHud() { return false; }

    /** returns height consumed */
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) { return 0; }
}
