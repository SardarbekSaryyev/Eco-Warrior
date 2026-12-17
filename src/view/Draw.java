package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

final class Draw {
    private Draw() {
    }

    static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static float clamp(double v) {
        return (float) Math.max(0, Math.min(1, v));
    }

    static int alpha(double v) {
        return (int) Math.max(0, Math.min(255, v));
    }

    static Color lighter(Color c) {
        return new Color(Math.min(255, c.getRed() + 55), Math.min(255, c.getGreen() + 55), Math.min(255, c.getBlue() + 55), c.getAlpha());
    }

    static Color darker(Color c) {
        return new Color(Math.max(0, c.getRed() - 50), Math.max(0, c.getGreen() - 50), Math.max(0, c.getBlue() - 50), c.getAlpha());
    }

    static void outlinedText(Graphics2D g, String text, double cx, double baseY, Font font, Color fill,
                             Color outline, double alpha, double scale) {
        Graphics2D gg = (Graphics2D) g.create();
        GlyphVector gv = font.createGlyphVector(gg.getFontRenderContext(), text);
        Rectangle2D b = gv.getVisualBounds();
        gg.translate(cx, baseY);
        gg.scale(scale, scale);
        gg.translate(-b.getWidth() / 2 - b.getX(), 0);
        Shape shape = gv.getOutline();
        gg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, clamp(alpha)));
        gg.setColor(outline);
        gg.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gg.draw(shape);
        gg.setColor(fill);
        gg.fill(shape);
        gg.dispose();
    }

    static void shadowText(Graphics2D g, String text, int x, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(text, x + 1, y + 1);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    static void centeredShadowText(Graphics2D g, String text, int cx, int y, Font font, Color color) {
        g.setFont(font);
        int w = g.getFontMetrics().stringWidth(text);
        shadowText(g, text, cx - w / 2, y, font, color);
    }

    static void bar(Graphics2D g, double x, double y, double w, double h, double ratio, Color fill) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fill(new RoundRectangle2D.Double(x - 1.5, y - 1.5, w + 3, h + 3, h + 3, h + 3));
        double fw = w * Math.max(0, Math.min(1, ratio));
        if (fw > 0.5) {
            g.setPaint(new GradientPaint(0, (float) y, lighter(fill), 0, (float) (y + h), fill));
            g.fill(new RoundRectangle2D.Double(x, y, fw, h, h, h));
        }
    }

    static void heart(Graphics2D g, double x, double y, double s, boolean full) {
        Color body = full ? new Color(235, 56, 78) : new Color(80, 84, 90);
        Color edge = full ? new Color(120, 14, 30) : new Color(30, 32, 36);
        for (int pass = 0; pass < 2; pass++) {
            double k = pass == 0 ? 1.22 : 1.0;
            g.setColor(pass == 0 ? edge : body);
            double r = s * 0.58 * k;
            g.fill(new Ellipse2D.Double(x - s * 0.52 - r, y - r, r * 2, r * 2));
            g.fill(new Ellipse2D.Double(x + s * 0.52 - r, y - r, r * 2, r * 2));
            Path2D tri = new Path2D.Double();
            tri.moveTo(x - s * 1.08 * k, y + s * 0.12);
            tri.lineTo(x + s * 1.08 * k, y + s * 0.12);
            tri.lineTo(x, y + s * 1.2 * k);
            tri.closePath();
            g.fill(tri);
        }
        if (full) {
            g.setColor(new Color(255, 190, 200, 200));
            g.fill(new Ellipse2D.Double(x - s * 0.9, y - s * 0.4, s * 0.45, s * 0.35));
        }
    }

    static void glassPanel(Graphics2D g, double x, double y, double w, double h) {
        RoundRectangle2D r = new RoundRectangle2D.Double(x, y, w, h, 18, 18);
        g.setPaint(new GradientPaint(0, (float) y, new Color(16, 44, 33, 205), 0, (float) (y + h), new Color(8, 24, 18, 205)));
        g.fill(r);
        g.setColor(new Color(255, 255, 255, 60));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(r);
        g.setColor(new Color(255, 255, 255, 32));
        g.draw(new Line2D.Double(x + 12, y + 2.5, x + w - 12, y + 2.5));
    }
}
