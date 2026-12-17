package model;

public class Achievement {
    private final String username;
    private final int achievement;
    private final int destroyer;
    private final int fire;

    public Achievement(String username, int achievement, int destroyer, int fire) {
        this.username = username;
        this.achievement = achievement;
        this.destroyer = destroyer;
        this.fire = fire;
    }

    public String getUsername() {
        return username;
    }

    public int getAchievement() {
        return achievement;
    }

    public int getDestroyer() {
        return destroyer;
    }

    public int getFire() {
        return fire;
    }
}
