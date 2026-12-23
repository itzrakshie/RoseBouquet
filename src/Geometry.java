// Created by Raksha (@itzrakshie)
// Procedural Digital Floral Art — Java
import java.util.*;

/** Procedural surfaces sampled into lit points. World units are pixels; +z faces the viewer. */
final class Geometry {
    static final int PETAL = 0, LEAF = 1, STEM = 2, PAPER = 3, SATIN = 4, GOLD = 5;
    interface Surface { double[] at(double u, double v); }
    interface Paint { int at(double u, double v); }

    /** Growable structure-of-arrays point cloud. */
    static final class Cloud {
        int n;
        float[] x = new float[1 << 16], y = x.clone(), z = x.clone(), nx = x.clone(), ny = x.clone(), nz = x.clone(), born = x.clone();
        int[] rgb = new int[1 << 16];
        byte[] mat = new byte[1 << 16], group = new byte[1 << 16];
        void grow() {
            int s = n * 2;
            x = Arrays.copyOf(x, s); y = Arrays.copyOf(y, s); z = Arrays.copyOf(z, s);
            nx = Arrays.copyOf(nx, s); ny = Arrays.copyOf(ny, s); nz = Arrays.copyOf(nz, s);
            born = Arrays.copyOf(born, s); rgb = Arrays.copyOf(rgb, s);
            mat = Arrays.copyOf(mat, s); group = Arrays.copyOf(group, s);
        }
        /** Samples a surface; normals come from the cross product of finite-difference tangents. */
        void add(Surface f, Paint paint, int nu, int nv, int m, int g, double t0, double t1) {
            for (int j = 0; j <= nv; j++) for (int i = 0; i <= nu; i++) {
                double u = (double) i / nu, v = (double) j / nv, e = 0.002;
                double[] p = f.at(u, v), a = f.at(u + e, v), b = f.at(u, v + e);
                double[] d = norm(cross(sub(a, p), sub(b, p)));
                if (d[2] < 0) d = new double[]{-d[0], -d[1], -d[2]};
                if (n == x.length) grow();
                x[n] = (float) p[0]; y[n] = (float) p[1]; z[n] = (float) p[2];
                nx[n] = (float) d[0]; ny[n] = (float) d[1]; nz[n] = (float) d[2];
                born[n] = (float) (t0 + (t1 - t0) * v);
                rgb[n] = paint.at(u, v); mat[n] = (byte) m; group[n++] = (byte) g;
            }
        }
    }

