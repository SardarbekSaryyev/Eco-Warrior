package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import model.GameState;

final class Scenery {
    static final class Tree {
        final int x;
        final int y;
        final BufferedImage image;
        final int anchorX;
        final int anchorY;
        final double phase;

        Tree(int x, int y, BufferedImage image, int anchorX, int anchorY, double phase) {
            this.x = x;
            this.y = y;
            this.image = image;
            this.anchorX = anchorX;
            this.anchorY = anchorY;
            this.phase = phase;
        }
    }

    private static final int W = GameState.WIDTH;
    private static final int H = GameState.HEIGHT;

    private final BufferedImage ground = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
    private final BufferedImage vignette = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
    private final List<Tree> trees = new ArrayList<>();
    private final List<double[]> pathPoints = new ArrayList<>();
    private final List<double[]> treeSpots = new ArrayList<>();
    private final Random r = new Random(11);
    private Path2D pathShape;

    Scenery() {
        buildPath();
        chooseTrees();
        paintGround();
        makeTreeSprites();
        paintVignette();
    }

    BufferedImage getGround() {
        return ground;
    }

    BufferedImage getVignette() {
        return vignette;
    }

    List<Tree> getTrees() {
        return trees;
    }

    private static double[] bezier(double[] p0, double[] p1, double[] p2, double[] p3, double t) {
        double u = 1 - t;
        double x = u * u * u * p0[0] + 3 * u * u * t * p1[0] + 3 * u * t * t * p2[0] + t * t * t * p3[0];
        double y = u * u * u * p0[1] + 3 * u * u * t * p1[1] + 3 * u * t * t * p2[1] + t * t * t * p3[1];
        return new double[] {x, y};
    }

    private void buildPath() {
        double[] a0 = {-20, 585};
        double[] a1 = {220, 540};
        double[] a2 = {300, 330};
        double[] a3 = {520, 300};
        double[] b1 = {700, 270};
        double[] b2 = {780, 120};
        double[] b3 = {940, 60};
        for (int i = 0; i <= 120; i++) {
            pathPoints.add(bezier(a0, a1, a2, a3, i / 120.0));
        }
        for (int i = 1; i <= 120; i++) {
            pathPoints.add(bezier(a3, b1, b2, b3, i / 120.0));
        }
        pathShape = new Path2D.Double();
        pathShape.moveTo(a0[0], a0[1]);
        pathShape.curveTo(a1[0], a1[1], a2[0], a2[1], a3[0], a3[1]);
        pathShape.curveTo(b1[0], b1[1], b2[0], b2[1], b3[0], b3[1]);
    }

    private double pathDistance(double x, double y) {
        double best = Double.MAX_VALUE;
        for (double[] p : pathPoints) {
            best = Math.min(best, Math.hypot(p[0] - x, p[1] - y));
        }
        return best;
    }

    private boolean allowed(double x, double y, double cornerRadius) {
        if (Math.hypot(x, H - y) < cornerRadius || Math.hypot(W - x, H - y) < cornerRadius) {
            return false;
        }
        if (x < 275 && y < 175) {
            return false;
        }
        if (y < 50 && x > 290 && x < 610) {
            return false;
        }
        return !(x > W - 195 && y < 75);
    }

    private void chooseTrees() {
        int tries = 0;
        while (treeSpots.size() < 22 && tries < 800) {
            tries++;
            double x = 25 + r.nextInt(W - 50);
            double y = 50 + r.nextInt(H - 70);
            if (!allowed(x, y, 150) || pathDistance(x, y) < 48) {
                continue;
            }
            boolean near = false;
            for (double[] t : treeSpots) {
                if (Math.hypot(t[0] - x, t[1] - y) < 62) {
                    near = true;
                    break;
                }
            }
            if (near) {
                continue;
            }
            treeSpots.add(new double[] {x, y, 17 + r.nextInt(12), r.nextInt(100) < 45 ? 1 : 0});
        }
    }

