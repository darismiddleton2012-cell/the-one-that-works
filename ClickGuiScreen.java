package milk.client.gui;

import milk.client.MilkClient;
import milk.client.MilkConfig;
import milk.client.Theme;
import milk.client.module.Category;
import milk.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int SIDEBAR_W = 112;
    private static final int TOP_H = 32;
    private static final int PAD = 8;
    private static final int GAP = 6;
    private static final int CARD_H = 36;

    private static Category selected = Category.OPTIMIZER;
    private static String search = "";

    private int wx, wy, ww, wh;
    private int cols = 1, cardW = 100;
    private float scroll, scrollTarget;
    private long openedAt;

    public ClickGuiScreen() {
        super(Text.literal("Milk Client"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        layout();
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void removed() {
        MilkConfig.save();
    }

    private void layout() {
        ww = Math.min(width - 24, 560);
        wh = Math.min(height - 24, 330);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        int contentW = ww - SIDEBAR_W - PAD * 2;
        cols = contentW >= 330 ? 2 : 1;
        cardW = (contentW - GAP * (cols - 1)) / cols;
    }

    private List<Module> visible() {
        if (search.isEmpty()) return MilkClient.modules.byCategory(selected);
        String q = search.toLowerCase();
        List<Module> out = new ArrayList<>();
        for (Module m : MilkClient.modules.all()) {
            if (m.getName().toLowerCase().contains(q) || m.getDescription().toLowerCase().contains(q)) out.add(m);
        }
        return out;
    }

    private float maxScroll(int n) {
        int rows = (n + cols - 1) / cols;
        int total = rows * (CARD_H + GAP) + PAD;
        return Math.max(0, total - (wh - TOP_H));
    }

    private int cardX(int i) { return wx + SIDEBAR_W + PAD + (i % cols) * (cardW + GAP); }
    private int cardY(int i) { return wy + TOP_H + PAD + (i / cols) * (CARD_H + GAP) - Math.round(scroll); }

    private static boolean inside(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx < x2 && my >= y1 && my < y2;
    }

    private static void rrect(DrawContext c, int x1, int y1, int x2, int y2, int col) {
        c.fill(x1 + 2, y1, x2 - 2, y2, col);
        c.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, col);
        c.fill(x1, y1 + 2, x2, y2 - 2, col);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 200f);
        int a = (int) (150 * t);
        ctx.fill(0, 0, width, height, (a << 24) | 0x05050A);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        layout();
        renderBackground(ctx, mx, my, delta);
        int accent = Theme.accent();
        List<Module> list = visible();
        scrollTarget = MathHelper.clamp(scrollTarget, 0f, maxScroll(list.size()));
        scroll += (scrollTarget - scroll) * 0.3f;

        // window
        ctx.fill(wx - 1, wy - 1, wx + ww + 1, wy + wh + 1, 0x66000000);
        rrect(ctx, wx, wy, wx + ww, wy + wh, 0xFF0F0F16);
        rrect(ctx, wx, wy, wx + SIDEBAR_W, wy + wh, 0xFF0A0A10);
        ctx.fill(wx + 3, wy, wx + ww - 3, wy + 1, accent);

        // title
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(wx + 12, wy + 10, 0);
        ms.scale(1.6f, 1.6f, 1f);
        ctx.drawText(textRenderer, "MILK", 0, 0, accent, true);
        ms.pop();
        ctx.drawText(textRenderer, "CLIENT  v1.0", wx + 12, wy + 30, 0xFF6B6B80, false);

        // tabs
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int ty = wy + 52 + i * 24;
            int tx1 = wx + 8, tx2 = wx + SIDEBAR_W - 8;
            boolean sel = search.isEmpty() && cats[i] == selected;
            boolean hov = inside(mx, my, tx1, ty, tx2, ty + 20);
            if (sel) rrect(ctx, tx1, ty, tx2, ty + 20, 0xFF1A1A26);
            else if (hov) rrect(ctx, tx1, ty, tx2, ty + 20, 0xFF13131B);
            if (sel) ctx.fill(tx1, ty + 4, tx1 + 2, ty + 16, accent);
            rrect(ctx, tx1 + 6, ty + 4, tx1 + 18, ty + 16, sel ? accent : 0xFF22222E);
            ctx.drawCenteredTextWithShadow(textRenderer, cats[i].label.substring(0, 1), tx1 + 12, ty + 6, 0xFFFFFFFF);
            ctx.drawText(textRenderer, cats[i].label, tx1 + 24, ty + 6, sel ? 0xFFFFFFFF : 0xFF9A9AB0, false);
            int cnt = MilkClient.modules.enabledCount(cats[i]);
            if (cnt > 0) {
                String c = String.valueOf(cnt);
                ctx.drawText(textRenderer, c, tx2 - textRenderer.getWidth(c) - 4, ty + 6, accent, false);
            }
        }

        // theme swatches
        int sy = wy + wh - 40;
        ctx.drawText(textRenderer, "THEME", wx + 12, sy - 12, 0xFF6B6B80, false);
        for (int i = 0; i <= Theme.COLORS.length; i++) {
            int sx = wx + 12 + i * 13;
            boolean isRainbow = i == Theme.COLORS.length;
            if (isRainbow) {
                for (int k = 0; k < 10; k++) ctx.fill(sx + k, sy, sx + k + 1, sy + 10, Theme.hsv(k / 10f));
            } else {
                ctx.fill(sx, sy, sx + 10, sy + 10, Theme.COLORS[i]);
            }
            boolean chosen = isRainbow ? Theme.rainbow : (!Theme.rainbow && i == Theme.index);
            if (chosen) {
                ctx.fill(sx - 1, sy - 1, sx + 11, sy, 0xFFFFFFFF);
                ctx.fill(sx - 1, sy + 10, sx + 11, sy + 11, 0xFFFFFFFF);
                ctx.fill(sx - 1, sy, sx, sy + 10, 0xFFFFFFFF);
                ctx.fill(sx + 10, sy, sx + 11, sy + 10, 0xFFFFFFFF);
            }
        }
        ctx.drawText(textRenderer, MilkClient.modules.enabledCount() + " active", wx + 12, wy + wh - 16, 0xFF6B6B80, false);

        // top bar
        int cx1 = wx + SIDEBAR_W, cx2 = wx + ww, cy1 = wy + TOP_H, cy2 = wy + wh;
        ctx.drawText(textRenderer, search.isEmpty() ? selected.label : "Search", cx1 + PAD, wy + 12, 0xFFFFFFFF, true);
        int sbx1 = cx1 + PAD + 78, sbx2 = cx2 - PAD;
        rrect(ctx, sbx1, wy + 7, sbx2, wy + 25, 0xFF171720);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String shown = search.isEmpty()
                ? "Type to search " + MilkClient.modules.all().size() + " modules"
                : search + (blink ? "_" : "");
        ctx.drawText(textRenderer, textRenderer.trimToWidth(shown, Math.max(10, sbx2 - sbx1 - 12)),
                sbx1 + 6, wy + 12, search.isEmpty() ? 0xFF55556A : 0xFFFFFFFF, false);

        // cards
        Module tipFor = null;
        ctx.enableScissor(cx1, cy1, cx2, cy2);
        for (int i = 0; i < list.size(); i++) {
            Module mod = list.get(i);
            int x = cardX(i), y = cardY(i);
            if (y + CARD_H < cy1 || y > cy2) continue;
            boolean hov = inside(mx, my, x, y, x + cardW, y + CARD_H) && inside(mx, my, cx1, cy1, cx2, cy2);
            mod.hover += ((hov ? 1f : 0f) - mod.hover) * 0.3f;
            mod.anim += ((mod.isEnabled() ? 1f : 0f) - mod.anim) * 0.25f;

            int bg = Theme.blend(0xFF15151E, 0xFF20202E, mod.hover);
            bg = Theme.blend(bg, accent, 0.12f * mod.anim);
            rrect(ctx, x, y, x + cardW, y + CARD_H, bg);
            if (mod.isEnabled()) ctx.fill(x, y + 4, x + 2, y + CARD_H - 4, accent);

            ctx.drawTextWithShadow(textRenderer, mod.getName(), x + 10, y + 8,
                    Theme.blend(0xFFB0B0C4, 0xFFFFFFFF, mod.anim));

            int maxW = cardW - 10 - 44;
            String d = mod.getDescription();
            String t = textRenderer.trimToWidth(d, maxW);
            if (!t.equals(d)) {
                t = textRenderer.trimToWidth(d, maxW - textRenderer.getWidth("...")) + "...";
                if (hov) tipFor = mod;
            }
            ctx.drawText(textRenderer, t, x + 10, y + 21, 0xFF7A7A90, false);

            int pw = 22, ph = 10;
            int px = x + cardW - pw - 8, py = y + (CARD_H - ph) / 2;
            rrect(ctx, px, py, px + pw, py + ph, Theme.blend(0xFF2A2A3A, accent, mod.anim));
            int kx = px + 1 + Math.round((pw - ph) * mod.anim);
            ctx.fill(kx, py + 1, kx + ph - 2, py + ph - 1, 0xFFFFFFFF);
        }
        ctx.disableScissor();

        if (list.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "No modules found", (cx1 + cx2) / 2, (cy1 + cy2) / 2, 0xFF6B6B80);
        }

        float ms2 = maxScroll(list.size());
        if (ms2 > 0) {
            int viewH = cy2 - cy1;
            int thumbH = Math.max(20, (int) (viewH * (viewH / (viewH + ms2))));
            int thumbY = cy1 + (int) ((viewH - thumbH) * (scroll / ms2));
            ctx.fill(cx2 - 5, thumbY, cx2 - 3, thumbY + thumbH, 0x66FFFFFF);
        }

        if (tipFor != null) {
            String d = tipFor.getDescription();
            int tw = textRenderer.getWidth(d);
            int tx = Math.min(mx + 10, width - tw - 10);
            int ty = my + 12;
            ctx.fill(tx - 4, ty - 3, tx + tw + 4, ty + 11, 0xF0101018);
            ctx.fill(tx - 4, ty - 3, tx - 2, ty + 11, accent);
            ctx.drawTextWithShadow(textRenderer, d, tx, ty, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        layout();
        if (button == 0) {
            Category[] cats = Category.values();
            for (int i = 0; i < cats.length; i++) {
                int ty = wy + 52 + i * 24;
                if (inside(mx, my, wx + 8, ty, wx + SIDEBAR_W - 8, ty + 20)) {
                    selected = cats[i];
                    search = "";
                    scroll = 0;
                    scrollTarget = 0;
                    return true;
                }
            }
            int sy = wy + wh - 40;
            for (int i = 0; i <= Theme.COLORS.length; i++) {
                int sx = wx + 12 + i * 13;
                if (inside(mx, my, sx, sy, sx + 10, sy + 10)) {
                    if (i == Theme.COLORS.length) {
                        Theme.rainbow = true;
                    } else {
                        Theme.rainbow = false;
                        Theme.index = i;
                    }
                    return true;
                }
            }
            int cx1 = wx + SIDEBAR_W, cx2 = wx + ww, cy1 = wy + TOP_H, cy2 = wy + wh;
            if (inside(mx, my, cx1, cy1, cx2, cy2)) {
                List<Module> list = visible();
                for (int i = 0; i < list.size(); i++) {
                    int x = cardX(i), y = cardY(i);
                    if (inside(mx, my, x, y, x + cardW, y + CARD_H)) {
                        MilkClient.modules.toggle(list.get(i));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollTarget -= (float) (verticalAmount * 28);
        scrollTarget = MathHelper.clamp(scrollTarget, 0f, maxScroll(visible().size()));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr != 127 && search.length() < 24) {
            search += chr;
            scroll = 0;
            scrollTarget = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
