package pl.killaura;

public class Config {
    // Kill Aura
    public static boolean aura = false;
    public static double range = 4.0;
    public static boolean onlyHostile = true;

    // China Hat
    public static boolean hat = true;
    public static int hatColor = 0;
    public static final String[] HAT_NAMES = {"Pink", "Cyan", "Yellow", "Red", "Green", "Rainbow"};
    public static final int[] HAT_COLORS = {0xFFFF55FF, 0xFF55FFFF, 0xFFFFFF55, 0xFFFF5555, 0xFF55FF55, 0};

    // Auto Trap
    public static boolean trap = false;
    public static double trapRange = 5.0;     // jak daleko szuka celu
    public static boolean trapRoof = true;    // czy zamykac gore
    public static int blocksPerTick = 1;      // 1-4

    // Client
    public static boolean hud = true;

    public static String trapStatus = "";
}
