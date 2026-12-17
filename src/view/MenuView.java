package view;

import contract.MenuContract;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Achievement;
import model.Destroyer;
import model.EcoWarrior;
import model.GameState;
import sound.SoundManager;

public class MenuView extends JPanel implements MenuContract.View {
    private MenuContract.Presenter presenter;
    private Consumer<String> onPlay;
    private final Scenery scenery = new Scenery();
    private final Sprites sprites = new Sprites();
    private final EcoWarrior hero = new EcoWarrior(0, 0, 0, 0);
    private final Destroyer villain = new Destroyer(0, 0, 100, Destroyer.NORMAL, 0);
    private final double[][] fireflies = new double[34][5];
    private final double[][] leaves = new double[14][6];
    private final Random random = new Random();
    private final JTextField usernameField = new JTextField(14);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Username", "Achievement", "Destroyer", "Fire"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? String.class : Integer.class;
        }
    };
    private double clock;
    private String toastText = "";
    private int toastLife;

    public MenuView(SoundManager sound) {
        setLayout(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 22, 14, 22));
        setPreferredSize(new Dimension(GameViewSize.WIDTH, GameViewSize.HEIGHT));
        for (double[] f : fireflies) {
            f[0] = random.nextDouble() * GameState.WIDTH;
            f[1] = random.nextDouble() * GameState.HEIGHT;
            f[2] = (random.nextDouble() - 0.5) * 0.5;
            f[3] = (random.nextDouble() - 0.5) * 0.4;
            f[4] = random.nextDouble() * 6.28;
        }
        for (double[] l : leaves) {
            resetLeaf(l, true);
        }

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(132, 204, 146));
        table.setSelectionForeground(new Color(10, 40, 20));
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setHorizontalAlignment(col == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(236, 247, 239));
                    setForeground(col == 1 ? new Color(150, 100, 0) : new Color(30, 50, 38));
                }
                setFont(getFont().deriveFont(col == 1 || col == 0 ? Font.BOLD : Font.PLAIN));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);
        table.setDefaultRenderer(String.class, cell);
        table.setDefaultRenderer(Integer.class, cell);
        DefaultTableCellRenderer header = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setOpaque(true);
                setBackground(new Color(30, 100, 64));
                setForeground(Color.WHITE);
                setFont(new Font("SansSerif", Font.BOLD, 14));
                setHorizontalAlignment(col == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(20, 70, 44)),
                        BorderFactory.createEmptyBorder(6, 14, 6, 14)));
                return this;
            }
        };
        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 190), 2));
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10)) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Draw.hints(g);
                Draw.glassPanel(g, 0, 0, getWidth() - 1, getHeight() - 1);
                g.dispose();
            }
        };
        bottom.setOpaque(false);
        JLabel userLabel = new JLabel("Username");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        usernameField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        usernameField.setPreferredSize(new Dimension(180, 36));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 100, 64), 2),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)));
        FancyButton playButton = new FancyButton("Play", new Color(76, 198, 112), new Color(28, 128, 68));
        FancyButton quitButton = new FancyButton("Quit", new Color(226, 90, 72), new Color(150, 40, 36));
        playButton.setPreferredSize(new Dimension(110, 42));
        quitButton.setPreferredSize(new Dimension(96, 42));
        JLabel volumeLabel = new JLabel("Volume");
        volumeLabel.setForeground(Color.WHITE);
        volumeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        JSlider volume = new JSlider(0, 100, 60);
        volume.setOpaque(false);
        volume.setPreferredSize(new Dimension(110, 28));
        volume.addChangeListener(e -> sound.setVolume(volume.getValue() / 100f));
        playButton.addActionListener(e -> presenter.onPlay(usernameField.getText()));
        usernameField.addActionListener(e -> presenter.onPlay(usernameField.getText()));
        quitButton.addActionListener(e -> System.exit(0));
        bottom.add(playButton);
        bottom.add(quitButton);
        bottom.add(Box.createHorizontalStrut(30));
        bottom.add(volumeLabel);
        bottom.add(volume);
        add(bottom, BorderLayout.SOUTH);

        JPanel userRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        userRow.setOpaque(false);
        userRow.add(userLabel);
        userRow.add(usernameField);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(new Banner(), BorderLayout.NORTH);
        top.add(userRow, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        Timer timer = new Timer(33, e -> {
            if (!isShowing()) {
                return;
            }
            step();
            repaint();
        });
        timer.start();
    }

    private void resetLeaf(double[] l, boolean anywhere) {
        l[0] = random.nextDouble() * GameState.WIDTH;
        l[1] = anywhere ? random.nextDouble() * GameState.HEIGHT : -20;
        l[2] = 0.5 + random.nextDouble() * 0.8;
        l[3] = (random.nextDouble() - 0.3) * 0.8;
        l[4] = random.nextDouble() * 6.28;
        l[5] = (random.nextDouble() - 0.5) * 0.08;
    }

    public void showToast(String text) {
        toastText = text;
        toastLife = 150;
        repaint();
    }

    @Override
    public void paint(Graphics g0) {
        super.paint(g0);
        if (toastLife <= 0) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        Draw.hints(g);
        double life = toastLife / 150.0;
        double alpha = Math.min(1, Math.min((1 - life) / 0.08, life / 0.2));
        double w = 640;
        double h = 72;
        double x = (getWidth() - w) / 2;
        double y = 226 - (1 - alpha) * 10;
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Draw.clamp(alpha)));
        g.setColor(new Color(10, 40, 24));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(x, y, w, h, 18, 18));
        Draw.glassPanel(g, x, y, w, h);
        String[] lines = toastText.split("\n");
        Draw.centeredShadowText(g, lines[0], getWidth() / 2, (int) y + 30, new Font("SansSerif", Font.BOLD, 16), new Color(255, 226, 110));
        if (lines.length > 1) {
            Draw.centeredShadowText(g, lines[1], getWidth() / 2, (int) y + 55, new Font("SansSerif", Font.PLAIN, 14), Color.WHITE);
        }
        g.dispose();
    }

    private void step() {
        clock += 0.033;
        if (toastLife > 0) {
            toastLife--;
        }
        hero.tick();
        villain.tick();
        for (double[] f : fireflies) {
            f[0] += f[2] + Math.sin(clock + f[4]) * 0.25;
            f[1] += f[3] + Math.cos(clock * 0.8 + f[4]) * 0.2;
            if (f[0] < -10) {
                f[0] = GameState.WIDTH + 10;
            }
            if (f[0] > GameState.WIDTH + 10) {
                f[0] = -10;
            }
            if (f[1] < -10) {
                f[1] = GameState.HEIGHT + 10;
            }
            if (f[1] > GameState.HEIGHT + 10) {
                f[1] = -10;
            }
        }
        for (double[] l : leaves) {
            l[1] += l[2];
            l[0] += l[3] + Math.sin(clock * 1.5 + l[4]) * 0.5;
            l[4] += l[5];
            if (l[1] > GameState.HEIGHT + 20) {
                resetLeaf(l, false);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Draw.hints(g);
        BufferedImage bg = sprites.get("menu_bg");
        if (bg == null) {
            bg = sprites.get("background");
        }
        if (bg != null) {
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        } else {
            g.drawImage(scenery.getGround(), 0, 0, getWidth(), getHeight(), null);
            for (Scenery.Tree t : scenery.getTrees()) {
                AffineTransform old = g.getTransform();
                g.translate(t.x, t.y);
                g.shear(Math.sin(clock * 0.9 + t.phase) * 0.022, 0);
                g.drawImage(t.image, -t.anchorX, -t.anchorY, null);
                g.setTransform(old);
            }
        }
        g.setPaint(new GradientPaint(0, 0, new Color(4, 24, 14, 175), 0, getHeight(), new Color(4, 24, 14, 215)));
        g.fillRect(0, 0, getWidth(), getHeight());
        for (double[] f : fireflies) {
            double a = 0.5 + 0.5 * Math.sin(clock * 2.4 + f[4]);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(f[0], f[1]), 9f, new float[] {0f, 1f},
                    new Color[] {new Color(255, 240, 140, Draw.alpha(200 * a)), new Color(255, 240, 140, 0)}));
            g.fill(new Ellipse2D.Double(f[0] - 9, f[1] - 9, 18, 18));
        }
        for (double[] l : leaves) {
            AffineTransform old = g.getTransform();
            g.translate(l[0], l[1]);
            g.rotate(l[4]);
            g.setColor(l[4] % 2 > 1 ? new Color(120, 190, 90, 150) : new Color(220, 150, 60, 150));
            g.fill(new Ellipse2D.Double(-6, -3, 12, 6));
            g.setTransform(old);
        }
        g.dispose();
    }

    private class Banner extends JComponent {
        Banner() {
            setPreferredSize(new Dimension(100, 150));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Draw.hints(g);
            int w = getWidth();
            double cx = w / 2.0;
            Font font = new Font("SansSerif", Font.BOLD, 62);
            GlyphVector gv = font.createGlyphVector(g.getFontRenderContext(), "ECO WARRIOR");
            Rectangle2D b = gv.getVisualBounds();
            Shape outline = gv.getOutline();
            AffineTransform old = g.getTransform();
            g.translate(cx - b.getWidth() / 2 - b.getX(), 76);
            g.setColor(new Color(0, 0, 0, 120));
            g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.translate(0, 4);
            g.draw(outline);
            g.translate(0, -4);
            g.setColor(new Color(24, 90, 50));
            g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(outline);
            g.setPaint(new GradientPaint(0, -50, new Color(255, 244, 150), 0, 6, new Color(255, 166, 40)));
            g.fill(outline);
            g.setClip(outline);
            g.setColor(new Color(255, 255, 255, 80));
            g.fillRect(-10, -52, (int) b.getWidth() + 30, 22);
            g.setClip(null);
            g.setTransform(old);
            Draw.centeredShadowText(g, "Lindungi hutan, padamkan api, hentikan para destroyer!", (int) cx, 112,
                    new Font("SansSerif", Font.ITALIC, 16), new Color(236, 250, 240));

            double heroX = 112;
            double villainX = w - 112;
            double y = 86;
            g.setColor(new Color(0, 0, 0, 90));
            g.fill(new Ellipse2D.Double(heroX - 40, y + 44, 80, 14));
            g.fill(new Ellipse2D.Double(villainX - 40, y + 44, 80, 14));
            int age = hero.getAge();
            int cycle = age % 90;
            int shoot = cycle < 10 ? 10 - cycle : 0;
            BufferedImage heroImg = sprites.get("ecowarrior");
            if (heroImg != null) {
                drawSprite(g, heroImg, heroX, y, 140, 1);
            } else {
                Art.warrior(g, heroX, y, 1, 2.5, false, 0, age, shoot, 0);
            }
            if (shoot > 0 || cycle < 30) {
                for (int i = 0; i < 4; i++) {
                    double p = Math.max(0, (cycle - i * 3) / 26.0);
                    if (p > 0 && p < 1) {
                        g.setColor(new Color(150, 214, 255, Draw.alpha(200 * (1 - p))));
                        g.fill(new Ellipse2D.Double(heroX + 62 + p * 52, y - 20 + p * p * 22 + i * 2, 6 - p * 3, 6 - p * 3));
                    }
                }
            }
            BufferedImage villainImg = sprites.get("destroyer");
            if (villainImg != null) {
                drawSprite(g, villainImg, villainX, y, 140, -1);
            } else {
                Art.destroyer(g, villainX, y, -1, 2.5, Destroyer.NORMAL, false, 0, villain.getAge(), 0);
            }
            g.dispose();
        }
    }

    public void setPresenter(MenuContract.Presenter presenter) {
        this.presenter = presenter;
    }

    private static void drawSprite(Graphics2D g, BufferedImage img, double cx, double cy, double box, int facing) {
        double k = box / Math.max(img.getWidth(), img.getHeight());
        int dw = (int) (img.getWidth() * k);
        int dh = (int) (img.getHeight() * k);
        if (facing < 0) {
            g.drawImage(img, (int) cx + dw / 2, (int) cy - dh / 2, -dw, dh, null);
        } else {
            g.drawImage(img, (int) cx - dw / 2, (int) cy - dh / 2, dw, dh, null);
        }
    }

    public MenuContract.Presenter getPresenter() {
        return presenter;
    }

    public void setOnPlay(Consumer<String> onPlay) {
        this.onPlay = onPlay;
    }

    @Override
    public void showData(List<Achievement> data) {
        tableModel.setRowCount(0);
        for (Achievement a : data) {
            tableModel.addRow(new Object[] {a.getUsername(), a.getAchievement(), a.getDestroyer(), a.getFire()});
        }
    }

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Eco Warrior", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void openGame(String username) {
        if (onPlay != null) {
            onPlay.accept(username);
        }
    }
}
