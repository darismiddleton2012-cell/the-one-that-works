package milk.client;

import milk.client.module.Module;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class MilkConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("milkclient.properties");
    private static final List<String> pending = new ArrayList<>();

    private MilkConfig() {}

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                p.load(in);
            } catch (IOException ignored) {}
        }
        try {
            int i = Integer.parseInt(p.getProperty("theme", "0"));
            Theme.index = Math.max(0, Math.min(Theme.COLORS.length - 1, i));
        } catch (NumberFormatException ignored) {}
        Theme.rainbow = Boolean.parseBoolean(p.getProperty("rainbow", "false"));
        for (String s : p.getProperty("enabled", "").split("\\|")) {
            if (!s.isBlank()) pending.add(s.trim());
        }
    }

    public static void applyPending() {
        for (String n : pending) {
            Module m = MilkClient.modules.find(n);
            if (m != null) MilkClient.modules.set(m, true);
        }
        pending.clear();
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("theme", String.valueOf(Theme.index));
        p.setProperty("rainbow", String.valueOf(Theme.rainbow));
        StringBuilder sb = new StringBuilder();
        for (Module m : MilkClient.modules.all()) {
            if (m.isEnabled() && m.isPersistent()) {
                if (sb.length() > 0) sb.append('|');
                sb.append(m.getName());
            }
        }
        p.setProperty("enabled", sb.toString());
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Milk Client");
        } catch (IOException ignored) {}
    }
}