    static double[] v(double x, double y, double z) { return new double[]{x, y, z}; }
    static double[] sub(double[] a, double[] b) { return v(a[0] - b[0], a[1] - b[1], a[2] - b[2]); }
    static double[] mix(double[] a, double[] b, double t) { return v(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t); }
    static double[] cross(double[] a, double[] b) { return v(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]); }
    static double[] norm(double[] a) { double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]) + 1e-12; return v(a[0] / l, a[1] / l, a[2] / l); }
    static double smooth(double a, double b, double t) { t = Math.max(0, Math.min(1, (t - a) / (b - a))); return t * t * (3 - 2 * t); }
    static int blend(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t)); int r = 0;
        for (int s = 0; s <= 16; s += 8) r |= (int) (((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t) << s;
        return r;
    }
    static int ramp(int[] c, double t) {
        t = Math.max(0, Math.min(0.999, t)) * (c.length - 1);
        return blend(c[(int) t], c[(int) t + 1], t - (int) t);
    }
    static double[] bezier(double[] a, double[] b, double[] c, double[] d, double t) {
        double[] p = mix(a, b, t), q = mix(b, c, t), r = mix(c, d, t);
        return mix(mix(p, q, t), mix(q, r, t), t);
    }

    /** Rose: petals on a golden-angle spiral, from a tight bud (q=0) to open, curled outer petals (q=1). */
    static void rose(Cloud c, double[] o, double[] axis, double size, int petals, int[] pal, Random r, int g) {
        double[] w = norm(axis), a = norm(cross(w, v(0, 0.3, 1))), b = cross(w, a);
        double tone = 0.62 + 0.38 * r.nextDouble(), open = 0.84 + 0.34 * r.nextDouble(), ruffle = 0.015 + 0.035 * r.nextDouble(), spin = r.nextDouble() * 6.28;
        for (int k = 0; k < petals; k++) {
            double q = (double) k / (petals - 1), phi = spin + k * 2.39996 + r.nextDouble() * 0.45;
            double s = size * (0.86 + 0.26 * r.nextDouble()), span = 1.75 - 0.75 * q;
            Surface f = (u, t) -> {
                double e = 2 * u - 1, edge = smooth(0.7, 1, t);
                double rad = s * ((0.07 + 0.83 * open * Math.pow(q, 1.2)) * Math.pow(Math.sin(t * 1.5), 0.8) + 0.24 * q * edge
                        + 0.035 * e * (1 - q));
                double h = s * ((0.72 - 0.50 * q) * Math.pow(t, 1.3) - 0.17 * q * edge * edge
                        - 0.20 * e * e * e * e * t * t + 0.02 * ruffle * 2 * Math.sin(5 * e + phi * 3) * edge + ruffle * Math.sin(13 * e + phi) * edge - 0.22 * q);
                double an = phi + e * span * (0.45 + 0.55 * Math.sin(Math.min(1, t * 1.15) * 2.2));
                double ca = Math.cos(an) * rad, sa = Math.sin(an) * rad;
                return v(o[0] + a[0] * ca + b[0] * sa + w[0] * h, o[1] + a[1] * ca + b[1] * sa + w[1] * h,
                        o[2] + a[2] * ca + b[2] * sa + w[2] * h);
            };
            Paint p = (u, t) -> {
                double rim = Math.max(smooth(0.86, 0.99, t), 0.5 * smooth(0.82, 1, Math.abs(2 * u - 1)));
                return blend(0x100004, blend(ramp(pal, -0.05 + 0.33 * q + 0.66 * t * t * t - 0.12 * (1 - t)), pal[5], rim * (0.55 + 0.45 * q)), tone);
            };
            int n = (int) (s * (0.45 + q));
            c.add(f, p, n, (int) (s * 0.8), PETAL, g, 0.3 * (1 - q), 0.3 * (1 - q) + 0.7);
        }
    }

    static void leaf(Cloud c, double[] base, double[] tip, double width) {
        double[] side = norm(cross(sub(tip, base), v(0, 0, 1)));
        c.add((u, t) -> {
            double e = 2 * u - 1, half = width * Math.sin(Math.PI * Math.pow(t, 0.75)) * (1 + 0.04 * Math.sin(t * 60));
            double[] p = mix(base, tip, t);
            return v(p[0] + side[0] * e * half, p[1] + side[1] * e * half, p[2] + 24 * Math.sin(3.14 * t) - 18 * Math.abs(e));
        }, (u, t) -> {
            double vein = Math.abs(u - 0.5) < 0.035 || Math.abs(Math.sin((t - Math.abs(u - 0.5) * 0.6) * 30)) < 0.12 ? 1 : 0;
            return blend(blend(0x10391C, 0x3F8A3A, t), 0x86B85A, vein * 0.7);
        }, (int) (width * 1.8), 200, LEAF, 0, 0.1, 0.8);
    }

    static void tube(Cloud c, double[] a, double[] b, double[] d, double[] e, double rad) {
        c.add((u, t) -> {
            double[] p = bezier(a, b, d, e, t);
            return v(p[0] + rad * Math.cos(u * 6.2832), p[1], p[2] + rad * Math.sin(u * 6.2832));
        }, (u, t) -> blend(0x1B4D24, 0x4E8F3C, u), 16, 260, STEM, 0, 0, 0.6);
    }

    /** Angular black sheet with a gilt border, fanned from a base point to a folded peak. */
    static void sheet(Cloud c, double[] base, double[] left, double[] peak, double[] right, double tone) {
        Surface f = (u, t) -> {
            double[] top = u < 0.5 ? mix(left, peak, u * 2) : mix(peak, right, u * 2 - 1);
            double[] p = mix(base, top, t);
            p[0] += (u - 0.5) * 50 * (1 - t);
            p[2] += 38 * t * (1 - Math.abs(2 * u - 1)) + 5 * Math.sin(u * 19 + tone * 9) * t;
            return p;
        };
        double width = Math.hypot(right[0] - left[0], right[1] - left[1]);
        c.add(f, (u, t) -> {
            boolean gilt = t > 0.983 || Math.min(u, 1 - u) * (width * t + 50 * (1 - t)) < 3.6;
            if (gilt) return blend(0x8C6500, 0xFFE38A, 0.5 + 0.5 * Math.sin(u * 9 + t * 13));
            double fold = u < 0.5 ? 0.25 : 0.7;
            return blend(0x121014, 0x46414C, fold * tone + 0.35 * Math.pow(Math.max(0, Math.sin(t * 4 + u * 3 + tone * 5)), 3));
        }, 560, 560, PAPER, 0, 0, 1);
    }

    static void wrapping(Cloud c, Random r) {
        for (int i = 0; i < 9; i++) {
            double a = (i - 4) * 0.31, w = 135 + r.nextInt(45), lift = r.nextInt(55);
            double[] p = v(540 + 455 * Math.sin(a), 665 - 405 * Math.cos(a) - lift, -150 + (i % 2) * 45);
            double cs = Math.cos(a), sn = Math.sin(a);
            sheet(c, v(540, 1040, -60), v(p[0] - w * cs, p[1] - w * sn + 110, p[2] - 20), p,
                    v(p[0] + w * cs, p[1] + w * sn + 110, p[2] - 20), 0.55 + 0.45 * r.nextDouble());
        }
        for (int s = -1; s <= 1; s += 2) {
            sheet(c, v(540, 1052, 30), v(540 + s * 410, 735, 40), v(540 + s * 385, 560, 90), v(540 + s * 120, 800, 120), 0.9);
            sheet(c, v(540, 1056, 50), v(540 + s * 330, 790, 110), v(540 + s * 250, 700, 190), v(540 - s * 70, 850, 215), 0.7);
            sheet(c, v(540, 1052, 10), v(540 + s * 215, 1140, 5), v(540 + s * 175, 1235, 20), v(540 + s * 15, 1185, 30), 0.8);
        }
    }

    static void band(Cloud c, double[] a, double[] b, double[] d, double[] e, double width, boolean loop) {
        c.add((u, t) -> {
            double[] p = bezier(a, b, d, e, t), q = bezier(a, b, d, e, t + 0.01);
            double[] side = norm(cross(sub(q, p), v(0, 0, 1)));
            double s = (2 * u - 1) * width * (loop ? 0.3 + 0.7 * Math.sin(3.14 * t) : 0.55 + 0.45 * t);
            return v(p[0] + side[0] * s, p[1] + side[1] * s, p[2] + 14 * Math.sin(u * 3.14) + 8 * Math.sin(t * 9));
        }, (u, t) -> blend(blend(0x2E0210, 0x86102C, 0.5 + 0.5 * Math.sin(u * 7 + t * 3)), 0xF07A8C, Math.pow(Math.max(0, Math.sin(u * 3.5 + t * 6)), 8)), 110, 420, SATIN, 0, 0.4, 1);
    }

    static void ribbon(Cloud c) {
        for (int s = -1; s <= 1; s += 2) {
            band(c, v(540, 1046, 245), v(540 + s * 215, 925, 290), v(540 + s * 230, 1150, 280), v(540, 1064, 250), 31, true);
            band(c, v(540, 1060, 240), v(540 - s * 5, 1140, 285), v(540 + s * 150, 1150, 250), v(540 + s * (s < 0 ? 140 : 105), s < 0 ? 1262 : 1240, 235), 23, false);
        }
        c.add((u, t) -> v(540 + 33 * Math.sin(t * 3.14) * Math.cos(u * 6.2832), 1054 - 27 * Math.cos(t * 3.14),
                255 + 30 * Math.sin(t * 3.14) * Math.sin(u * 6.2832)), (u, t) -> blend(0x3A0414, 0x9A1836, 0.5 + 0.5 * Math.sin(u * 25)), 160, 90, SATIN, 0, 0.4, 0.6);
    }

    /** Gold filigree butterfly: Bezier wing outlines, veins, arcs and lattice; flap rotates about the body. */
    static Cloud butterfly(double flap) {
        Cloud c = new Cloud();
        double[][][] wings = {{v(4, -12, 0), v(40, -125, 0), v(215, -115, 0), v(10, 10, 0)},
                              {v(8, 0, 0), v(160, 5, 0), v(95, 150, 0), v(4, 18, 0)}};
        for (int s = -1; s <= 1; s += 2) for (double[][] w : wings) {
            int side = s;
            c.add((u, t) -> {
                double[] edge = bezier(w[0], w[1], w[2], w[3], u);
                double x = 4 + (edge[0] - 4) * t, y = edge[1] * t;
                return v(side * x * Math.cos(flap), y, x * Math.sin(flap) + 14 * t * t);
            }, (u, t) -> {
                boolean wire = t > 0.89 || Math.abs(Math.sin(u * 25)) < 0.2 || Math.abs(t - 0.58 - 0.07 * Math.abs(Math.sin(u * 25))) < 0.035
                        || Math.abs(t - 0.3) < 0.03;
                if (!wire) return blend(0x1C1200, 0x5A3F00, t * (0.5 + 0.5 * Math.sin(u * 60) * Math.sin(t * 30)));
                if (t > 0.93 && Math.sin(u * 70) > 0.75) return 0xFFF0A6;
                return ramp(new int[]{0x8C6500, 0xB8860B, 0xD4AF37, 0xFFD700, 0xFFF0A6}, 0.55 * t + 0.12 + 0.3 * Math.sin(u * 8 + t * 3));
            }, 420, 320, GOLD, 0, 0, 0);
        }
        c.add((u, t) -> v(8 * Math.sin(t * 3.14) * Math.cos(u * 6.28), -28 + 80 * t, 8 * Math.sin(t * 3.14) * Math.sin(u * 6.28) + 14),
                (u, t) -> Math.sin(t * 40) > 0.4 ? 0x8C6500 : 0xFFD700, 40, 100, GOLD, 0, 0, 0);
        for (int s = -1; s <= 1; s += 2) {
            int side = s;
            c.add((u, t) -> v(side * 48 * t * t + u * 4, -27 - 66 * t, 20), (u, t) -> 0xD4AF37, 6, 110, GOLD, 0, 0, 0);
            c.add((u, t) -> v(side * 49 + 6 * u * Math.cos(t * 6.28), -95 + 6 * u * Math.sin(t * 6.28), 21), (u, t) -> 0xFFF0A6, 10, 30, GOLD, 0, 0, 0);
        }
        return c;
    }
}
