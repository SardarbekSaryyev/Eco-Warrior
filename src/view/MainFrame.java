package view;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Taskbar;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JPanel;
import sound.SoundManager;

public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final MenuView menuView;
    private final GameView gameView;
    private final SoundManager sound;

    public MainFrame(SoundManager sound) {
        super("Eco Warrior");
        this.sound = sound;
        menuView = new MenuView(sound);
        gameView = new GameView(sound);
        root.add(menuView, "menu");
        root.add(gameView, "game");
        menuView.setOnPlay(this::showGame);
        gameView.setOnBack(this::showMenu);
        gameView.setOnStop(text -> {
            showMenu();
            menuView.showToast(text);
        });
        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        BufferedImage icon = makeIcon();
        setIconImage(icon);
        try {
            if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().setIconImage(icon);
            }
        } catch (Exception e) {
            setIconImage(icon);
        }
    }

    private BufferedImage makeIcon() {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Draw.hints(g);
        g.setColor(new Color(40, 120, 70));
        g.fill(new Ellipse2D.Double(4, 4, 120, 120));
        g.setColor(new Color(120, 210, 130));
        g.fill(new Ellipse2D.Double(14, 14, 100, 100));
        g.translate(64, 64);
        g.rotate(Math.toRadians(-45));
        g.setColor(new Color(24, 96, 50));
        g.fill(new Ellipse2D.Double(-40, -20, 80, 40));
        g.setColor(new Color(230, 255, 225));
        g.setStroke(new java.awt.BasicStroke(4f));
        g.drawLine(-40, 0, 40, 0);
        g.dispose();
        return img;
    }

    public MenuView getMenuView() {
        return menuView;
    }

    public GameView getGameView() {
        return gameView;
    }

    public void showGame(String username) {
        gameView.prepare();
        cards.show(root, "game");
        sound.playMusic(SoundManager.GAME);
        gameView.getPresenter().start(username);
        gameView.requestFocusInWindow();
    }

    public void showMenu() {
        cards.show(root, "menu");
        sound.playMusic(SoundManager.MENU);
        menuView.getPresenter().loadData();
    }
}
