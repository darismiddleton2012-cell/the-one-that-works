package milk.client.module;

import net.minecraft.client.MinecraftClient;

public class AutoGc extends Module {
    private int ticks = 0;

    public AutoGc() {
        super("Auto GC", "Free memory every minute.", Category.OPTIMIZER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (++ticks >= 1200) {
            ticks = 0;
            System.gc();
        }
    }
}
