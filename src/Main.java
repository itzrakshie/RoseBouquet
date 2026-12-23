// Created by Raksha (@itzrakshie)
// Procedural Digital Floral Art — Java
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javax.imageio.ImageIO;

/** Scene assembly, 15 s timeline, code panel and PNG/MP4 export. */
public class Main {
    static final int FPS = 30, SECONDS = 15;
    static final Geometry.Cloud scene = new Geometry.Cloud();
    static final double[][] centers = new double[64][3];
    static final Renderer renderer = new Renderer();
    static final List<String> code = new ArrayList<>();
    static final Pattern TOKEN = Pattern.compile("(//.*|/\\*.*)|(\"[^\"]*\")|\\b(static|final|double|int|float|new|return|for|if|void|class|byte)\\b|\\b(\\d[\\d.xA-F]*)\\b");
    static final List<Integer> excerpt = new ArrayList<>(), lineNo = new ArrayList<>();
    static int roses;
    static double restX, restY;

    public static void main(String[] args) throws Exception {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(Path.of("bouquet.properties"))) { p.load(r); }
        build(p);
        loadExcerpts();
        Files.createDirectories(Path.of("out"));
        if (args.length == 0 || args[0].equals("png")) {
            ImageIO.write(frame(14.5), "png", new File("out/bouquet.png"));
        } else if (args[0].equals("frame")) {
            ImageIO.write(frame(Double.parseDouble(args[1])), "png", new File("out/frame.png"));
        } else video();
    }

    static void loadExcerpts() throws IOException {
        String[][] picks = {{"Geometry", "static void rose("}, {"Geometry", "static Cloud butterfly("}, {"Renderer", "static void light("},
                {"Geometry", "static int blend("}, {"Renderer", "void resolve("}, {"Main", "static BufferedImage frame("}};
        for (String[] pick : picks) {
            List<String> lines = Files.readAllLines(Path.of("src", pick[0] + ".java"));
            int i = 0;
            while (!lines.get(i).contains(pick[1])) i++;
            excerpt.add(code.size()); code.add("// Created by Raksha · " + pick[0] + ".java"); lineNo.add(1);
            for (int j = i; j < Math.min(lines.size(), i + 16); j++) {
                excerpt.add(code.size()); code.add(lines.get(j)); lineNo.add(j + 1);
            }
        }
    }

    static void build(Properties p) {
        Random r = new Random(Long.parseLong(p.getProperty("seed")));
        int[] pal = Arrays.stream(p.getProperty("colors").split(",")).mapToInt(s -> Integer.parseInt(s.trim(), 16)).toArray();
        roses = Math.min(63, Integer.parseInt(p.getProperty("roses")));
        double size = Double.parseDouble(p.getProperty("roseSize")), spread = Double.parseDouble(p.getProperty("spread"));
        restX = Double.parseDouble(p.getProperty("butterflyX"));
        restY = Double.parseDouble(p.getProperty("butterflyY"));
        Geometry.wrapping(scene, r);
        for (int i = 0; i < roses; i++) {
            double q = Math.sqrt((i + 0.15) / roses), a = i * 2.39996 + 0.6;
            double x = Math.cos(a) * q, y = Math.sin(a) * q;
            double[] o = Geometry.v(540 + x * spread, 500 + y * spread * 0.72, 160 - 120 * q * q);
            centers[i + 1] = o;
            Geometry.rose(scene, o, Geometry.v(x * 0.75, y * 0.6 - 0.25, 1), size * (1.08 - 0.15 * q),
                    Integer.parseInt(p.getProperty("petals")) + r.nextInt(9) - 4, pal, r, i + 1);
            Geometry.tube(scene, o, Geometry.v(540 + x * 90, 800, 20), Geometry.v(540, 960, 0),
                    Geometry.v(540 - x * 75, 1225 + r.nextInt(30), 0), 6);
        }
        for (int i = 0; i < 14; i++) {
            double a = i * 6.2832 / 16 + 0.2, len = 290 + r.nextInt(60);
            Geometry.leaf(scene, Geometry.v(540 + Math.cos(a) * 110, 540 + Math.sin(a) * 90, 10),
                    Geometry.v(540 + Math.cos(a) * len, 500 + Math.sin(a) * len * 0.8, 20), 48);
        }
        Geometry.ribbon(scene);
        Renderer.light(scene);
    }

    static double[] mix(double[] a, double[] b, double t) { return Geometry.mix(a, b, t); }

    static BufferedImage frame(double t) {
        BufferedImage im = new BufferedImage(Renderer.W, Renderer.H, BufferedImage.TYPE_INT_RGB);
        int[] px = ((DataBufferInt) im.getRaster().getDataBuffer()).getData();
        double close = Geometry.smooth(7.2, 9, t) - Geometry.smooth(10.8, 12.5, t);
        double zoom = 0.94 + 0.8 * close, cx = 540 - 60 * close + 90 * close * Geometry.smooth(9, 11, t), cy = 648 - 150 * close;
        double yaw = 0.16 * Math.sin((t - 2) * 0.55) * (1 - Geometry.smooth(12, 13.5, t));
        double[] scale = new double[64];
        for (int i = 1; i <= roses; i++) scale[i] = Geometry.smooth(0, 1, (t - 2.8 - i * 0.2) / 1.8);
        renderer.clear();
        renderer.draw(scene, new double[3], Geometry.smooth(2, 6.5, t) * 1.001, scale, centers, yaw, zoom, cx, cy);
        // Butterfly: enters from the left, circles to the bouquet, then settles with slower wings.
        double[] pos = Geometry.bezier(Geometry.v(-120, 850, 250), Geometry.v(420, 330, 300), Geometry.v(1050, 800, 300),
                Geometry.v(restX, restY, 270), Geometry.smooth(0, 12.8, t));
        double settle = Geometry.smooth(12, 13.2, t);
        pos[1] += 14 * Math.sin(t * 5) * (1 - settle);
        double flap = 0.55 + (0.6 - 0.45 * settle) * Math.sin(t * (15 - 11 * settle));
        Geometry.Cloud fly = Geometry.butterfly(flap);
        Renderer.light(fly);
        renderer.draw(fly, pos, 1, null, null, yaw, zoom, cx, cy);
        Graphics2D g = im.createGraphics();
        float hx = (float) (540 + (pos[0] - cx) * zoom * 1.12), hy = (float) (625 + (pos[1] - cy) * zoom * 1.12);
        g.setPaint(new RadialGradientPaint(hx, hy, (float) (170 * zoom), new float[]{0, 1},
                new Color[]{new Color(255, 196, 60, 55), new Color(255, 196, 60, 0)}));
        g.fillRect(0, 0, Renderer.W, 1270);
        renderer.sweep = (t * 120) % 700 - 100;
        renderer.resolve(px);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        Random r = new Random(99);
        double glow = Geometry.smooth(11.5, 13, t);
        for (int i = 0; i < 130; i++) {
            double x = 80 + r.nextInt(920), y = r.nextInt(1180) - (t * (6 + r.nextInt(12))) % 80, ph = r.nextDouble() * 6;
            int a = (int) (glow * (90 + 120 * Math.max(0, Math.sin(t * 2 + ph))));
            g.setColor(new Color(255, 215, 90, a));
            g.drawString(i % 9 == 0 ? "+" : ".", (int) x, (int) y + 60);
        }
        panel(g, t);
        credit(g, "Raksha · @itzrakshie presents", 110, 30, Geometry.smooth(0.2, 0.9, t) - Geometry.smooth(2.2, 3, t));
        double end = Geometry.smooth(12.6, 13.6, t);
        credit(g, "A little piece of art, crafted with code.", 92, 27, end);
        credit(g, "Created by Raksha · @itzrakshie", 138, 23, end);
        credit(g, "R A K S H A  ·  @itzrakshie", 1897, 22, 1);
        g.dispose();
        Renderer.bloom(px);
        return im;
    }

    static void credit(Graphics2D g, String text, int y, int size, double alpha) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SERIF, Font.ITALIC, size));
        g.setColor(new Color(231, 201, 120, (int) (255 * Math.max(0, Math.min(1, alpha)))));
        g.drawString(text, (Renderer.W - g.getFontMetrics().stringWidth(text)) / 2, y);
    }

    /** Scrolls through real excerpts of this project's source, with their true line numbers. */
    static void panel(Graphics2D g, double t) {
        int rows = 25, typed = (int) (t * 480) + 500;
        int last = 0, used = 0;
        while (last < excerpt.size() - 1 && used + code.get(excerpt.get(last)).length() < typed) used += code.get(excerpt.get(last++)).length();
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 17));
        for (int i = Math.max(0, last - rows + 1), y = 1318; i <= last; i++, y += 21) {
            int n = excerpt.get(i);
            String s = code.get(n);
            if (i == last) s = s.substring(0, Math.max(0, Math.min(s.length(), typed - used))) + "▌";
            if (s.length() > 93) s = s.substring(0, 93);
            g.setColor(new Color(95, 95, 110));
            g.drawString(String.format("%3d", lineNo.get(n)), 24, y);
            g.setColor(new Color(215, 215, 220));
            g.drawString(s, 80, y);
            for (Matcher m = TOKEN.matcher(s); m.find(); ) {
                g.setColor(new Color(m.group(1) != null ? 0x6A8759 : m.group(2) != null ? 0xE6C07B : m.group(3) != null ? 0xF07178 : 0x82AAFF));
                g.drawString(m.group(), 80 + g.getFontMetrics().stringWidth(s.substring(0, m.start())), y);
            }
        }
    }

    static void video() throws Exception {
        Process ff = new ProcessBuilder("ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "bgr24",
                "-s", "1080x1920", "-r", "" + FPS, "-i", "-", "-c:v", "libx264", "-crf", "18", "-pix_fmt", "yuv420p",
                "out/bouquet.mp4").inheritIO().redirectInput(ProcessBuilder.Redirect.PIPE).start();
        try (OutputStream out = ff.getOutputStream()) {
            byte[] raw = new byte[Renderer.W * Renderer.H * 3];
            for (int f = 0; f < FPS * SECONDS; f++) {
                int[] px = ((DataBufferInt) frame((double) f / FPS).getRaster().getDataBuffer()).getData();
                for (int i = 0; i < px.length; i++) {
                    raw[3 * i] = (byte) px[i]; raw[3 * i + 1] = (byte) (px[i] >> 8); raw[3 * i + 2] = (byte) (px[i] >> 16);
                }
                out.write(raw);
            }
        }
        if (ff.waitFor() != 0) throw new IOException("ffmpeg failed");
    }
}
