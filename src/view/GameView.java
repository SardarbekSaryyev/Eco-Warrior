package view;

import contract.GameContract;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import model.Bullet;
import model.Destroyer;
import model.EcoWarrior;
import model.Entity;
import model.Fire;
import model.FloatingText;
import model.GameState;
import model.Particle;
import model.Scorch;
import sound.SoundManager;

public class GameView extends JPanel implements GameContract.View {
    private static final int W = GameState.WIDTH;
    private static final int H = GameState.HEIGHT;

    private GameContract.Presenter presenter;
    private Runnable onBack;
    private final Sprites sprites = new Sprites();
    private final Scenery scenery = new Scenery();
    private volatile int mouseX = -100;
    private volatile int mouseY = -100;
    private volatile boolean ended;
    private volatile String endTitle = "";
    private volatile String[] endLines = new String[0];
    private final SoundManager sound;
    private Consumer<String> onStop;
    private float overlay;
    private final FancyButton backButton = new FancyButton("Kembali ke Menu", new Color(70, 190, 110), new Color(30, 130, 70));
    private final Timer overlayTimer;

    public GameView(SoundManager sound) {
        this.sound = sound;
        setLayout(null);
        setPreferredSize(new Dimension(GameViewSize.WIDTH, GameViewSize.HEIGHT));
        setFocusable(true);
        setCursor(makeReticle());
        backButton.setBounds((W - 220) / 2, H / 2 + 95, 220, 44);
        backButton.setVisible(false);
        backButton.addActionListener(e -> goBack());
        add(backButton);
        overlayTimer = new Timer(30, e -> {
            overlay = Math.min(1f, overlay + 0.07f);
            if (overlay >= 1f) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (presenter != null && !ended) {
                    presenter.onMouseClick(e.getX(), e.getY());
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "space");
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "mute");
        getActionMap().put("mute", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                GameView.this.sound.toggleMute();
                repaint();
            }
        });
        getActionMap().put("space", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (ended) {
                    if (overlay >= 1f) {
                        goBack();
                    }
                } else if (presenter != null) {
                    presenter.onSpace();
                }
            }
        });
    }

    private static Cursor makeReticle() {
        try {
            BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            Draw.hints(g);
            for (int pass = 0; pass < 2; pass++) {
                g.setColor(pass == 0 ? new Color(0, 0, 0, 200) : new Color(255, 255, 255));
                g.setStroke(new BasicStroke(pass == 0 ? 4f : 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Ellipse2D.Double(8, 8, 16, 16));
                g.drawLine(16, 2, 16, 9);
                g.drawLine(16, 23, 16, 30);
                g.drawLine(2, 16, 9, 16);
                g.drawLine(23, 16, 30, 16);
            }
            g.setColor(new Color(255, 80, 60));
            g.fill(new Ellipse2D.Double(14.5, 14.5, 3, 3));
            g.dispose();
            return Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(16, 16), "reticle");
        } catch (Exception e) {
            return Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
        }
    }

    public void setPresenter(GameContract.Presenter presenter) {
        this.presenter = presenter;
    }

    public GameContract.Presenter getPresenter() {
        return presenter;
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    public void prepare() {
        ended = false;
        overlay = 0f;
        overlayTimer.stop();
        backButton.setVisible(false);
    }

    private void goBack() {
        if (onBack != null) {
            onBack.run();
        }
    }

    @Override
    public void refresh() {
        repaint();
    }

    @Override
    public void gameEnded(String message, boolean byUser) {
        SwingUtilities.invokeLater(() -> {
            String[] parts = message.split("\n");
            if (byUser) {
                finishByUser(parts);
                return;
            }
            endTitle = parts[0].toUpperCase();
            List<String> lines = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                lines.add(parts[i]);
            }
            endLines = lines.toArray(new String[0]);
            overlay = 0f;
            ended = true;
            backButton.setVisible(true);
            overlayTimer.restart();
            repaint();
        });
    }

    public void setOnStop(Consumer<String> onStop) {
        this.onStop = onStop;
    }

    private void finishByUser(String[] parts) {
        boolean failed = false;
        List<String> stats = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].startsWith("(")) {
                failed = true;
            } else {
                stats.add(parts[i].replace(": ", " "));
            }
        }
        String head = failed ? "Permainan dihentikan - hasil GAGAL disimpan" : "Permainan dihentikan - hasil disimpan";
        String text = head + "\n" + String.join("   •   ", stats);
        if (onStop != null) {
            onStop.accept(text);
        } else {
            goBack();
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        Draw.hints(g);
        GameState s = presenter == null ? null : presenter.getState();
        double time = System.currentTimeMillis() / 1000.0;
        Graphics2D world = (Graphics2D) g.create();
        if (s != null && s.getShake() > 0.3) {
            ThreadLocalRandom r = ThreadLocalRandom.current();
            world.translate((r.nextDouble() - 0.5) * 2 * s.getShake(), (r.nextDouble() - 0.5) * 2 * s.getShake());
        }
        drawWorld(world, s, time);
        world.dispose();
        g.drawImage(scenery.getVignette(), 0, 0, null);
        if (s != null) {
            drawDanger(g, s, time);
            drawHud(g, s, time);
            drawBanner(g, s);
        }
        if (ended) {
            drawOverlay(g);
        }
    }

    private void drawWorld(Graphics2D g, GameState s, double time) {
        drawBackground(g, time);
        if (s == null) {
            return;
        }
        for (Scorch sc : s.getScorches()) {
            drawScorch(g, sc);
        }
        drawBunkers(g, s, time);
        List<Entity> all = new ArrayList<>(s.getFires());
        all.addAll(s.getDestroyers());
        all.addAll(s.getWarriors());
        all.sort(Comparator.comparingDouble(Entity::getY));
        for (Entity e : all) {
            drawShadow(g, e);
        }
        for (Entity e : all) {
            drawEntity(g, e, time);
        }
        drawHover(g, s, time);
        drawTargetRings(g, s, time);
        for (Bullet b : s.getBullets()) {
            if (b.isAlive()) {
                drawBullet(g, b);
            }
        }
        for (Particle p : s.getParticles()) {
            drawParticle(g, p);
        }
        for (FloatingText f : s.getFloatingTexts()) {
            drawFloating(g, f);
        }
    }

    private void drawBackground(Graphics2D g, double time) {
        BufferedImage bg = sprites.get("background");
        if (bg != null) {
            g.drawImage(bg, 0, 0, W, H, null);
            return;
        }
        g.drawImage(scenery.getGround(), 0, 0, null);
        for (Scenery.Tree t : scenery.getTrees()) {
            AffineTransform old = g.getTransform();
            g.translate(t.x, t.y);
            g.shear(Math.sin(time * 0.9 + t.phase) * 0.022, 0);
            g.drawImage(t.image, -t.anchorX, -t.anchorY, null);
            g.setTransform(old);
        }
        for (int i = 0; i < 3; i++) {
            double x = ((time * (6 + i * 3) + i * 330) % (W + 500)) - 250;
            double y = 140 + i * 170 + Math.sin(time * 0.2 + i) * 20;
            g.setColor(new Color(0, 20, 10, 24));
            g.fill(new Ellipse2D.Double(x - 170, y - 70, 340, 140));
        }
    }

    private void drawScorch(Graphics2D g, Scorch sc) {
        double r = sc.getSize();
        g.setPaint(new RadialGradientPaint(new Point2D.Double(sc.getX(), sc.getY()), (float) r, new float[] {0f, 1f},
                new Color[] {new Color(30, 22, 18, 150), new Color(30, 22, 18, 0)}));
        g.fill(new Ellipse2D.Double(sc.getX() - r, sc.getY() - r * 0.6, r * 2, r * 1.2));
    }

    private void drawBunkers(Graphics2D g, GameState s, double time) {
        int r = GameState.BUNKER_RADIUS;
        BufferedImage bd = sprites.get("bunker_destroyer");
        BufferedImage be = sprites.get("bunker_eco");
        if (bd != null) {
            drawSprite(g, bd, r * 0.75, H - r * 0.75, r * 1.5, 1, 1f);
        } else {
            Art.destroyerBunker(g, s.getDestroyerBunker(), time);
        }
        if (be != null) {
            drawSprite(g, be, W - r * 0.75, H - r * 0.75, r * 1.5, 1, 1f);
        } else {
            Art.ecoBunker(g, s.getEcoBunker(), time);
        }
        Font label = new Font("SansSerif", Font.BOLD, 12);
        Draw.shadowText(g, "Bunker Destroyer", 8, H - 8, label, Color.WHITE);
        Draw.shadowText(g, "Bunker Eco Warrior", W - 132, H - 8, label, Color.WHITE);
        int hp = s.getEcoBunker().getHp();
        for (int i = 0; i < s.getEcoBunker().getMaxHp(); i++) {
            Draw.heart(g, W - 118 + i * 22, H - 40, 8, i < hp);
        }
    }

    private void drawShadow(Graphics2D g, Entity e) {
        if (e instanceof Fire) {
            return;
        }
        double alpha = e.isAlive() ? 1 : Math.max(0, 1 - e.getDeathProgress());
        double w = e.getSize() * 0.95;
        double h = e.getSize() * 0.3;
        g.setColor(new Color(0, 0, 0, Draw.alpha(75 * alpha)));
        g.fill(new Ellipse2D.Double(e.getX() - w / 2, e.getY() + e.getSize() * 0.48, w, h));
    }

    private void drawEntity(Graphics2D g0, Entity e, double time) {
        Graphics2D g = (Graphics2D) g0.create();
        if (!e.isAlive()) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Draw.clamp(1 - e.getDeathProgress())));
        }
        double scale = e.getSize() / 28.0;
        if (e instanceof Fire f) {
            BufferedImage img = sprites.get("fire");
            if (img != null) {
                double flicker = 1 + 0.12 * Math.sin(time * 10 + f.getSeed());
                drawSprite(g, img, f.getX(), f.getY() - 6, f.getSize() * 2 * flicker, 1, 1f);
            } else {
                Art.fire(g, f, time);
            }
            if (f.isAlive() && f.getHp() < f.getMaxHp()) {
                Draw.bar(g, f.getX() - 16, f.getY() - 34, 32, 5, f.getHp() / (double) f.getMaxHp(), new Color(80, 170, 245));
            }
        } else if (e instanceof Destroyer d) {
            BufferedImage img = sprites.get("destroyer");
            if (img != null) {
                drawSprite(g, img, d.getX(), d.getY(), d.getSize() * 1.8, d.getFacing(), 1f);
            } else {
                Art.destroyer(g, d, scale);
            }
            if (d.isAlive() && d.getHp() < d.getMaxHp()) {
                Draw.bar(g, d.getX() - 17, d.getY() - d.getSize() - 14, 34, 5, d.getHp() / (double) d.getMaxHp(), new Color(235, 72, 60));
            }
        } else if (e instanceof EcoWarrior w) {
            BufferedImage img = sprites.get("ecowarrior");
            if (img != null) {
                drawSprite(g, img, w.getX(), w.getY(), w.getSize() * 1.8, w.getFacing(), 1f);
            } else {
                Art.warrior(g, w, scale);
            }
        }
        g.dispose();
    }

    private void drawSprite(Graphics2D g, BufferedImage img, double cx, double cy, double box, int facing, float alpha) {
        double k = box / Math.max(img.getWidth(), img.getHeight());
        int dw = (int) (img.getWidth() * k);
        int dh = (int) (img.getHeight() * k);
        if (facing < 0) {
            g.drawImage(img, (int) cx + dw / 2, (int) cy - dh / 2, -dw, dh, null);
        } else {
            g.drawImage(img, (int) cx - dw / 2, (int) cy - dh / 2, dw, dh, null);
        }
    }

    private Entity targetUnder(GameState s, int x, int y) {
        Entity target = null;
        double best = Double.MAX_VALUE;
        for (Destroyer d : s.getDestroyers()) {
            double dist = d.distanceTo(x, y);
            if (d.isAlive() && dist <= d.getSize() / 2.0 + 14 && dist < best) {
                best = dist;
                target = d;
            }
        }
        if (target != null) {
            return target;
        }
        for (Fire f : s.getFires()) {
            double dist = f.distanceTo(x, y);
            if (f.isAlive() && dist <= f.getSize() / 2.0 + 14 && dist < best) {
                best = dist;
                target = f;
            }
        }
        return target;
    }

    private void drawHover(Graphics2D g, GameState s, double time) {
        if (ended) {
            return;
        }
        Entity e = targetUnder(s, mouseX, mouseY);
        if (e == null) {
            return;
        }
        double r = e.getSize() * 0.75 + 5 + 2 * Math.sin(time * 9);
        g.setColor(new Color(255, 70, 60, 230));
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {6f, 5f}, (float) (time * 24)));
        g.draw(new Ellipse2D.Double(e.getX() - r, e.getY() - r, r * 2, r * 2));
    }

    private void drawTargetRings(Graphics2D g, GameState s, double time) {
        for (EcoWarrior w : s.getWarriors()) {
            Entity t = w.getTarget();
            if (t == null || !t.isAlive()) {
                continue;
            }
            double r = t.getSize() * 0.7 + 6 + 3 * Math.sin(time * 8);
            g.setColor(new Color(255, 255, 255, 215));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(t.getX() - r, t.getY() - r, r * 2, r * 2));
            g.setColor(new Color(255, 255, 255, 80));
            g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {3f, 6f}, 0f));
            g.drawLine((int) w.getX(), (int) w.getY(), (int) t.getX(), (int) t.getY());
        }
    }

    private void drawBullet(Graphics2D g, Bullet b) {
        BufferedImage img = sprites.get("bullet");
        if (img != null) {
            drawSprite(g, img, b.getX(), b.getY(), 16, 1, 1f);
        } else {
            Art.bullet(g, b);
        }
    }

    private void drawParticle(Graphics2D g, Particle p) {
        double progress = p.getProgress();
        double a = 230 * Math.pow(1 - progress, 1.2);
        double x = p.getX();
        double y = p.getY();
        double s = p.getSize();
        if (p.getType() == Particle.WATER) {
            double r = s * (1 - progress * 0.4);
            g.setColor(new Color(140, 206, 255, Draw.alpha(a)));
            g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
            g.setColor(new Color(255, 255, 255, Draw.alpha(a * 0.6)));
            g.fill(new Ellipse2D.Double(x - r * 0.5, y - r * 0.6, r * 0.6, r * 0.5));
        } else if (p.getType() == Particle.SMOKE) {
            double r = s * (0.6 + progress * 1.6);
            g.setColor(new Color(86, 86, 92, Draw.alpha(a * 0.36)));
            g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        } else if (p.getType() == Particle.SPARK) {
            double r = s * 1.8;
            g.setColor(new Color(255, 170, 40, Draw.alpha(a * 0.35)));
            g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
            g.setColor(new Color(255, 236, 150, Draw.alpha(a)));
            g.fill(new Ellipse2D.Double(x - s * 0.5, y - s * 0.5, s, s));
        } else {
            g.setColor(new Color(196, 232, 255, Draw.alpha(a * 0.7)));
            g.fill(new Ellipse2D.Double(x - s * 0.5, y - s * 0.5, s, s));
        }
    }

    private void drawFloating(Graphics2D g, FloatingText f) {
        double p = f.getProgress();
        double pop = 1 + 0.55 * Math.max(0, 1 - p * 6);
        double alpha = p < 0.6 ? 1 : (1 - p) / 0.4;
        Color fill = f.getColor() == FloatingText.GOLD ? new Color(255, 224, 92)
                : f.getColor() == FloatingText.BLUE ? new Color(136, 214, 255) : new Color(255, 104, 92);
        Draw.outlinedText(g, f.getText(), f.getX(), f.getY(), new Font("SansSerif", Font.BOLD, 20), fill,
                new Color(20, 20, 24, 230), alpha, pop);
    }

    private void drawDanger(Graphics2D g, GameState s, double time) {
        boolean danger = s.countAliveFires() >= GameState.MAX_FIRE - 4 || s.getEcoBunker().getHp() <= 1;
        if (!danger || ended) {
            return;
        }
        double a = 38 + 36 * Math.sin(time * 6);
        double rad = Math.hypot(W, H) / 2;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(W / 2.0, H / 2.0), (float) rad, new float[] {0f, 0.65f, 1f},
                new Color[] {new Color(255, 40, 30, 0), new Color(255, 40, 30, 0), new Color(255, 40, 30, Draw.alpha(a * 2.4))}));
        g.fillRect(0, 0, W, H);
    }

    private void drawHud(Graphics2D g, GameState s, double time) {
        Draw.glassPanel(g, 10, 10, 250, 140);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(new Color(160, 206, 182));
        g.drawString("ACHIEVEMENT", 24, 30);
        Draw.shadowText(g, String.valueOf(s.getScore()), 24, 62, new Font("SansSerif", Font.BOLD, 30), new Color(255, 226, 110));
        Font f = new Font("SansSerif", Font.BOLD, 14);
        g.setColor(new Color(236, 90, 70));
        g.fill(new Ellipse2D.Double(24, 76, 10, 10));
        Draw.shadowText(g, "Destroyer  " + s.getDestroyerDown(), 40, 86, f, Color.WHITE);
        g.setColor(new Color(255, 150, 40));
        g.fill(new Ellipse2D.Double(142, 76, 10, 10));
        Draw.shadowText(g, "Api padam  " + s.getFireOut(), 158, 86, f, Color.WHITE);
        Draw.shadowText(g, "Wave " + s.getWave() + "     Level " + presenter.getLevel(), 24, 108, f, new Color(190, 226, 255));
        String user = presenter.getUsername();
        if (user.length() > 24) {
            user = user.substring(0, 23) + "…";
        }
        Draw.shadowText(g, user, 24, 130, new Font("SansSerif", Font.PLAIN, 13), new Color(210, 225, 215));

        int fires = s.countAliveFires();
        double ratio = fires / (double) GameState.MAX_FIRE;
        double bx = (W - 280) / 2.0;
        Color fc = ratio < 0.5 ? new Color(100, 204, 112) : ratio < 0.75 ? new Color(242, 192, 52) : new Color(238, 70, 52);
        Draw.bar(g, bx, 16, 280, 18, ratio, fc);
        g.setColor(new Color(0, 0, 0, 90));
        g.setStroke(new BasicStroke(1f));
        for (int i = 1; i < GameState.MAX_FIRE; i++) {
            double x = bx + 280.0 * i / GameState.MAX_FIRE;
            g.draw(new java.awt.geom.Line2D.Double(x, 16, x, 34));
        }
        if (ratio >= 0.7) {
            g.setColor(new Color(255, 80, 60, Draw.alpha(120 + 110 * Math.sin(time * 8))));
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Double(bx - 3, 13, 286, 24, 24, 24));
        }
        Draw.centeredShadowText(g, "API  " + fires + " / " + GameState.MAX_FIRE, W / 2, 30, new Font("SansSerif", Font.BOLD, 12), Color.WHITE);

        Draw.glassPanel(g, W - 180, 10, 170, 54);
        Draw.shadowText(g, "WAVE " + s.getWave(), W - 166, 36, new Font("SansSerif", Font.BOLD, 20), new Color(255, 226, 110));
        double wp = (s.getTicks() % GameState.WAVE_TICKS) / (double) GameState.WAVE_TICKS;
        Draw.bar(g, W - 166, 45, 142, 8, wp, new Color(110, 184, 250));

        String soundState = sound.isMuted() ? "mati" : "nyala";
        Draw.centeredShadowText(g, "Klik destroyer atau api untuk menyerang   |   Spasi: berhenti   |   M: suara (" + soundState + ")",
                W / 2, H - 10, new Font("SansSerif", Font.PLAIN, 12), new Color(255, 255, 255, 190));
    }

    private void drawBanner(Graphics2D g, GameState s) {
        int banner = s.getWaveBanner();
        if (banner <= 0 || ended) {
            return;
        }
        double p = 1 - banner / 150.0;
        double alpha = p < 0.15 ? p / 0.15 : p > 0.75 ? (1 - p) / 0.25 : 1;
        double scale = 1 + 0.35 * Math.max(0, 1 - p / 0.2);
        int wave = s.getWave();
        String sub = wave == 1 ? "Lindungi hutan dari para destroyer!" : wave == 2 ? "Pelari cepat mulai muncul!"
                : wave == 3 ? "Brute raksasa datang!" : "Serangan makin ganas!";
        Draw.outlinedText(g, "WAVE " + wave, W / 2.0, H / 2.0 - 40, new Font("SansSerif", Font.BOLD, 68), new Color(255, 226, 110),
                new Color(60, 24, 10, 230), alpha, scale);
        Draw.outlinedText(g, sub, W / 2.0, H / 2.0 + 4, new Font("SansSerif", Font.BOLD, 22), Color.WHITE,
                new Color(20, 30, 24, 230), alpha, 1);
    }

    private void drawOverlay(Graphics2D g0) {
        Graphics2D g = (Graphics2D) g0.create();
        float o = overlay;
        g.setColor(new Color(0, 0, 0, Draw.alpha(170 * o)));
        g.fillRect(0, 0, W, H);
        double pw = 460;
        double ph = 340;
        double px = (W - pw) / 2;
        double py = (H - ph) / 2 - 10 + (1 - o) * 30;
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Draw.clamp(o)));
        Draw.glassPanel(g, px, py, pw, ph);
        Color title = new Color(255, 118, 96);
        Draw.outlinedText(g, endTitle, W / 2.0, py + 58, new Font("SansSerif", Font.BOLD, 28), title, new Color(10, 14, 12, 230), 1, 1);
        g.setColor(new Color(255, 255, 255, 50));
        g.drawLine((int) px + 40, (int) py + 78, (int) (px + pw - 40), (int) py + 78);
        Font lf = new Font("SansSerif", Font.PLAIN, 18);
        Font vf = new Font("SansSerif", Font.BOLD, 20);
        int y = (int) py + 116;
        for (String line : endLines) {
            int idx = line.indexOf(':');
            if (idx > 0 && !line.startsWith("(")) {
                String label = line.substring(0, idx);
                String value = line.substring(idx + 1).trim();
                Draw.shadowText(g, label, (int) px + 70, y, lf, new Color(190, 214, 200));
                g.setFont(vf);
                int vw = g.getFontMetrics().stringWidth(value);
                Color vc = label.equals("Achievement") ? new Color(255, 226, 110) : Color.WHITE;
                Draw.shadowText(g, value, (int) (px + pw - 70 - vw), y, vf, vc);
            } else {
                Draw.centeredShadowText(g, line, W / 2, y, new Font("SansSerif", Font.PLAIN, 12), new Color(255, 140, 120));
            }
            y += 36;
        }
        g.dispose();
    }
}
