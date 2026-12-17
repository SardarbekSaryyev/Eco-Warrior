package presenter;

import contract.MenuContract;
import java.sql.SQLException;
import model.AchievementModel;

public class MenuPresenter implements MenuContract.Presenter {
    private final MenuContract.View view;
    private final AchievementModel model;

    public MenuPresenter(MenuContract.View view, AchievementModel model) {
        this.view = view;
        this.model = model;
    }

    @Override
    public void loadData() {
        try {
            view.showData(model.getAll());
        } catch (SQLException e) {
            view.showMessage("Database error: " + e.getMessage());
        }
    }

    @Override
    public void onPlay(String username) {
        if (username == null || username.trim().isEmpty()) {
            view.showMessage("Username tidak boleh kosong.");
            return;
        }
        if (username.length() > 50) {
            view.showMessage("Username maksimal 50 karakter.");
            return;
        }
        try {
            model.ensureUser(username.trim());
            view.openGame(username.trim());
        } catch (SQLException e) {
            view.showMessage("Database error: " + e.getMessage());
        }
    }
}
