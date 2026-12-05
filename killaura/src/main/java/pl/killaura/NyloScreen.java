package pl.killaura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NyloScreen extends Screen {

    private static final int W = 380, H = 250, SIDE = 104;
    private static final int ACCENT = 0xFF5865FF, BG = 0xFF0B0B14, PANEL = 0xFF0F0F1A, ROW = 0xFF161625,
            ROW2 = 0xFF111120, BORDER = 0xFF24243A, OFF = 0xFF3A3A4C, TXT = 0xFFFFFFFF, DIM = 0xFF8B8BA3;

    private static class Region {
        int x1, y1, x2, y2, sx1, sx2;
        boolean content;
        Runnable click;
        Modules.Setting slider;
        boolean hit(double mx, double my) { return mx >= x1 && mx < x2 && my >= y1 && my < y2; }
    }

    private Modules.Category cat = Modules.Category.COMBAT;
    private int scroll = 0, contentH = 0, vt = 0, vb = 0;
    private final List<Region> regions = new ArrayList<>();
    private Region dragging = null;

    public NyloScreen() { super(Text.literal("NYLO")); }

    @Override public boolean shouldPause() { return false; }

    private Region region(int x1, int y1, int x2, int y2, boolean content, Runnable click) {
        Region r = new Region();
        r.x1 = x1; r.y1 = y1; r.x2 = x2; r.y2 = y2; r.content = content; r.click = click;
        regions.add(r);
        return r;
    }

    private static void rounded(DrawContext c, int x1, int y1, int x2, int y2, int r, int col) {
        if (r <= 0 || y2 - y1 < 2 * r || x2 - x1 < 2 * r) { c.fill(x1, y1, x2, y2, col); return; }
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            c.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, col);
            c.fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, col);
        }
        c.fill(x1, y1 + r, x2, y2 - r, col);
    }

    private static int lerpColor(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private void drawSwitch(DrawContext ctx, int x, int y, int w, float anim) {
        rounded(ctx, x, y, x + w, y + 12, 6, lerpColor(OFF, ACCENT, anim));
        int kx = x + 2 + (int) (anim * (w - 12));
        rounded(ctx, kx, y + 2, kx + 8, y + 10, 4, TXT);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        regions.clear();
        ctx.fill(0, 0, width, height, 0x88000000);

        int x0 = (width - W) / 2, y0 = (height - H) / 2, x1 = x0 + W, y1 = y0 + H;
        rounded(ctx, x0 - 1, y0 - 1, x1 + 1, y1 + 1, 6, BORDER);
        rounded(ctx, x0, y0, x1, y1, 6, BG);

        // ---------- sidebar ----------
        rounded(ctx, x0 + 4, y0 + 4, x0 + SIDE, y1 - 4, 4, PANEL);
        rounded(ctx, x0 + 10, y0 + 10, x0 + 28, y0 + 28, 4, ACCENT);
        ctx.drawText(textRenderer, "§lN", x0 + 16, y0 + 15, TXT, false);
        ctx.drawText(textRenderer, "§lNYLO", x0 + 34, y0 + 11, TXT, false);
        ctx.drawText(textRenderer, "v1.0.0", x0 + 34, y0 + 21, DIM, false);

        int cy = y0 + 38;
        for (Modules.Category c : Modules.Category.values()) {
            boolean sel = c == cat;
            boolean hov = mx >= x0 + 8 && mx < x0 + SIDE - 4 && my >= cy && my < cy + 20;
            if (sel) rounded(ctx, x0 + 8, cy, x0 + SIDE - 4, cy + 20, 4, ACCENT);
            else if (hov) rounded(ctx, x0 + 8, cy, x0 + SIDE - 4, cy + 20, 4, ROW);
            ctx.drawText(textRenderer, c.icon, x0 + 14, cy + 6, sel ? TXT : DIM, false);
            ctx.drawText(textRenderer, c.title, x0 + 28, cy + 6, sel ? TXT : DIM, false);
            final Modules.Category fc = c;
            region(x0 + 8, cy, x0 + SIDE - 4, cy + 20, false, () -> { cat = fc; scroll = 0; });
            cy += 22;
        }
        ctx.drawText(textRenderer, "Nylo Client", x0 + 12, y1 - 28, TXT, false);
        ctx.drawText(textRenderer, "Play better.", x0 + 12, y1 - 17, DIM, false);

        // ---------- content ----------
        int px1 = x0 + SIDE + 6, cx1 = px1 + 8, cx2 = x1 - 12;
        rounded(ctx, px1, y0 + 4, x1 - 4, y1 - 4, 4, PANEL);

        List<Modules.Module> mods = new ArrayList<>();
        for (Modules.Module m : Modules.ALL) if (m.cat == cat) mods.add(m);

        rounded(ctx, cx1, y0 + 11, cx1 + 14, y0 + 25, 3, ACCENT);
        ctx.drawText(textRenderer, cat.icon, cx1 + 4, y0 + 15, TXT, false);
        ctx.drawText(textRenderer, "§l" + cat.title, cx1 + 20, y0 + 15, TXT, false);
        String cnt = mods.size() + (mods.size() == 1 ? " module" : " modules");
        ctx.drawText(textRenderer, cnt, cx2 - textRenderer.getWidth(cnt), y0 + 15, DIM, false);

        vt = y0 + 34; vb = y1 - 10;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, contentH - (vb - vt))));

        ctx.enableScissor(cx1 - 2, vt, cx2 + 2, vb);
        int y = vt - scroll;

        if (mods.isEmpty()) {
            String t = "No modules in this category yet.";
            ctx.drawText(textRenderer, t, (cx1 + cx2) / 2 - textRenderer.getWidth(t) / 2, vt + 30, DIM, false);
        }

        for (Modules.Module m : mods) {
            boolean on = m.get.getAsBoolean();
            m.anim += ((on ? 1f : 0f) - m.anim) * 0.35f;

            rounded(ctx, cx1, y, cx2, y + 28, 4, ROW);
            ctx.drawText(textRenderer, m.name, cx1 + 8, y + 5, TXT, false);
            ctx.drawText(textRenderer, m.desc, cx1 + 8, y + 16, DIM, false);
            int sx = cx2 - 8 - 26;
            drawSwitch(ctx, sx, y + 8, 26, m.anim);
            if (!m.settings.isEmpty()) ctx.drawText(textRenderer, m.expanded ? "v" : ">", sx - 12, y + 10, DIM, false);

            final Modules.Module fm = m;
            region(cx1, y, sx - 2, y + 28, true, () -> { if (!fm.settings.isEmpty()) fm.expanded = !fm.expanded; });
            region(sx - 2, y, cx2, y + 28, true, () -> fm.set.accept(!fm.get.getAsBoolean()));
            y += 28;

            if (m.expanded) {
                y += 2;
                for (Modules.Setting s : m.settings) {
                    rounded(ctx, cx1 + 6, y, cx2, y + 20, 3, ROW2);
                    ctx.drawText(textRenderer, s.name, cx1 + 14, y + 6, TXT, false);
                    switch (s.kind) {
                        case SLIDER -> {
                            int tx1 = cx1 + 120, tx2 = cx2 - 44, ty = y + 8;
                            double v = s.getD.getAsDouble();
                            double frac = Math.max(0, Math.min(1, (v - s.min) / (s.max - s.min)));
                            rounded(ctx, tx1, ty, tx2, ty + 4, 2, OFF);
                            int fx = tx1 + (int) (frac * (tx2 - tx1));
                            if (fx > tx1 + 3) rounded(ctx, tx1, ty, fx, ty + 4, 2, ACCENT);
                            rounded(ctx, fx - 3, ty - 2, fx + 3, ty + 6, 3, TXT);
                            String vs = s.step >= 1 ? String.valueOf((int) Math.round(v)) : String.format(Locale.ROOT, "%.1f", v);
                            ctx.drawText(textRenderer, vs, cx2 - 8 - textRenderer.getWidth(vs), y + 6, DIM, false);
                            Region r = region(tx1 - 4, y, tx2 + 4, y + 20, true, null);
                            r.slider = s; r.sx1 = tx1; r.sx2 = tx2;
                        }
                        case TOGGLE -> {
                            boolean b = s.getB.getAsBoolean();
                            drawSwitch(ctx, cx2 - 8 - 22, y + 4, 22, b ? 1f : 0f);
                            final Modules.Setting fs = s;
                            region(cx1 + 6, y, cx2, y + 20, true, () -> fs.setB.accept(!fs.getB.getAsBoolean()));
                        }
                        case CYCLE -> {
                            String t = "< " + s.getS.get() + " >";
                            ctx.drawText(textRenderer, t, cx2 - 8 - textRenderer.getWidth(t), y + 6, 0xFF9AA3FF, false);
                            final Modules.Setting fs = s;
                            region(cx1 + 6, y, cx2, y + 20, true, () -> fs.next.run());
                        }
                    }
                    y += 22;
                }
            }
            y += 4;
        }
        contentH = y + scroll - vt;
        ctx.disableScissor();
    }

    private void setSlider(Region r, double mx) {
        Modules.Setting s = r.slider;
        double frac = Math.max(0, Math.min(1, (mx - r.sx1) / (double) (r.sx2 - r.sx1)));
        double raw = s.min + frac * (s.max - s.min);
        double snapped = Math.round(raw / s.step) * s.step;
        s.setD.accept(Math.max(s.min, Math.min(s.max, snapped)));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (!r.hit(mx, my)) continue;
            if (r.content && (my < vt || my > vb)) continue;
            if (r.slider != null) { dragging = r; setSlider(r, mx); }
            else if (r.click != null) r.click.run();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { setSlider(dragging, mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll -= (int) (vertical * 14);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
