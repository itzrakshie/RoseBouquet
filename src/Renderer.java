// Created by Raksha (@itzrakshie)
// Procedural Digital Floral Art — Java
import java.awt.*;
import java.awt.image.*;
import java.util.*;

/** Lighting, shadow map, per-character z-buffer, glyph blitting and bloom. */
final class Renderer {
    static final int W = 1080, H = 1920, CW = 4, CH = 6, COLS = W / CW, ROWS = 1270 / CH;
    static final double[] L = Geometry.norm(Geometry.v(-0.45, -0.6, 0.65));
    private static final String[] SETS = {":;=+*xX%#&@", "'\"/\\lvyYVW", "|!1lI[]H", "-~+=coZ0#", "~-=≈≡§SB", ".:*+o%#@$"};
    private final Map<Character, boolean[]> glyphs = new HashMap<>();
    private final float[] depth = new float[COLS * ROWS];
    private final int[] color = new int[COLS * ROWS];
    private final byte[] mat = new byte[COLS * ROWS];

    double sweep;

    Renderer() {
        BufferedImage im = new BufferedImage(CW, CH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 7));
        for (String set : SETS) for (char ch : set.toCharArray()) {
            g.setColor(Color.BLACK); g.fillRect(0, 0, CW, CH);
            g.setColor(Color.WHITE); g.drawString(String.valueOf(ch), 0, CH - 1);
            boolean[] m = new boolean[CW * CH];
            for (int i = 0; i < m.length; i++) m[i] = (im.getRGB(i % CW, i / CW) & 255) > 90;
            glyphs.put(ch, m);
        }
        g.dispose();
    }

    /** Bakes diffuse, ambient, specular and cast shadow into each point's colour (once). */
    static void light(Geometry.Cloud c) {
        double[] a = Geometry.norm(Geometry.cross(L, Geometry.v(0, 1, 0))), b = Geometry.cross(L, a);
        int S = 700;
        float[] map = new float[S * S];
        Arrays.fill(map, -1e9f);
        int[] cell = new int[c.n];
        float[] d = new float[c.n];
        for (int i = 0; i < c.n; i++) {
            int u = (int) ((c.x[i] * a[0] + c.y[i] * a[1] + c.z[i] * a[2]) / 3 + 200);
            int w = (int) ((c.x[i] * b[0] + c.y[i] * b[1] + c.z[i] * b[2]) / 3 + 200);
            cell[i] = Math.floorMod(u, S) + S * Math.floorMod(w, S);
            d[i] = (float) (c.x[i] * L[0] + c.y[i] * L[1] + c.z[i] * L[2]);
            map[cell[i]] = Math.max(map[cell[i]], d[i]);
        }
        double[] half = Geometry.norm(Geometry.v(L[0], L[1], L[2] + 1));
        double[] gloss = {0.22, 0.12, 0.15, 0.12, 0.7, 0.55};
        for (int i = 0; i < c.n; i++) {
            double diff = Math.abs(c.nx[i] * L[0] + c.ny[i] * L[1] + c.nz[i] * L[2]);
            double spec = Math.pow(Math.max(0, c.nx[i] * half[0] + c.ny[i] * half[1] + c.nz[i] * half[2]), c.mat[i] >= Geometry.SATIN ? 14 : 30);
            double shade = d[i] < map[cell[i]] - 16 ? 0.62 : 1;
            double k = (c.mat[i] == Geometry.GOLD ? 0.55 : 0.42) + 0.82 * diff * shade, s = spec * gloss[c.mat[i]] * shade * 190;
            int r = (int) Math.min(255, (c.rgb[i] >> 16 & 255) * k + s), g = (int) Math.min(255, (c.rgb[i] >> 8 & 255) * k + s * 0.75);
            int bl = (int) Math.min(255, (c.rgb[i] & 255) * k + s * 0.6);
            c.rgb[i] = r << 16 | g << 8 | bl;
        }
    }

    void clear() { Arrays.fill(depth, -1e9f); }

    /** Projects with yaw, perspective and zoom; points with born > reveal are hidden. */
    void draw(Geometry.Cloud c, double[] offset, double reveal, double[] scale, double[][] centers,
              double yaw, double zoom, double cx, double cy) {
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        for (int i = 0; i < c.n; i++) {
            if (c.born[i] > reveal) continue;
            double x = c.x[i] + offset[0], y = c.y[i] + offset[1], z = c.z[i] + offset[2];
            int g = c.group[i];
            if (g > 0 && scale != null) {
                double s = scale[g]; if (s <= 0) continue;
                double[] o = centers[g];
                x = o[0] + (x - o[0]) * s; y = o[1] + (y - o[1]) * s; z = o[2] + (z - o[2]) * s;
            }
            double rx = (x - 540) * cos + z * sin, rz = z * cos - (x - 540) * sin;
            double p = zoom * 2400 / (2400 - rz);
            int col = (int) ((540 + (rx + 540 - cx) * p) / CW), row = (int) ((625 + (y - cy) * p) / CH);
            if (col < 0 || row < 0 || col >= COLS || row >= ROWS) continue;
            int k = row * COLS + col;
            if (rz > depth[k]) { depth[k] = (float) rz; color[k] = c.rgb[i]; mat[k] = c.mat[i]; }
        }
    }

    /** Writes the cells as glyphs; depth differences darken creases so petals separate. */
    void resolve(int[] px) {
        for (int row = 0; row < ROWS; row++) for (int col = 0; col < COLS; col++) {
            int k = row * COLS + col;
            if (depth[k] < -1e8f) continue;
            double occ = 0;
            for (int n : new int[]{-2, 2, -2 * COLS, 2 * COLS}) {
                int j = k + n;
                if (j >= 0 && j < depth.length) occ += Math.max(0, Math.min(1, (depth[j] - depth[k] - 2) / 16));
            }
            double sh = 1 - 0.16 * occ;
            int r = (int) ((color[k] >> 16 & 255) * sh), g = (int) ((color[k] >> 8 & 255) * sh), b = (int) ((color[k] & 255) * sh);
            if (mat[k] >= Geometry.SATIN) {
                int glint = (int) (55 * Math.exp(-Math.pow((col + row - sweep) / 9.0, 2)));
                r = Math.min(255, r + glint); g = Math.min(255, g + glint * 4 / 5); b = Math.min(255, b + glint / 2);
            }
            String set = SETS[mat[k]];
            double lum = (0.45 * r + 0.4 * g + 0.15 * b) / 200;
            boolean[] m = glyphs.get(set.charAt((int) Math.min(set.length() - 1, lum * set.length())));
            int ink = Math.min(255, r * 5 / 4 + 14) << 16 | Math.min(255, g * 5 / 4 + 5) << 8 | Math.min(255, b * 5 / 4 + 7);
            int bg = (r * 2 / 3) << 16 | (g * 2 / 3) << 8 | (b * 2 / 3);
            for (int y = 0; y < CH; y++) for (int x = 0; x < CW; x++)
                px[(row * CH + y) * W + col * CW + x] = m[y * CW + x] ? ink : bg;
        }
    }

    /** Soft glow: quarter-resolution bright pass, box blurred by sampling, added back. */
    static void bloom(int[] px) {
        int w = W / 4, h = H / 4;
        int[][] s = new int[3][w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int p = px[y * 4 * W + x * 4 + W + 1];
            for (int c = 0; c < 3; c++) s[c][y * w + x] = Math.max(0, (p >> (16 - 8 * c) & 255) - 90);
        }
        for (int pass = 0; pass < 4; pass++) for (int[] a : s) {
            int step = pass % 2 == 0 ? 1 : w;
            int[] src = a.clone();
            for (int i = 3 * step; i < a.length - 3 * step; i++) {
                int t = 0;
                for (int j = -3; j <= 3; j++) t += src[i + j * step];
                a[i] = t / 7;
            }
        }
        for (int y = 0; y < ROWS * CH; y++) for (int x = 0; x < W; x++) {
            int i = y * W + x, j = Math.min(h - 1, y / 4) * w + x / 4, p = px[i], out = 0;
            for (int c = 0; c < 3; c++) out |= Math.min(255, (p >> (16 - 8 * c) & 255) + s[c][j] * 2 / 5) << (16 - 8 * c);
            px[i] = out;
        }
    }
}
