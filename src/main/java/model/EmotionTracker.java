package model;

public class EmotionTracker {
    private int mood; // mood score

    public EmotionTracker() {
        this.mood = 0; // start Neutral
    }

    public void updateMood(int delta) {
        mood += delta;
        if (mood > 10) mood = 10;    // cap mood
        if (mood < -10) mood = -10;  // limit negative
    }

    public int getMood() {
        return mood;
    }

    public String getStatus() {
        if (mood >= 8) return "Very Happy";
        else if (mood >= 4) return "Happy";
        else if (mood >= 1) return "Slightly Happy";
        else if (mood == 0) return "Neutral";
        else if (mood >= -3) return "Slightly Sad";
        else if (mood >= -7) return "Sad";
        else return "Very Sad";
    }

    public void resetMood() {
        mood = 0; // for new games
    }
}
