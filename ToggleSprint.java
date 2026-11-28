package milk.client.module;

import net.minecraft.client.MinecraftClient;

public class ToggleSprint extends Module {
    public ToggleSprint() {
        super("Auto Sprint", "Sprint while moving forward.", Category.MOVEMENT);
        persistent();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null) return;
        boolean forward = p.input.movementForward > 0f;
        boolean fed = p.getHungerManager().getFoodLevel() > 6 || p.isCreative();
        if (forward && fed && !p.isSneaking() && !p.horizontalCollision && !p.isUsingItem()) {
            p.setSprinting(true);
        }
    }
}
