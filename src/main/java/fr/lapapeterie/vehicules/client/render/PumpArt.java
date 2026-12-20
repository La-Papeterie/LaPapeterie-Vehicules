package fr.lapapeterie.vehicules.client.render;

import java.util.List;
import java.util.Locale;

/** Façade de la pompe : enseigne, écran, tableau des prix, pavé/lecteur de carte, pistolets. */
public final class PumpArt {
    private static final int SCREEN = 0xFF0A0C0D;
    private static final int FRAME = 0xFF2B2F33;
    private static final int STEEL = 0xFFAEB4BA;
    private static final int LED = 0xFFB52E;
    private static final int LED_DIM = 0x8A6A2A;
    private static final String[] NOZZLE_NAMES = {"E85", "E10", "98", "B7", "ÉLEC"};
    private static final int[] NOZZLE_COLORS = {0xFF1F6FD0, 0xFF2E9E3F, 0xFF176B2A, 0xFFE8B21E, 0xFF19A7C9};

    public record State(String station, String amount, String units, String unit, boolean dispensing, boolean blink,
                        String product, List<TotemArt.Row> rows) {}

    private PumpArt() {}

    /** {@code z} : plan de la façade avant. */
    public static void draw(Canvas c, float z, State s) {
        // Enseigne
        if (!s.station().isEmpty()) {
            c.rect(-0.34F, 1.828F, 0.34F, 1.873F, z + 0.001F, FRAME, false);
            String name = c.cut(s.station().toUpperCase(Locale.ROOT), 0.64F, 0.036F);
            c.text(name, 0F, 1.87F, z + 0.003F, 0.036F, 0xFFFFFF, 1);
        }

        // Écran avec visière et cadre métal
        c.rect(-0.35F, 1.27F, 0.35F, 1.82F, z, FRAME, false);
        c.frame(-0.35F, 1.27F, 0.35F, 1.82F, z + 0.001F, 0.02F, STEEL);
        c.rect(-0.32F, 1.30F, 0.32F, 1.79F, z + 0.002F, SCREEN, false);
        c.box(-0.36F, 1.80F, z, 0.36F, 1.825F, z + 0.06F, FRAME);
        float tz = z + 0.004F;
        int value = s.dispensing() ? LED : LED_DIM;
        c.text("MONTANT", -0.29F, 1.765F, tz, 0.045F, 0xA0A0A0, 0);
        c.text(s.amount(), 0.29F, 1.71F, tz, 0.1F, value, 2);
        c.rect(-0.30F, 1.59F, 0.30F, 1.594F, tz, 0xFF2A3035, true);
        c.text(s.unit().equals("kWh") ? "KWH" : "LITRES", -0.29F, 1.575F, tz, 0.045F, 0xA0A0A0, 0);
        c.text(s.units(), 0.29F, 1.52F, tz, 0.1F, value, 2);
        if (s.dispensing() && s.blink()) {
            c.rect(-0.29F, 1.33F, -0.25F, 1.37F, tz, 0xFF2FBF5A, true);
        }

        // Tableau des prix (le carburant servi est surligné)
        float top = 1.2F;
        // Les lignes se resserrent pour rester au-dessus du clavier
        float line = Math.min(0.07F, 0.28F / Math.max(1, s.rows().size()));
        float size = line * 0.78F;
        if (!s.rows().isEmpty()) {
            float bottom = top - s.rows().size() * line - 0.03F;
            c.rect(-0.32F, bottom, 0.32F, top + 0.02F, z, 0xFF14181C, false);
            c.frame(-0.33F, bottom - 0.01F, 0.33F, top + 0.03F, z + 0.001F, 0.012F, STEEL);
            for (TotemArt.Row row : s.rows()) {
                if (s.dispensing() && row.name().equals(s.product())) {
                    c.rect(-0.31F, top - line + 0.012F, 0.31F, top + 0.012F, z + 0.002F, 0xFF1E5E2E, true);
                }
                c.text(c.cut(row.name(), 0.38F, size), -0.29F, top, tz, size, 0xE0E0E0, 0);
                c.text(row.price(), 0.29F, top, tz, size, LED, 2);
                top -= line;
            }
        }

        keypad(c, z, 0.74F);
        nozzles(c, z, s);
    }

