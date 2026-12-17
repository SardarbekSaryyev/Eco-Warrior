import javax.swing.SwingUtilities;
import model.AchievementModel;
import model.Database;
import presenter.GamePresenter;
import presenter.MenuPresenter;
import sound.SoundManager;
import view.MainFrame;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            AchievementModel model = new AchievementModel(new Database());
            SoundManager sound = new SoundManager();
            MainFrame frame = new MainFrame(sound);
            frame.getMenuView().setPresenter(new MenuPresenter(frame.getMenuView(), model));
            frame.getGameView().setPresenter(new GamePresenter(frame.getGameView(), model, sound));
            frame.showMenu();
            frame.setVisible(true);
        });
    }
}