    private void paintGround() {
        Graphics2D g = ground.createGraphics();
        Draw.hints(g);
        g.setPaint(new GradientPaint(0, 0, new Color(92, 176, 98), 0, H, new Color(54, 132, 72)));
        g.fillRect(0, 0, W, H);

        for (int i = 0; i < 18; i++) {
            double cx = r.nextInt(W);
            double cy = r.nextInt(H);
            double rad = 70 + r.nextInt(100);
            boolean light = r.nextBoolean();
            Color c = light ? new Color(130, 210, 116, 52) : new Color(28, 96, 58, 52);
            Color c0 = new Color(c.getRed(), c.getGreen(), c.getBlue(), 0);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) rad, new float[] {0f, 1f}, new Color[] {c, c0}));
            g.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2, rad * 2));
        }
        g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 5000; i++) {
            double x = r.nextInt(W);
            double y = r.nextInt(H);
            double len = 3 + r.nextDouble() * 5;
            double lean = (r.nextDouble() - 0.5) * 4;
            g.setColor(r.nextInt(100) < 55 ? new Color(36, 106, 58, 105) : new Color(138, 214, 124, 95));
            g.draw(new Line2D.Double(x, y, x + lean, y - len));
        }

        g.setStroke(new BasicStroke(56f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(60, 120, 70, 100));
        g.draw(pathShape);
        g.setStroke(new BasicStroke(46f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(150, 116, 78));
        g.draw(pathShape);
        g.setStroke(new BasicStroke(38f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(170, 136, 94));
        g.draw(pathShape);
        for (int i = 0; i < pathPoints.size(); i += 1) {
            double[] p = pathPoints.get(i);
            for (int k = 0; k < 3; k++) {
                double ox = (r.nextDouble() - 0.5) * 32;
                double oy = (r.nextDouble() - 0.5) * 32;
                double s = 1 + r.nextDouble() * 2.2;
                g.setColor(r.nextBoolean() ? new Color(118, 88, 58, 150) : new Color(205, 176, 134, 150));
                g.fill(new Ellipse2D.Double(p[0] + ox, p[1] + oy, s, s));
            }
        }

        g.setPaint(new RadialGradientPaint(new Point2D.Double(0, H), 290f, new float[] {0f, 0.6f, 1f},
                new Color[] {new Color(44, 30, 28, 225), new Color(54, 40, 32, 150), new Color(60, 46, 36, 0)}));
        g.fill(new Ellipse2D.Double(-290, H - 290, 580, 580));
        for (int i = 0; i < 160; i++) {
            double ang = r.nextDouble() * Math.PI / 2;
            double dist = r.nextDouble() * 250;
            double x = Math.cos(ang) * dist;
            double y = H - Math.sin(ang) * dist;
            g.setColor(new Color(24, 20, 20, 120));
            g.fill(new Ellipse2D.Double(x, y, 2 + r.nextDouble() * 3, 2 + r.nextDouble() * 3));
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Double(W, H), 270f, new float[] {0f, 1f},
                new Color[] {new Color(176, 244, 156, 120), new Color(176, 244, 156, 0)}));
        g.fill(new Ellipse2D.Double(W - 270, H - 270, 540, 540));

        Color[] petals = {new Color(255, 240, 120), new Color(255, 255, 255), new Color(255, 150, 190), new Color(190, 160, 255)};
        for (int i = 0; i < 70; i++) {
            double x = r.nextInt(W);
            double y = r.nextInt(H);
            if (!allowed(x, y, 120) || pathDistance(x, y) < 34) {
                continue;
            }
            Color c = petals[r.nextInt(petals.length)];
            for (int k = 0; k < 3; k++) {
                double fx = x + r.nextInt(14) - 7;
                double fy = y + r.nextInt(14) - 7;
                g.setColor(c);
                for (int a = 0; a < 5; a++) {
                    double ang = a * Math.PI * 2 / 5;
                    g.fill(new Ellipse2D.Double(fx + Math.cos(ang) * 2.6 - 1.7, fy + Math.sin(ang) * 2.6 - 1.7, 3.4, 3.4));
                }
                g.setColor(new Color(250, 190, 40));
                g.fill(new Ellipse2D.Double(fx - 1.4, fy - 1.4, 2.8, 2.8));
            }
        }

        for (int i = 0; i < 16; i++) {
            double x = r.nextInt(W);
            double y = r.nextInt(H);
            if (!allowed(x, y, 125) || pathDistance(x, y) < 40) {
                continue;
            }
            double w = 14 + r.nextInt(14);
            double h = 10 + r.nextInt(8);
            g.setColor(new Color(0, 0, 0, 60));
            g.fill(new Ellipse2D.Double(x - w / 2 + 3, y + h / 2 - 3, w, h * 0.5));
            g.setPaint(new GradientPaint((float) x, (float) (y - h / 2), new Color(160, 160, 166), (float) x, (float) (y + h / 2), new Color(96, 96, 104)));
            g.fill(new RoundRectangle2D.Double(x - w / 2, y - h / 2, w, h, h, h));
            g.setColor(new Color(220, 220, 226, 150));
            g.fill(new Ellipse2D.Double(x - w / 4, y - h / 3, w / 3, h / 4));
        }

        for (int i = 0; i < 26; i++) {
            double x = r.nextInt(W);
            double y = r.nextInt(H);
            if (!allowed(x, y, 125) || pathDistance(x, y) < 44) {
                continue;
            }
            g.setColor(new Color(0, 0, 0, 55));
            g.fill(new Ellipse2D.Double(x - 14, y + 6, 32, 10));
            double[][] blobs = {{-7, 0, 10}, {6, 1, 10}, {0, -6, 11}};
            Color[] cols = {new Color(34, 106, 56), new Color(46, 130, 68), new Color(60, 152, 82)};
            for (int k = 0; k < 3; k++) {
                g.setColor(cols[k]);
                g.fill(new Ellipse2D.Double(x + blobs[k][0] - blobs[k][2], y + blobs[k][1] - blobs[k][2], blobs[k][2] * 2, blobs[k][2] * 2));
            }
            g.setColor(new Color(130, 206, 120, 130));
            g.fill(new Ellipse2D.Double(x - 8, y - 11, 7, 5));
        }

        for (double[] t : treeSpots) {
            g.setColor(new Color(0, 0, 0, 62));
            g.fill(new Ellipse2D.Double(t[0] - t[2] * 1.0 + t[2] * 0.4, t[1] - t[2] * 0.25, t[2] * 2.2, t[2] * 0.8));
        }

        int[][] dead = {{150, 470}, {90, 380}, {245, 470}, {60, 300}, {190, 390}};
        for (int[] d : dead) {
            g.setColor(new Color(0, 0, 0, 55));
            g.fill(new Ellipse2D.Double(d[0] - 14, d[1] - 2, 34, 9));
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(62, 46, 38));
            g.draw(new Line2D.Double(d[0], d[1], d[0] + 2, d[1] - 40));
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(d[0] + 1, d[1] - 26, d[0] - 14, d[1] - 40));
            g.draw(new Line2D.Double(d[0] + 2, d[1] - 34, d[0] + 15, d[1] - 48));
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(d[0] - 10, d[1] - 36, d[0] - 17, d[1] - 34));
        }
        g.dispose();
    }

    private void makeTreeSprites() {
        for (double[] t : treeSpots) {
            int radius = (int) t[2];
            BufferedImage img;
            int ax;
            int ay;
            if (t[3] > 0) {
                int cw = (int) (radius * 3.4);
                int ch = (int) (radius * 5.8);
                img = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
                ax = cw / 2;
                ay = ch - (int) (radius * 0.5);
                paintPine(img, radius, ax, ay);
            } else {
                int cw = radius * 4;
                int ch = (int) (radius * 5.2);
                img = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
                ax = cw / 2;
                ay = ch - (int) (radius * 0.6);
                paintRound(img, radius, ax, ay);
            }
            trees.add(new Tree((int) t[0], (int) t[1], img, ax, ay, r.nextDouble() * 6.28));
        }
        trees.sort((a, b) -> Integer.compare(a.y, b.y));
    }

    private void paintRound(BufferedImage img, int rad, int cx, int baseY) {
        Graphics2D g = img.createGraphics();
        Draw.hints(g);
        g.setPaint(new GradientPaint(cx - rad * 0.2f, 0, new Color(112, 80, 52), cx + rad * 0.2f, 0, new Color(68, 46, 32)));
        g.fill(new RoundRectangle2D.Double(cx - rad * 0.2, baseY - rad * 1.8, rad * 0.4, rad * 1.8, 4, 4));
        double[][] c = {{0, -2.9, 1.25}, {-0.85, -2.4, 1.0}, {0.85, -2.35, 0.95}, {0, -3.7, 0.9}};
        for (double[] k : c) {
            g.setColor(new Color(26, 92, 50));
            g.fill(new Ellipse2D.Double(cx + k[0] * rad - k[2] * rad, baseY + k[1] * rad - k[2] * rad, k[2] * rad * 2, k[2] * rad * 2));
        }
        for (double[] k : c) {
            double rr = k[2] * 0.82 * rad;
            g.setColor(new Color(44, 128, 66));
            g.fill(new Ellipse2D.Double(cx + k[0] * rad - 0.12 * rad - rr, baseY + k[1] * rad - 0.15 * rad - rr, rr * 2, rr * 2));
        }
        for (double[] k : c) {
            double rr = k[2] * 0.5 * rad;
            g.setColor(new Color(84, 172, 96, 200));
            g.fill(new Ellipse2D.Double(cx + k[0] * rad - 0.25 * rad - rr, baseY + k[1] * rad - 0.3 * rad - rr, rr * 2, rr * 2));
        }
        Random lr = new Random(rad * 31L + cx);
        for (int i = 0; i < 40; i++) {
            double ang = lr.nextDouble() * Math.PI * 2;
            double dist = lr.nextDouble() * rad * 1.5;
            double x = cx + Math.cos(ang) * dist;
            double y = baseY - rad * 2.9 + Math.sin(ang) * dist * 0.9;
            g.setColor(lr.nextBoolean() ? new Color(120, 200, 110, 150) : new Color(20, 80, 44, 140));
            g.fill(new Ellipse2D.Double(x, y, 3, 2.4));
        }
        g.dispose();
    }

    private void paintPine(BufferedImage img, int rad, int cx, int baseY) {
        Graphics2D g = img.createGraphics();
        Draw.hints(g);
        g.setColor(new Color(82, 58, 40));
        g.fill(new RoundRectangle2D.Double(cx - rad * 0.16, baseY - rad * 1.0, rad * 0.32, rad * 1.0, 3, 3));
        Color[] cols = {new Color(20, 80, 50), new Color(28, 100, 62), new Color(38, 122, 74), new Color(52, 144, 88)};
        for (int i = 0; i < 4; i++) {
            double tierY = baseY - rad * (0.8 + i * 0.95);
            double width = rad * (1.45 - i * 0.27);
            double height = rad * 1.55;
            Path2D tri = new Path2D.Double();
            tri.moveTo(cx - width, tierY);
            tri.lineTo(cx + width, tierY);
            tri.lineTo(cx, tierY - height);
            tri.closePath();
            g.setColor(cols[i]);
            g.fill(tri);
            Path2D hi = new Path2D.Double();
            hi.moveTo(cx - width, tierY);
            hi.lineTo(cx, tierY - height);
            hi.lineTo(cx - width * 0.1, tierY);
            hi.closePath();
            g.setColor(new Color(130, 210, 130, 90));
            g.fill(hi);
        }
        g.dispose();
    }

    private void paintVignette() {
        Graphics2D g = vignette.createGraphics();
        double rad = Math.hypot(W, H) / 2 * 0.95;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(W / 2.0, H / 2.0), (float) rad, new float[] {0f, 0.6f, 1f},
                new Color[] {new Color(0, 0, 0, 0), new Color(0, 0, 0, 0), new Color(0, 0, 0, 150)}));
        g.setComposite(AlphaComposite.Src);
        g.fillRect(0, 0, W, H);
        g.dispose();
    }
}
