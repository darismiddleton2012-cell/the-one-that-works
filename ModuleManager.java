package milk.client.module;

import milk.client.MilkClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ModuleManager {
    private static final Category OPT = Category.OPTIMIZER;
    private static final Category REN = Category.RENDER;
    private static final Category MOV = Category.MOVEMENT;
    private static final Category AUD = Category.AUDIO;
    private static final Category UI = Category.INTERFACE;

    private final List<Module> modules = new ArrayList<>();

    private void add(Module m) { modules.add(m); }

    private <T> void opt(String name, String desc, Category cat, String group,
                         Function<GameOptions, SimpleOption<T>> getter, T value) {
        OptionModule<T> m = new OptionModule<T>(name, desc, cat, getter, value);
        if (group != null) m.group(group);
        modules.add(m);
    }

    private void hud(String name, String desc, Function<MinecraftClient, String> text) {
        modules.add(new HudLine(name, desc, text));
    }

    private void preset(String name, String desc, String... targets) {
        modules.add(new PresetModule(name, desc, OPT, targets).group("preset"));
    }

    public ModuleManager() {
        // ───────────── OPTIMIZER ─────────────
        preset("Performance Mode", "Big FPS boost, still looks fine.",
                "Render Distance 8", "Simulation Distance 8", "Unlimited FPS", "Fast Graphics",
                "No Clouds", "Decreased Particles", "Smooth Lighting Off", "No Entity Shadows", "Biome Blend Off");
        preset("Potato Mode", "Everything low for weak PCs.",
                "Render Distance 4", "Simulation Distance 5", "Unlimited FPS", "Fast Graphics",
                "No Clouds", "Minimal Particles", "Smooth Lighting Off", "No Entity Shadows",
                "Biome Blend Off", "Mipmaps Off", "Entity Distance 50%", "Reduced Debug Info");
        preset("Balanced Mode", "Good looks, good speed.",
                "Render Distance 12", "Simulation Distance 8", "Fancy Graphics", "Fast Clouds", "Decreased Particles");
        preset("Quality Mode", "Max looks for strong PCs.",
                "Render Distance 24", "Simulation Distance 12", "Fancy Graphics", "Fast Clouds",
                "All Particles", "Biome Blend 3x3", "Mipmaps 4", "Entity Distance 200%");

        for (int d : new int[]{2, 4, 6, 8, 10, 12, 16, 24, 32}) {
            String note = d <= 6 ? "Huge FPS gain." : d <= 12 ? "Solid FPS gain." : "Far view, costs FPS.";
            opt("Render Distance " + d, d + " chunks. " + note, OPT, "rd", o -> o.getViewDistance(), d);
        }
        for (int d : new int[]{5, 8, 12, 16}) {
            opt("Simulation Distance " + d, "Ticks mobs within " + d + " chunks.", OPT, "sd", o -> o.getSimulationDistance(), d);
        }
        for (int f : new int[]{30, 60, 90, 120, 150, 180, 240}) {
            opt("Max FPS " + f, "Cap framerate at " + f + ".", OPT, "fps", o -> o.getMaxFps(), f);
        }
        opt("Unlimited FPS", "Remove the framerate cap.", OPT, "fps", o -> o.getMaxFps(), 260);
        opt("VSync On", "Sync to monitor refresh rate.", OPT, "vsync", o -> o.getEnableVsync(), true);
        opt("VSync Off", "Lower input lag, may tear.", OPT, "vsync", o -> o.getEnableVsync(), false);
        opt("Fast Graphics", "Cheaper leaves, water and sky.", OPT, "gfx", o -> o.getGraphicsMode(), GraphicsMode.FAST);
        opt("Fancy Graphics", "Full quality leaves and water.", OPT, "gfx", o -> o.getGraphicsMode(), GraphicsMode.FANCY);
        opt("No Clouds", "Do not render clouds.", OPT, "clouds", o -> o.getCloudRenderMode(), CloudRenderMode.OFF);
        opt("Fast Clouds", "Flat cheap clouds.", OPT, "clouds", o -> o.getCloudRenderMode(), CloudRenderMode.FAST);
        opt("Minimal Particles", "Almost no particles.", OPT, "particles", o -> o.getParticles(), ParticlesMode.MINIMAL);
        opt("Decreased Particles", "Fewer particles.", OPT, "particles", o -> o.getParticles(), ParticlesMode.DECREASED);
        opt("All Particles", "Every particle.", OPT, "particles", o -> o.getParticles(), ParticlesMode.ALL);
        opt("Smooth Lighting Off", "Flat lighting, faster chunks.", OPT, "ao", o -> o.getAo(), false);
        opt("No Entity Shadows", "Skip shadow blobs under mobs.", OPT, "shadows", o -> o.getEntityShadows(), false);
        for (double e : new double[]{0.5, 1.0, 2.0, 3.0}) {
            opt("Entity Distance " + (int) (e * 100) + "%", "How far mobs render.", OPT, "ed", o -> o.getEntityDistanceScaling(), e);
        }
        for (int b : new int[]{0, 1, 3}) {
            String n = b == 0 ? "Biome Blend Off" : "Biome Blend " + (b * 2 + 1) + "x" + (b * 2 + 1);
            opt(n, "Smooth biome color edges.", OPT, "blend", o -> o.getBiomeBlendRadius(), b);
        }
        for (int m : new int[]{0, 2, 4}) {
            opt(m == 0 ? "Mipmaps Off" : "Mipmaps " + m, "Texture smoothing at distance.", OPT, "mip", o -> o.getMipmapLevels(), m);
        }
        opt("Reduced Debug Info", "Trim the F3 screen.", OPT, null, o -> o.getReducedDebugInfo(), true);
        add(new FreeMemory());
        add(new AutoGc());

        // ───────────── RENDER ─────────────
        add(new Fullbright());
        opt("Zoom", "FOV 30 for a closer look.", REN, "fov", o -> o.getFov(), 30);
        for (int f : new int[]{50, 60, 80, 90, 100, 110}) {
            opt("FOV " + f, "Set field of view to " + f + ".", REN, "fov", o -> o.getFov(), f);
        }
        opt("No View Bobbing", "Stop the camera swaying.", REN, null, o -> o.getBobView(), false);
        opt("No FOV Effects", "No FOV change from speed.", REN, null, o -> o.getFovEffectScale(), 0.0);
        opt("No Distortion", "No nausea or portal wobble.", REN, null, o -> o.getDistortionEffectScale(), 0.0);

        // ───────────── MOVEMENT ─────────────
        add(new ToggleSprint());
        opt("Auto Jump", "Hop up single blocks.", MOV, null, o -> o.getAutoJump(), true);
        opt("Toggle Sneak", "Sneak key toggles on and off.", MOV, null, o -> o.getSneakToggled(), true);
        opt("Toggle Sprint (Vanilla)", "Sprint key toggles on and off.", MOV, null, o -> o.getSprintToggled(), true);

        // ───────────── AUDIO ─────────────
        opt("Mute All", "Master volume to zero.", AUD, "master", o -> o.getSoundVolumeOption(SoundCategory.MASTER), 0.0);
        opt("Volume 50%", "Master volume at half.", AUD, "master", o -> o.getSoundVolumeOption(SoundCategory.MASTER), 0.5);
        opt("Mute Music", "No background music.", AUD, null, o -> o.getSoundVolumeOption(SoundCategory.MUSIC), 0.0);
        opt("Mute Ambient", "No cave and ambient sounds.", AUD, null, o -> o.getSoundVolumeOption(SoundCategory.AMBIENT), 0.0);
        opt("Mute Weather", "No rain or thunder sound.", AUD, null, o -> o.getSoundVolumeOption(SoundCategory.WEATHER), 0.0);
        opt("Mute Blocks", "No block sounds.", AUD, null, o -> o.getSoundVolumeOption(SoundCategory.BLOCKS), 0.0);
        opt("Mute Hostile Mobs", "No hostile mob sounds.", AUD, null, o -> o.getSoundVolumeOption(SoundCategory.HOSTILE), 0.0);
        opt("Mute Players", "No player sounds.", AUD, null, o -> o.getSoundVolumeOption(SoundCategory.PLAYERS), 0.0);

        // ───────────── INTERFACE ─────────────
        opt("GUI Scale Auto", "Let Minecraft pick the scale.", UI, "gui", o -> o.getGuiScale(), 0);
        for (int s : new int[]{2, 3, 4}) {
            opt("GUI Scale " + s, "Interface scale " + s + ".", UI, "gui", o -> o.getGuiScale(), s);
        }
        opt("Show Subtitles", "Caption sounds on screen.", UI, null, o -> o.getShowSubtitles(), true);

        // ───────────── HUD ─────────────
        hud("FPS", "Frames per second.", mc -> mc.getCurrentFps() + " FPS");
        hud("Coordinates", "Your XYZ position.", mc ->
                String.format("XYZ %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        hud("Ping", "Latency to the server.", mc -> {
            if (mc.getNetworkHandler() == null) return "Ping --";
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return e == null ? "Ping --" : "Ping " + e.getLatency() + " ms";
        });
        hud("Direction", "The way you are facing.", mc -> {
            String[] dirs = {"South", "West", "North", "East"};
            int i = Math.floorMod((int) Math.floor(mc.player.getYaw() / 90.0 + 0.5), 4);
            return "Facing " + dirs[i];
        });
        hud("Memory", "RAM used by the game.", mc -> {
            Runtime r = Runtime.getRuntime();
            return "RAM " + ((r.totalMemory() - r.freeMemory()) >> 20) + " / " + (r.maxMemory() >> 20) + " MB";
        });
        hud("Clock", "Your real time.", mc -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        hud("Session Time", "How long you have played.", mc -> {
            long s = (System.currentTimeMillis() - MilkClient.START) / 1000;
            return String.format("Session %d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        });
        hud("Biome", "Current biome.", mc ->
                "Biome " + mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("unknown"));
        hud("Speed", "Blocks per second.", mc -> {
            var p = mc.player;
            return String.format("Speed %.2f b/s", Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20);
        });
        hud("Day Count", "In-game day number.", mc -> "Day " + (mc.world.getTimeOfDay() / 24000L + 1));
        hud("World Time", "In-game clock.", mc -> {
            long t = mc.world.getTimeOfDay() % 24000L;
            long h = (t / 1000 + 6) % 24;
            long m = (t % 1000) * 60 / 1000;
            return String.format("World %02d:%02d", h, m);
        });
        hud("Light Level", "Light at your feet.", mc -> "Light " + mc.world.getLightLevel(mc.player.getBlockPos()));
        hud("Held Item", "Name of the item in hand.", mc -> {
            ItemStack s = mc.player.getMainHandStack();
            return s.isEmpty() ? "Hand: empty" : "Hand: " + s.getName().getString();
        });
        hud("Durability", "Durability of held item.", mc -> {
            ItemStack s = mc.player.getMainHandStack();
            return s.isDamageable() ? "Durability " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : "Durability --";
        });
        hud("Yaw Pitch", "Look angles.", mc ->
                String.format("Yaw %.1f  Pitch %.1f", MathHelper.wrapDegrees(mc.player.getYaw()), mc.player.getPitch()));
        hud("Chunk", "Chunk coordinates.", mc -> {
            ChunkPos c = mc.player.getChunkPos();
            return "Chunk " + c.x + ", " + c.z;
        });
        hud("Nether Coords", "Matching Nether/Overworld spot.", mc -> {
            boolean nether = mc.world.getRegistryKey() == World.NETHER;
            double f = nether ? 8.0 : 0.125;
            return String.format("%s %.0f / %.0f", nether ? "Overworld" : "Nether", mc.player.getX() * f, mc.player.getZ() * f);
        });
        hud("Dimension", "Current dimension.", mc -> "Dim " + mc.world.getRegistryKey().getValue().getPath());
        hud("Gamemode", "Your game mode.", mc ->
                mc.interactionManager == null ? "Mode --" : "Mode " + mc.interactionManager.getCurrentGameMode().name().toLowerCase());
        hud("Health", "Your health.", mc -> String.format("Health %.1f", mc.player.getHealth()));
        hud("Hunger", "Your food level.", mc -> "Hunger " + mc.player.getHungerManager().getFoodLevel());
        hud("XP Level", "Experience level.", mc -> "XP Level " + mc.player.experienceLevel);
        hud("Server", "Server address.", mc -> {
            ServerInfo si = mc.getCurrentServerEntry();
            return si == null ? "Singleplayer" : si.address;
        });
        hud("Players Online", "Players in the tab list.", mc ->
                mc.getNetworkHandler() == null ? "Players --" : "Players " + mc.getNetworkHandler().getPlayerList().size());
        hud("Target Block", "Block you are looking at.", mc -> {
            if (mc.crosshairTarget instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK) {
                return "Looking at " + mc.world.getBlockState(h.getBlockPos()).getBlock().getName().getString();
            }
            return "Looking at --";
        });
        hud("Fall Distance", "Blocks you have fallen.", mc -> String.format("Fall %.1f", mc.player.fallDistance));
        hud("Moon Phase", "Current moon phase.", mc -> "Moon phase " + mc.world.getMoonPhase());
        hud("Weather", "Rain or thunder.", mc ->
                mc.world.isThundering() ? "Weather: thunder" : mc.world.isRaining() ? "Weather: rain" : "Weather: clear");
        hud("Sprint State", "Walking, sprinting or sneaking.", mc ->
                mc.player.isSneaking() ? "Sneaking" : mc.player.isSprinting() ? "Sprinting" : "Walking");
        hud("Armor Points", "Total armor value.", mc -> "Armor " + mc.player.getArmor());
        hud("Air Supply", "Breath left underwater.", mc ->
                "Air " + (mc.player.getAir() * 100 / Math.max(1, mc.player.getMaxAir())) + "%");
        hud("Render Info", "Your render distance.", mc -> "Render " + mc.options.getViewDistance().getValue() + " chunks");
    }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.getCategory() == c) out.add(m);
        return out;
    }

    public Module find(String name) {
        for (Module m : modules) if (m.getName().equals(name)) return m;
        return null;
    }

    public int enabledCount(Category c) {
        int n = 0;
        for (Module m : modules) if (m.getCategory() == c && m.isEnabled()) n++;
        return n;
    }

    public int enabledCount() {
        int n = 0;
        for (Module m : modules) if (m.isEnabled()) n++;
        return n;
    }

    /** Turns a module on or off. Modules in the same group switch each other off. */
    public void set(Module m, boolean on) {
        if (on && m.getGroup() != null) {
            for (Module o : modules) {
                if (o != m && m.getGroup().equals(o.getGroup()) && o.isEnabled()) o.setEnabled(false);
            }
        }
        m.setEnabled(on);
    }

    public void toggle(Module m) { set(m, !m.isEnabled()); }
}
