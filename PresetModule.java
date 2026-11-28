package milk.client.module;

import milk.client.MilkClient;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/** Turns a bundle of other modules on together and off together. */
public class PresetModule extends Module {
    private final String[] targets;
    private final List<Module> turnedOn = new ArrayList<>();

    public PresetModule(String name, String description, Category category, String... targets) {
        super(name, description, category);
        this.targets = targets;
    }

    @Override
    public void onEnable(MinecraftClient mc) {
        turnedOn.clear();
        for (String n : targets) {
            Module m = MilkClient.modules.find(n);
            if (m != null && !m.isEnabled()) {
                MilkClient.modules.set(m, true);
                turnedOn.add(m);
            }
        }
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        for (Module m : turnedOn) MilkClient.modules.set(m, false);
        turnedOn.clear();
    }
}