    private static void keypad(Canvas c, float z, float y) {
        c.rect(-0.30F, y, 0.30F, y + 0.13F, z + 0.001F, STEEL, false);
        for (int col = 0; col < 3; col++) {
            for (int row = 0; row < 4; row++) {
                float x = -0.27F + col * 0.06F;
                float ky = y + 0.012F + row * 0.028F;
                int color = row == 0 && col == 2 ? 0xFF2E9E3F : row == 0 && col == 0 ? 0xFFC0392B : 0xFF3A3F45;
                c.box(x, ky, z + 0.002F, x + 0.045F, ky + 0.02F, z + 0.014F, color);
            }
        }
        c.rect(-0.04F, y + 0.02F, 0.13F, y + 0.11F, z + 0.003F, FRAME, false);
        c.rect(-0.02F, y + 0.045F, 0.11F, y + 0.058F, z + 0.005F, SCREEN, false);
        c.text("CB", 0.045F, y + 0.105F, z + 0.006F, 0.035F, 0x9FD6FF, 1);
        c.rect(0.17F, y + 0.02F, 0.27F, y + 0.11F, z + 0.003F, FRAME, false);
        c.rect(0.185F, y + 0.06F, 0.255F, y + 0.07F, z + 0.005F, 0xFFE9E4DA, false);
        c.text("TICKET", 0.22F, y + 0.05F, z + 0.006F, 0.022F, 0xC0C0C0, 1);
    }

    /** Un pistolet par carburant (absent pendant qu'il sert), avec son flexible. */
    private static void nozzles(Canvas c, float z, State s) {
        float bottom = 0.22F;
        float top = 0.70F;
        c.rect(-0.34F, bottom, 0.34F, top, z + 0.002F, 0xFFE9E4DA, false);
        c.frame(-0.35F, bottom - 0.01F, 0.35F, top + 0.01F, z + 0.003F, 0.014F, STEEL);
        float width = 0.68F / NOZZLE_NAMES.length;
        for (int i = 0; i < NOZZLE_NAMES.length; i++) {
            float x1 = -0.34F + i * width + 0.012F;
            float x2 = x1 + width - 0.024F;
            float cx = (x1 + x2) / 2;
            int color = NOZZLE_COLORS[i];
            c.rect(x1, top - 0.11F, x2, top - 0.02F, z + 0.004F, color, false);
            c.text(NOZZLE_NAMES[i], cx, top - 0.042F, z + 0.006F, 0.045F, 0xFFFFFF, 1);
            // Logement noir
            c.rect(x1 + 0.008F, top - 0.33F, x2 - 0.008F, top - 0.12F, z + 0.004F, 0xFF1A1C1F, false);
            if (s.dispensing() && matches(s.product(), NOZZLE_NAMES[i])) {
                continue;
            }
            // Bec, corps coloré, poignée, gâchette et flexible
            c.box(cx - 0.008F, top - 0.17F, z + 0.01F, cx + 0.008F, top - 0.13F, z + 0.035F, STEEL);
            c.box(cx - 0.032F, top - 0.25F, z + 0.006F, cx + 0.032F, top - 0.17F, z + 0.055F, color);
            c.box(cx - 0.018F, top - 0.34F, z + 0.01F, cx + 0.018F, top - 0.25F, z + 0.045F, Canvas.shade(color, 0.7F));
            c.box(cx + 0.02F, top - 0.33F, z + 0.02F, cx + 0.032F, top - 0.25F, z + 0.032F, 0xFF222222);
            c.box(cx + 0.008F, top - 0.34F, z + 0.02F, cx + 0.032F, top - 0.33F, z + 0.032F, 0xFF222222);
            c.box(cx - 0.012F, bottom + 0.07F, z + 0.008F, cx + 0.012F, top - 0.34F, z + 0.032F, 0xFF222222);
            c.box(cx - 0.03F, bottom + 0.04F, z + 0.008F, cx + 0.012F, bottom + 0.07F, z + 0.032F, 0xFF222222);
        }
    }

    private static boolean matches(String product, String nozzle) {
        String p = product.toUpperCase(Locale.ROOT);
        return switch (nozzle) {
            case "E85" -> p.contains("E85") || p.contains("THANOL");
            case "E10" -> p.contains("E10") || p.contains("95");
            case "98" -> p.contains("98");
            case "B7" -> p.contains("GAZOLE") || p.contains("B7") || p.contains("DIESEL");
            default -> p.contains("LEC");
        };
    }
}
