package contract;

import java.util.List;
import model.Achievement;

public interface MenuContract {
    interface View {
        void showData(List<Achievement> data);

        void showMessage(String message);

        void openGame(String username);
    }

    interface Presenter {
        void loadData();

        void onPlay(String username);
    }
}
