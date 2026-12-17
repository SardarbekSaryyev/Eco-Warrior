package contract;

import model.GameState;

public interface GameContract {
    interface View {
        void refresh();

        void gameEnded(String message, boolean byUser);
    }

    interface Presenter {
        void start(String username);

        void onMouseClick(int x, int y);

        void onSpace();

        GameState getState();

        String getUsername();

        int getLevel();
    }
}
