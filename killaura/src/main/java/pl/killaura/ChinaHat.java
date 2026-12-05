package pl.killaura;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

public class ChinaHat {

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.hat || mc.player == null || ctx.consumers() == null || ctx.matrixStack() == null) return;
        if (mc.options.getPerspective().isFirstPerson()) return;

        Vec3d cam = ctx.camera().getPos();
        Vec3d p = mc.player.getLerpedPos(ctx.tickCounter().getTickDelta(false));
        double top = p.y + mc.player.getHeight() - 0.02;

        MatrixStack ms = ctx.matrixStack();
        ms.push();
        ms.translate(p.x - cam.x, top - cam.y, p.z - cam.z);
        MatrixStack.Entry e = ms.peek();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getLines());

        final int seg = 36;
        final double r = 0.6, h = 0.3;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            double x1 = Math.cos(a1) * r, z1 = Math.sin(a1) * r;
            double x2 = Math.cos(a2) * r, z2 = Math.sin(a2) * r;
            int col = color(i);
            line(vc, e, x1, 0, z1, x2, 0, z2, col);            // obrecz
            if (i % 2 == 0) line(vc, e, x1, 0, z1, 0, h, 0, col); // linie do czubka
        }
        ms.pop();

        if (ctx.consumers() instanceof VertexConsumerProvider.Immediate imm) imm.draw(RenderLayer.getLines());
    }

    private static int color(int i) {
        int c = Config.HAT_COLORS[Config.hatColor];
        if (c != 0) return c;
        float hue = ((System.currentTimeMillis() / 15 + i * 10) % 360) / 360f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 1f, 1f);
    }

    private static void line(VertexConsumer vc, MatrixStack.Entry e, double x1, double y1, double z1,
                             double x2, double y2, double z2, int col) {
        float dx = (float) (x2 - x1), dy = (float) (y2 - y1), dz = (float) (z2 - z1);
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= len; dy /= len; dz /= len;
        vc.vertex(e, (float) x1, (float) y1, (float) z1).color(col).normal(e, dx, dy, dz);
        vc.vertex(e, (float) x2, (float) y2, (float) z2).color(col).normal(e, dx, dy, dz);
    }
}
