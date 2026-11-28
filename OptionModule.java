package milk.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

import java.util.function.Function;

/** Sets one game option while on, restores the old value when turned off. */
public class OptionModule<T> extends Module {
    private final Function<GameOptions, SimpleOption<T>> getter;
    private final T value;
    private T previous;
    private boolean saved;

    public OptionModule(String name, String description, Category category,
                        Function<GameOptions, SimpleOption<T>> getter, T value) {
        super(name, description, category);
        this.getter = getter;
        this.value = value;
    }

    @Override
    public void onEnable(MinecraftClient mc) {
        if (mc.options == null) return;
        SimpleOption<T> opt = getter.apply(mc.options);
        previous = opt.getValue();
        saved = true;
        opt.setValue(value);
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (mc.options == null || !saved) return;
        getter.apply(mc.options).setValue(previous);
        saved = false;
    }
}
