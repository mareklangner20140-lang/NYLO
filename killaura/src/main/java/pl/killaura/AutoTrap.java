package pl.killaura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class AutoTrap {

    private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    public static void tick(MinecraftClient mc) {
        if (!Config.trap) { Config.trapStatus = ""; return; }
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        // znajdz obsydian na pasku
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.OBSIDIAN)) { slot = i; break; }
        }
        if (slot == -1) { Config.trapStatus = "No obsidian"; return; }

        // najblizszy gracz
        PlayerEntity target = null;
        double best = Config.trapRange * Config.trapRange;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive()) continue;
            double d = mc.player.squaredDistanceTo(p);
            if (d < best) { best = d; target = p; }
        }
        if (target == null) { Config.trapStatus = "No target"; return; }

        BlockPos base = target.getBlockPos();
        List<BlockPos> list = new ArrayList<>();
        for (Direction d : SIDES) list.add(base.offset(d));            // dolny pierscien
        for (Direction d : SIDES) list.add(base.offset(d).up());       // gorny pierscien
        if (Config.trapRoof) {
            for (Direction d : SIDES) list.add(base.offset(d).up(2));  // podpory dachu
            list.add(base.up(2));                                      // dach
        }

        int prev = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = slot;

        int placed = 0, missing = 0;
        for (BlockPos pos : list) {
            if (!mc.world.getBlockState(pos).isReplaceable()) continue;
            missing++;
            if (placed >= Config.blocksPerTick) continue;
            if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) > 4.5) continue;
            if (place(mc, pos)) placed++;
        }

        mc.player.getInventory().selectedSlot = prev;
        Config.trapStatus = missing == 0 ? "Trapped: " + target.getName().getString()
                                         : "Trapping: " + target.getName().getString();
    }

    private static boolean place(MinecraftClient mc, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (mc.world.getBlockState(n).isReplaceable()) continue;  // trzeba sie oprzec o solidny blok
            Direction face = d.getOpposite();
            Vec3d hit = Vec3d.ofCenter(n).add(face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(hit, face, n, false));
            mc.player.swingHand(Hand.MAIN_HAND);
            return true;
        }
        return false;
    }
}
