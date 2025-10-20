package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmotionTrackerTest {

    @Test
    void testInitialAndUpdateMood() {
        EmotionTracker et = new EmotionTracker();
        assertEquals(0, et.getMood());
        assertEquals("Neutral", et.getStatus());

        et.updateMood(3);
        assertEquals(3, et.getMood());
        assertTrue(et.getStatus().contains("Happy") || et.getStatus().contains("Slightly"));

        et.updateMood(10);
        assertEquals(10, et.getMood());
        assertEquals("Very Happy", et.getStatus());

        et.updateMood(-25);
        assertEquals(-10, et.getMood());
        assertEquals("Very Sad", et.getStatus());
    }

    @Test
    void testResetMood() {
        EmotionTracker et = new EmotionTracker();
        et.updateMood(5);
        et.resetMood();
        assertEquals(0, et.getMood());
        assertEquals("Neutral", et.getStatus());
    }
}
