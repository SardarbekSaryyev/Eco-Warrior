package presenter;

public class GameLoop implements Runnable {
    private static final long FRAME_MS = 16;
    private final GamePresenter presenter;

    public GameLoop(GamePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void run() {
        while (presenter.isRunning()) {
            long begin = System.currentTimeMillis();
            presenter.update();
            long wait = FRAME_MS - (System.currentTimeMillis() - begin);
            if (wait > 0) {
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }
}
