package milk.client.module;

import milk.client.MilkClient;
import net.minecraft.client.MinecraftClient;

public class FreeMemory extends Module {
    public FreeMemory() {
        super("Free Memory", "Run garbage collection once.", Category.OPTIMIZER);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        System.gc();
        MilkClient.modules.set(this, false);
    }
}
