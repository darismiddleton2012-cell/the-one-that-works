package milk.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/** Sets the particles option by position (0 all, 1 decreased, 2 minimal) without naming the enum type. */
public class ParticlesModule extends Module {
    private final int index;
    private int previous = -1;

    public ParticlesModule(String name, String description, int index) {
        super(name, description, Category.OPTIMIZER);
        this.index = index;
    }

    private static <E extends Enum<E>> int ordinalOf(SimpleOption<E> opt) {
        return opt.getValue().ordinal();
    }

    private static <E extends Enum<E>> void put(SimpleOption<E> opt, int idx) {
        E[] all = opt.getValue().getDeclaringClass().getEnumConstants();
        opt.setValue(all[Math.max(0, Math.min(all.length - 1, idx))]);
    }

    @Override
    public void onEnable(MinecraftClient mc) {
        if (mc.options == null) return;
        previous = ordinalOf(mc.options.getParticles());
        put(mc.options.getParticles(), index);
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (mc.options == null || previous < 0) return;
        put(mc.options.getParticles(), previous);
        previous = -1;
    }
}
