package pl.killaura;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class Modules {

    public enum Category {
        COMBAT("Combat", "C"), MOVEMENT("Movement", "M"), RENDER("Render", "R"), PLAYER("Player", "P"),
        WORLD("World", "W"), MISC("Misc", "X"), CLIENT("Client", "N");
        public final String title, icon;
        Category(String t, String i) { title = t; icon = i; }
    }

    public enum Kind { SLIDER, TOGGLE, CYCLE }

    public static class Setting {
        public Kind kind;
        public String name;
        public double min, max, step;
        public DoubleSupplier getD;
        public DoubleConsumer setD;
        public BooleanSupplier getB;
        public Consumer<Boolean> setB;
        public Supplier<String> getS;
        public Runnable next;

        public static Setting slider(String n, double min, double max, double step, DoubleSupplier g, DoubleConsumer s) {
            Setting x = new Setting(); x.kind = Kind.SLIDER; x.name = n; x.min = min; x.max = max; x.step = step; x.getD = g; x.setD = s; return x;
        }
        public static Setting toggle(String n, BooleanSupplier g, Consumer<Boolean> s) {
            Setting x = new Setting(); x.kind = Kind.TOGGLE; x.name = n; x.getB = g; x.setB = s; return x;
        }
        public static Setting cycle(String n, Supplier<String> g, Runnable next) {
            Setting x = new Setting(); x.kind = Kind.CYCLE; x.name = n; x.getS = g; x.next = next; return x;
        }
    }

    public static class Module {
        public final String name, desc;
        public final Category cat;
        public final BooleanSupplier get;
        public final Consumer<Boolean> set;
        public final List<Setting> settings = new ArrayList<>();
        public boolean expanded = false;
        public float anim = 0f;

        public Module(String name, String desc, Category cat, BooleanSupplier get, Consumer<Boolean> set, Setting... s) {
            this.name = name; this.desc = desc; this.cat = cat; this.get = get; this.set = set;
            for (Setting x : s) settings.add(x);
        }
    }

    public static final List<Module> ALL = new ArrayList<>();

    static {
        ALL.add(new Module("KillAura", "Attack nearby enemies.", Category.COMBAT,
                () -> Config.aura, v -> Config.aura = v,
                Setting.slider("Range", 2.0, 6.0, 0.5, () -> Config.range, v -> Config.range = v),
                Setting.cycle("Targets", () -> Config.onlyHostile ? "Hostile mobs" : "All entities",
                        () -> Config.onlyHostile = !Config.onlyHostile)));

        ALL.add(new Module("AutoTrap", "Trap players in obsidian.", Category.COMBAT,
                () -> Config.trap, v -> Config.trap = v,
                Setting.toggle("Roof", () -> Config.trapRoof, v -> Config.trapRoof = v),
                Setting.slider("Blocks per tick", 1, 4, 1, () -> Config.blocksPerTick, v -> Config.blocksPerTick = (int) Math.round(v)),
                Setting.slider("Target range", 3, 7, 1, () -> Config.trapRange, v -> Config.trapRange = v)));

        ALL.add(new Module("ChinaHat", "Fancy hat above your head.", Category.RENDER,
                () -> Config.hat, v -> Config.hat = v,
                Setting.cycle("Color", () -> Config.HAT_NAMES[Config.hatColor],
                        () -> Config.hatColor = (Config.hatColor + 1) % Config.HAT_NAMES.length)));

        ALL.add(new Module("HUD", "Show the NYLO info overlay.", Category.CLIENT,
                () -> Config.hud, v -> Config.hud = v));
    }
}
