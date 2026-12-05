package pl.killaura;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class KillAuraMod implements ClientModInitializer {

    public static int kills = 0;
    private static LivingEntity lastTarget = null;
    private static KeyBinding auraKey, trapKey, menuKey;

    @Override
    public void onInitializeClient() {
        auraKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killaura.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.killaura"));
        trapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killaura.trap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.killaura"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killaura.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.killaura"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::renderHud);
        WorldRenderEvents.LAST.register(ChinaHat::render);
    }

    private void onTick(MinecraftClient mc) {
        while (auraKey.wasPressed()) Config.aura = !Config.aura;
        while (trapKey.wasPressed()) Config.trap = !Config.trap;
        while (menuKey.wasPressed()) mc.setScreen(new NyloScreen());

        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        if (lastTarget != null && !lastTarget.isAlive()) { kills++; lastTarget = null; }

        AutoTrap.tick(mc);

        if (!Config.aura) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        LivingEntity best = null;
        double bestDist = Config.range * Config.range;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive()) continue;
            if (Config.onlyHostile && !(le instanceof HostileEntity)) continue;
            if (le instanceof PlayerEntity && Config.onlyHostile) continue;
            double d = mc.player.squaredDistanceTo(le);
            if (d < bestDist) { bestDist = d; best = le; }
        }

        if (best != null) {
            lastTarget = best;
            mc.interactionManager.attackEntity(mc.player, best);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private static String st(boolean b) { return b ? "§aON" : "§cOFF"; }

    private void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.player == null || !Config.hud) return;

        boolean showTrapLine = Config.trap && !Config.trapStatus.isEmpty();
        int x = 6, y = 6, w = 140, h = 62 + (showTrapLine ? 11 : 0);
        int accent = Config.aura ? 0xFF55FF55 : 0xFFFF5555;

        ctx.fill(x, y, x + w, y + h, 0xAA101018);
        ctx.fill(x, y, x + 3, y + h, accent);
        ctx.fill(x + 3, y, x + w, y + 14, 0xAA1E1E2C);

        ctx.drawTextWithShadow(mc.textRenderer, "§lNYLO §7v1.0.0", x + 8, y + 3, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, "Kill Aura: " + st(Config.aura) + " §7(" + Config.range + ")", x + 8, y + 19, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, "China Hat: " + st(Config.hat), x + 8, y + 30, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, "Auto Trap: " + st(Config.trap), x + 8, y + 41, 0xFFFFFFFF);
        int yy = y + 52;
        if (showTrapLine) {
            ctx.drawTextWithShadow(mc.textRenderer, "§7> " + Config.trapStatus, x + 8, yy, 0xFFFFFFFF);
            yy += 11;
        }
        ctx.drawTextWithShadow(mc.textRenderer, "Kills: §b" + kills, x + 8, yy, 0xFFFFFFFF);
    }
}
