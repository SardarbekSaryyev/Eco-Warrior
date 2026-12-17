package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

class FancyButton extends JButton {
    private final Color top;
    private final Color bottom;
    private boolean hover;

    FancyButton(String text, Color top, Color bottom) {
        super(text);
        this.top = top;
        this.bottom = bottom;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 40));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Draw.hints(g);
        int w = getWidth();
        int h = getHeight();
        boolean pressed = getModel().isArmed();
        Color c1 = pressed ? Draw.darker(top) : hover ? Draw.lighter(top) : top;
        Color c2 = pressed ? Draw.darker(bottom) : hover ? Draw.lighter(bottom) : bottom;
        int dy = pressed ? 2 : 0;
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new RoundRectangle2D.Double(1, 4, w - 2, h - 4, 18, 18));
        RoundRectangle2D body = new RoundRectangle2D.Double(1, 1 + dy, w - 2, h - 5, 18, 18);
        g.setPaint(new GradientPaint(0, 0, c1, 0, h, c2));
        g.fill(body);
        g.setColor(new Color(255, 255, 255, 110));
        g.draw(body);
        g.setColor(new Color(255, 255, 255, 55));
        g.fill(new RoundRectangle2D.Double(5, 3 + dy, w - 10, (h - 5) / 2.0 - 2, 12, 12));
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - 4 - fm.getHeight()) / 2 + fm.getAscent() + dy;
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(getText(), tx + 1, ty + 1);
        g.setColor(getForeground());
        g.drawString(getText(), tx, ty);
        g.dispose();
    }
}
