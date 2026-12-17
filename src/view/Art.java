package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import model.Bullet;
import model.Bunker;
import model.Destroyer;
import model.EcoWarrior;
import model.Fire;
import model.GameState;

final class Art {
    private static final Color SKIN = new Color(244, 205, 165);

    private Art() {
    }

    private static void fill(Graphics2D g, Shape s, Color c) {
        g.setColor(c);
        g.fill(s);
    }

    private static RoundRectangle2D rr(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r, r);
    }

    private static Ellipse2D oval(double x, double y, double w, double h) {
        return new Ellipse2D.Double(x, y, w, h);
    }

    static void warrior(Graphics2D g, EcoWarrior w, double scale) {
        warrior(g, w.getX(), w.getY(), w.getFacing(), scale, w.isMoving(), w.getAnimPhase(), w.getAge(),
                w.getShootAnim(), w.getHitFlash());
    }

    static void warrior(Graphics2D g0, double x, double y, int facing, double scale, boolean moving,
                        double phase, int age, int shoot, int flash) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        g.scale(scale * facing, scale);
        double step = Math.sin(phase * 0.32);
        double bob = moving ? -Math.abs(step) * 2.2 : Math.sin(age * 0.07) * 0.9;
        double recoil = shoot * 0.35;
        double leg = moving ? step * 4 : 0;
        g.translate(0, bob);

        fill(g, rr(-14, -7, 8, 15, 4), new Color(56, 134, 196));
        fill(g, rr(-13, -6, 3, 12, 2), new Color(140, 208, 248));
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(36, 92, 132));
        Path2D hose = new Path2D.Double();
        hose.moveTo(-8, -2);
        hose.quadTo(0, 9, 9 - recoil, -3);
        g.draw(hose);

        fill(g, rr(-6 + leg, 7, 5, 9, 2), new Color(40, 92, 62));
        fill(g, rr(1 - leg, 7, 5, 9, 2), new Color(40, 92, 62));
        fill(g, rr(-6.5 + leg, 13, 6.5, 4, 2), new Color(52, 40, 34));
        fill(g, rr(0.5 - leg, 13, 6.5, 4, 2), new Color(52, 40, 34));

        fill(g, rr(-8, -7, 16, 16, 6), new Color(66, 162, 94));
        fill(g, new Rectangle2D.Double(-8, 4, 16, 3), new Color(38, 108, 62));
        fill(g, new Rectangle2D.Double(-1, 4, 3, 3), new Color(255, 240, 150));
        fill(g, oval(-2.5, -4, 5, 7.5), new Color(222, 246, 204));
        g.setColor(new Color(60, 140, 80));
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Line2D.Double(0, -3.2, 0, 2.5));

        fill(g, oval(-7, -20, 14, 14), SKIN);
        fill(g, new Arc2D.Double(-8, -22, 16, 15, 0, 180, Arc2D.CHORD), new Color(40, 120, 205));
        fill(g, rr(-1, -14.8, 10, 2.4, 2), new Color(30, 96, 170));
        fill(g, oval(-4.5, -20.5, 5, 3), new Color(160, 212, 252));
        fill(g, oval(-1.2, -19.2, 4, 2.4), new Color(80, 190, 110));
        fill(g, oval(2.2, -13.2, 2.4, 3), new Color(30, 30, 40));
        g.setColor(new Color(150, 80, 70));
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(0.8, -12.6, 5.4, 4, 200, 140, Arc2D.OPEN));

        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(SKIN);
        g.draw(new Line2D.Double(4, -2, 12 - recoil, -3));
        fill(g, rr(9 - recoil, -6.4, 10, 5.2, 2), new Color(236, 238, 244));
        fill(g, new Rectangle2D.Double(18.6 - recoil, -5.4, 3, 3.2), new Color(50, 170, 230));
        fill(g, rr(11 - recoil, -2, 3, 4, 1), new Color(180, 184, 196));
        if (shoot > 5) {
            double k = (shoot - 5) / 5.0;
            fill(g, oval(21 - recoil, -6.5 - k * 2, 7 * k + 2, 7 * k + 2), new Color(150, 220, 255, 190));
            fill(g, oval(22.5 - recoil, -5, 3.5 * k + 1, 3.5 * k + 1), new Color(255, 255, 255, 230));
        }
        if (flash > 0) {
            fill(g, oval(-15, -23, 30, 42), new Color(255, 255, 255, Draw.alpha(flash * 38)));
        }
        g.dispose();
    }

    static void destroyer(Graphics2D g, Destroyer d, double scale) {
        destroyer(g, d.getX(), d.getY(), d.getFacing(), scale, d.getKind(), d.isMoving(), d.getAnimPhase(),
                d.getAge(), d.getHitFlash());
    }

    static void destroyer(Graphics2D g0, double x, double y, int facing, double scale, int kind,
                          boolean moving, double phase, int age, int flash) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        g.scale(scale * facing, scale);
        double rate = kind == Destroyer.RUNNER ? 0.45 : kind == Destroyer.BRUTE ? 0.22 : 0.32;
        double step = Math.sin(phase * rate);
        double bob = moving ? -Math.abs(step) * (kind == Destroyer.BRUTE ? 3 : 2.2) : Math.sin(age * 0.07) * 0.9;
        double leg = moving ? step * (kind == Destroyer.RUNNER ? 5.5 : 4) : 0;
        g.translate(0, bob);
        if (kind == Destroyer.RUNNER) {
            runner(g, leg, age);
        } else if (kind == Destroyer.BRUTE) {
            brute(g, leg, age);
        } else {
            normal(g, leg, age);
        }
        if (flash > 0) {
            fill(g, oval(-15, -26, 30, 44), new Color(255, 255, 255, Draw.alpha(flash * 24)));
        }
        g.dispose();
    }

    private static void normal(Graphics2D g, double leg, int age) {
        fill(g, rr(-14, -7, 8, 15, 4), new Color(150, 34, 34));
        fill(g, new Rectangle2D.Double(-13, -2, 6, 2), new Color(240, 200, 60));
        fill(g, rr(-6 + leg, 7, 5, 9, 2), new Color(72, 46, 40));
        fill(g, rr(1 - leg, 7, 5, 9, 2), new Color(72, 46, 40));
        fill(g, rr(-6.5 + leg, 13, 6.5, 4, 2), new Color(30, 28, 30));
        fill(g, rr(0.5 - leg, 13, 6.5, 4, 2), new Color(30, 28, 30));
        fill(g, rr(-8, -7, 16, 16, 6), new Color(206, 72, 44));
        fill(g, new Rectangle2D.Double(-8, 0, 16, 2), new Color(60, 28, 28));
        fill(g, new Rectangle2D.Double(-8, 5, 16, 2), new Color(60, 28, 28));
        fill(g, oval(-7, -20, 14, 14), new Color(212, 182, 152));
        fill(g, new Arc2D.Double(-8, -22, 16, 15, 0, 180, Arc2D.CHORD), new Color(120, 28, 28));
        fill(g, rr(-1, -14.8, 10, 2.4, 2), new Color(90, 20, 20));
        fill(g, rr(0.5, -14, 9, 6.5, 3), new Color(58, 64, 70));
        fill(g, oval(6, -12.4, 5, 5), new Color(96, 104, 110));
        fill(g, oval(7.3, -11.1, 2.4, 2.4), new Color(30, 32, 36));
        fill(g, oval(2.4, -16.4, 3.2, 2.6), new Color(255, 70, 50));
        g.setColor(new Color(40, 20, 20));
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(1, -18.4, 6, -16.6));
        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(212, 182, 152));
        g.draw(new Line2D.Double(4, -2, 12, -3));
        fill(g, rr(10, -5.6, 9, 4, 2), new Color(86, 62, 42));
        fill(g, rr(18, -6.4, 3, 5, 1), new Color(40, 40, 44));
        double fl = Math.sin(age * 0.5);
        fill(g, oval(19.5, -13.5 - fl, 6, 9 + fl * 1.5), new Color(255, 120, 20, 230));
        fill(g, oval(20.8, -11.5, 3.4, 5.5), new Color(255, 224, 110, 245));
    }

    private static void runner(Graphics2D g, double leg, int age) {
        g.rotate(Math.toRadians(9));
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            g.setColor(new Color(225, 205, 255, Draw.alpha(100 + 70 * Math.sin(age * 0.6 + i))));
            g.draw(new Line2D.Double(-17 - i * 3, -6 + i * 6, -27 - i * 4, -6 + i * 6));
        }
        fill(g, rr(-5 + leg, 7, 4.5, 9, 2), new Color(60, 40, 92));
        fill(g, rr(0.5 - leg, 7, 4.5, 9, 2), new Color(60, 40, 92));
        fill(g, rr(-5.5 + leg, 13, 6, 4, 2), new Color(238, 238, 244));
        fill(g, rr(0 - leg, 13, 6, 4, 2), new Color(238, 238, 244));
        fill(g, rr(-6.5, -7, 13, 16, 6), new Color(112, 64, 170));
        fill(g, rr(-6.5, 3, 13, 2.2, 1), new Color(70, 36, 112));
        Path2D point = new Path2D.Double();
        point.moveTo(-7, -17);
        point.lineTo(-14, -23);
        point.lineTo(-5, -21);
        point.closePath();
        fill(g, point, new Color(70, 36, 110));
        fill(g, oval(-7, -20, 14, 14), new Color(70, 36, 110));
        fill(g, oval(-3.5, -17.2, 9.5, 9.5), new Color(28, 20, 40));
        fill(g, oval(0.8, -14.8, 2.8, 2.4), new Color(255, 236, 90));
        fill(g, oval(4.2, -15, 2.8, 2.4), new Color(255, 236, 90));
        g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(70, 36, 110));
        g.draw(new Line2D.Double(3, -2, 11, -5));
        fill(g, rr(10, -7.4, 5.5, 3, 1.5), new Color(200, 200, 208));
        double fl = Math.sin(age * 0.55);
        fill(g, oval(12.4, -13.2 - fl, 4, 7 + fl), new Color(255, 130, 24, 235));
        fill(g, oval(13.2, -11.4, 2.2, 3.8), new Color(255, 228, 110, 245));
    }

    private static void brute(Graphics2D g, double leg, int age) {
        fill(g, rr(-17, -8, 10, 18, 4), new Color(78, 30, 30));
        fill(g, new Rectangle2D.Double(-16, -2, 8, 2), new Color(235, 190, 50));
        fill(g, rr(-8 + leg, 7, 7, 10, 2), new Color(54, 58, 66));
        fill(g, rr(1 - leg, 7, 7, 10, 2), new Color(54, 58, 66));
        fill(g, rr(-8.5 + leg, 14, 8.5, 4, 2), new Color(28, 28, 32));
        fill(g, rr(0.5 - leg, 14, 8.5, 4, 2), new Color(28, 28, 32));
        fill(g, rr(-11, -8, 22, 18, 7), new Color(88, 94, 106));
        fill(g, rr(-9, -6, 18, 6, 3), new Color(122, 130, 144));
        fill(g, new Rectangle2D.Double(-11, 5, 22, 3), new Color(50, 40, 34));
        fill(g, oval(-15, -10, 9, 8), new Color(68, 74, 86));
        fill(g, oval(6, -10, 9, 8), new Color(68, 74, 86));
        Path2D spikes = new Path2D.Double();
        spikes.moveTo(-14, -8);
        spikes.lineTo(-11, -16);
        spikes.lineTo(-8.5, -9);
        spikes.moveTo(8, -9);
        spikes.lineTo(11, -16);
        spikes.lineTo(14, -8);
        fill(g, spikes, new Color(176, 182, 192));
        fill(g, new Arc2D.Double(-7.5, -24, 15, 14, 0, 180, Arc2D.CHORD), new Color(60, 64, 74));
        fill(g, oval(-6.5, -21, 13, 11), new Color(60, 64, 74));
        fill(g, rr(-6, -18, 13.5, 4.4, 2), new Color(26, 26, 32));
        fill(g, oval(1.4, -17.4, 3.2, 2.4), new Color(255, 154, 30));
        fill(g, oval(5.4, -17.4, 3.2, 2.4), new Color(255, 154, 30));
        Path2D horns = new Path2D.Double();
        horns.moveTo(-6, -22);
        horns.lineTo(-10, -30);
        horns.lineTo(-3, -24);
        horns.moveTo(6, -22);
        horns.lineTo(10, -30);
        horns.lineTo(3, -24);
        fill(g, horns, new Color(228, 226, 214));
        double shake = Math.sin(age * 2.2) * 0.45;
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(88, 94, 106));
        g.draw(new Line2D.Double(6, -2, 12, -3 + shake));
        g.translate(0, shake);
        fill(g, rr(9, -7, 8, 9, 2), new Color(212, 96, 30));
        fill(g, rr(10.5, -4.5, 3, 2, 1), new Color(40, 30, 28));
        fill(g, rr(16, -5.6, 14, 4.2, 2), new Color(172, 178, 188));
        double offset = (age * 0.9) % 3;
        g.setColor(new Color(36, 36, 40));
        for (double tx = 14 + offset; tx < 29; tx += 3) {
            if (tx >= 16) {
                g.fill(new Rectangle2D.Double(tx, -6.6, 1.4, 1.3));
                g.fill(new Rectangle2D.Double(tx, -0.9, 1.4, 1.3));
            }
        }
        g.translate(0, -shake);
    }

    static void fire(Graphics2D g0, Fire f, double time) {
        Graphics2D g = (Graphics2D) g0.create();
        double ratio = f.isAlive() ? f.getHp() / (double) f.getMaxHp() : Math.max(0, 1 - f.getDeathProgress());
        double s = (0.6 + 0.4 * ratio) * f.getSize() / 28.0;
        double seed = f.getSeed();
        g.translate(f.getX(), f.getY());
        double gr = 46 * s;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(0, -6 * s), (float) gr, new float[] {0f, 0.5f, 1f},
                new Color[] {new Color(255, 170, 40, 120), new Color(255, 100, 0, 45), new Color(255, 80, 0, 0)}));
        g.fill(oval(-gr, -6 * s - gr, gr * 2, gr * 2));
        double base = 10 * s;
        double sway = 2.2 * Math.sin(time * 6 + seed) * s;
        flame(g, 0, base, 12 * s, (31 + 4 * Math.sin(time * 9 + seed)) * s, sway, new Color(235, 66, 10, 235));
        flame(g, -7 * s, base, 7.5 * s, (21 + 3 * Math.sin(time * 11 + seed * 2)) * s, -sway * 0.6, new Color(245, 100, 14, 230));
        flame(g, 7 * s, base, 7.5 * s, (23 + 3 * Math.sin(time * 10 + seed * 3)) * s, sway * 0.7, new Color(245, 100, 14, 230));
        flame(g, 0, base, 8 * s, (22 + 3 * Math.sin(time * 10 + seed * 3)) * s, sway * 0.8, new Color(255, 160, 25, 240));
        flame(g, 0, base, 4.6 * s, (13 + 2 * Math.sin(time * 13 + seed)) * s, 0, new Color(255, 232, 120, 250));
        for (int i = 0; i < 3; i++) {
            double p = (time * 0.9 + seed * 0.37 + i / 3.0) % 1.0;
            double ex = Math.sin(seed + i * 2.1 + time) * 8 * s;
            double ey = (8 - p * 36) * s;
            g.setColor(new Color(255, 200, 80, Draw.alpha(230 * (1 - p))));
            g.fill(oval(ex - 1.2, ey - 1.2, 2.4, 2.4));
        }
        g.dispose();
    }

    private static void flame(Graphics2D g, double cx, double base, double w, double h, double sway, Color c) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, base);
        p.curveTo(cx - w, base - h * 0.15, cx - w * 0.85, base - h * 0.65, cx + sway, base - h);
        p.curveTo(cx + w * 0.85, base - h * 0.65, cx + w, base - h * 0.15, cx, base);
        p.closePath();
        fill(g, p, c);
    }

    static void bullet(Graphics2D g0, Bullet b) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(b.getX(), b.getY());
        g.setPaint(new RadialGradientPaint(new Point2D.Double(0, 0), 11f, new float[] {0f, 1f},
                new Color[] {new Color(150, 220, 255, 170), new Color(150, 220, 255, 0)}));
        g.fill(oval(-11, -11, 22, 22));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(-1.2, -1.4), 5.5f, new float[] {0f, 1f},
                new Color[] {new Color(220, 246, 255), new Color(56, 146, 228)}));
        g.fill(oval(-4.4, -4.4, 8.8, 8.8));
        fill(g, oval(-2.6, -3, 2.2, 2), new Color(255, 255, 255, 230));
        g.dispose();
    }

    static void ecoBunker(Graphics2D g0, Bunker b, double time) {
        Graphics2D g = (Graphics2D) g0.create();
        double w = GameState.WIDTH;
        double h = GameState.HEIGHT;
        double r = GameState.BUNKER_RADIUS;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(w, h), (float) r, new float[] {0f, 0.5f, 0.85f, 1f},
                new Color[] {new Color(192, 242, 176), new Color(120, 196, 126), new Color(74, 152, 98), new Color(42, 112, 72)}));
        g.fill(new Arc2D.Double(w - r, h - r, 2 * r, 2 * r, 90, 90, Arc2D.PIE));
        g.setStroke(new BasicStroke(5f));
        g.setColor(new Color(33, 92, 58));
        g.draw(new Arc2D.Double(w - r, h - r, 2 * r, 2 * r, 90, 90, Arc2D.OPEN));
        double r2 = r * 0.62;
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(236, 255, 230, 150));
        g.draw(new Arc2D.Double(w - r2, h - r2, 2 * r2, 2 * r2, 90, 90, Arc2D.OPEN));
        g.setColor(new Color(30, 90, 55, 120));
        for (int a : new int[] {102, 122, 142, 162}) {
            double rad = Math.toRadians(a);
            g.draw(new Line2D.Double(w + Math.cos(rad) * r2, h - Math.sin(rad) * r2, w + Math.cos(rad) * r, h - Math.sin(rad) * r));
        }
        for (int a : new int[] {108, 135, 162}) {
            double rad = Math.toRadians(a);
            double wx = w + Math.cos(rad) * r * 0.8;
            double wy = h - Math.sin(rad) * r * 0.8;
            double glow = 170 + 60 * Math.sin(time * 2 + a);
            g.setColor(new Color(170, 240, 255, 50));
            g.fill(oval(wx - 9, wy - 9, 18, 18));
            g.setColor(new Color(170, 240, 255, Draw.alpha(glow)));
            g.fill(oval(wx - 4.5, wy - 4.5, 9, 9));
            g.setColor(new Color(30, 90, 55));
            g.setStroke(new BasicStroke(1.4f));
            g.draw(oval(wx - 4.5, wy - 4.5, 9, 9));
        }
        Graphics2D leaf = (Graphics2D) g.create();
        leaf.translate(w - 42, h - 42);
        leaf.rotate(Math.toRadians(-45));
        fill(leaf, oval(-11, -5.5, 22, 11), new Color(34, 106, 58));
        leaf.setColor(new Color(220, 250, 215, 200));
        leaf.setStroke(new BasicStroke(1.3f));
        leaf.draw(new Line2D.Double(-11, 0, 11, 0));
        leaf.dispose();
        int hp = b.getHp();
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(20, 40, 30, 210));
        if (hp <= 3) {
            Path2D crack = new Path2D.Double();
            crack.moveTo(w - r * 0.9, h - 6);
            crack.lineTo(w - r * 0.78, h - 24);
            crack.lineTo(w - r * 0.84, h - 38);
            crack.lineTo(w - r * 0.68, h - 56);
            crack.lineTo(w - r * 0.72, h - 72);
            g.draw(crack);
        }
        if (hp <= 2) {
            Path2D crack = new Path2D.Double();
            crack.moveTo(w - 30, h - r * 0.9);
            crack.lineTo(w - 40, h - r * 0.74);
            crack.lineTo(w - 34, h - r * 0.62);
            crack.lineTo(w - 50, h - r * 0.5);
            g.draw(crack);
            double spark = Math.sin(time * 14);
            if (spark > 0.6) {
                g.setColor(new Color(255, 230, 120, 230));
                g.fill(oval(w - r * 0.72 - 2, h - 72 - 2, 5, 5));
            }
        }
        if (hp <= 1) {
            g.setColor(new Color(255, 60, 40, Draw.alpha(40 + 32 * Math.sin(time * 8))));
            g.fill(new Arc2D.Double(w - r, h - r, 2 * r, 2 * r, 90, 90, Arc2D.PIE));
        }
        g.dispose();
    }

    static void destroyerBunker(Graphics2D g0, Bunker b, double time) {
        Graphics2D g = (Graphics2D) g0.create();
        double h = GameState.HEIGHT;
        double r = GameState.BUNKER_RADIUS;
        for (int a = 5; a <= 85; a += 10) {
            double rad = Math.toRadians(a);
            double rad1 = Math.toRadians(a - 3.5);
            double rad2 = Math.toRadians(a + 3.5);
            Path2D spike = new Path2D.Double();
            spike.moveTo(Math.cos(rad1) * r * 0.97, h - Math.sin(rad1) * r * 0.97);
            spike.lineTo(Math.cos(rad) * r * 1.16, h - Math.sin(rad) * r * 1.16);
            spike.lineTo(Math.cos(rad2) * r * 0.97, h - Math.sin(rad2) * r * 0.97);
            spike.closePath();
            fill(g, spike, new Color(34, 26, 28));
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Double(0, h), (float) r, new float[] {0f, 0.5f, 0.85f, 1f},
                new Color[] {new Color(124, 62, 56), new Color(74, 46, 46), new Color(46, 34, 36), new Color(26, 20, 22)}));
        g.fill(new Arc2D.Double(-r, h - r, 2 * r, 2 * r, 0, 90, Arc2D.PIE));
        double pulse = 0.55 + 0.45 * Math.sin(time * 3);
        double core = r * 0.55;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(0, h), (float) core, new float[] {0f, 1f},
                new Color[] {new Color(255, 90, 36, Draw.alpha(210 * pulse)), new Color(255, 50, 0, 0)}));
        g.fill(oval(-core, h - core, core * 2, core * 2));
        g.setStroke(new BasicStroke(4f));
        g.setColor(new Color(14, 10, 12));
        g.draw(new Arc2D.Double(-r, h - r, 2 * r, 2 * r, 0, 90, Arc2D.OPEN));
        double r2 = r * 0.6;
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(255, 96, 44, 150));
        g.draw(new Arc2D.Double(-r2, h - r2, 2 * r2, 2 * r2, 0, 90, Arc2D.OPEN));
        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(255, 100, 56, 230));
        g.draw(new Line2D.Double(22, h - 38, 38, h - 22));
        g.draw(new Line2D.Double(22, h - 22, 38, h - 38));
        fill(g, rr(41, h - 88, 15, 24, 3), new Color(52, 42, 44));
        fill(g, rr(39, h - 92, 19, 6, 2), new Color(34, 28, 30));
        for (int i = 0; i < 5; i++) {
            double p = (time * 0.35 + i * 0.2) % 1.0;
            double cx = 48 + Math.sin(time + i) * 6 + p * 20;
            double cy = h - 96 - p * 74;
            double rad = 5 + p * 13;
            g.setColor(new Color(64, 62, 68, Draw.alpha(120 * (1 - p))));
            g.fill(oval(cx - rad, cy - rad, rad * 2, rad * 2));
        }
        g.dispose();
    }
}
