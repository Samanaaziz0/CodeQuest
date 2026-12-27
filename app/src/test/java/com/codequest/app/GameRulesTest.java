package com.codequest.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.codequest.app.data.entities.QuestionEntity;
import com.codequest.app.utils.GameRules;
import com.codequest.app.utils.QuizChecker;

import org.junit.Test;

import java.time.LocalDate;

public class GameRulesTest {

    @Test public void xpForQuizTypes() {
        assertEquals(10, GameRules.quizXp(false, 2, 3, false));
        assertEquals(25, GameRules.quizXp(false, 3, 3, false));       // perfect bonus
        assertEquals(45, GameRules.quizXp(false, 3, 3, true));        // + lesson reward
        assertEquals(30, GameRules.quizXp(true, 2, 5, false));        // daily challenge
        assertEquals(45, GameRules.quizXp(true, 5, 5, false));        // daily + perfect
    }

    @Test public void levelCalculation() {
        assertEquals(1, GameRules.levelForXp(0));
        assertEquals(1, GameRules.levelForXp(99));
        assertEquals(2, GameRules.levelForXp(100));
        assertEquals(3, GameRules.levelForXp(250));
        assertEquals(5, GameRules.levelForXp(1250));
        assertEquals(7, GameRules.levelForXp(99999));
        assertEquals("Master", GameRules.levelName(7));
        assertEquals(-1, GameRules.nextLevelXp(5000));
        assertEquals(50, GameRules.levelProgressPercent(50 + 0)); // 50 of 100 in level 1
    }

    @Test public void quizScoring() {
        assertEquals(67, GameRules.percent(2, 3));
        assertEquals(0, GameRules.percent(0, 0));
        assertTrue(GameRules.isPerfect(3, 3));
        assertFalse(GameRules.isPerfect(2, 3));
    }

    @Test public void streakCalculation() {
        LocalDate today = LocalDate.of(2026, 3, 10);
        assertEquals(1, GameRules.nextStreak(null, 0, today));
        assertEquals(4, GameRules.nextStreak("2026-03-09", 3, today));   // yesterday -> +1
        assertEquals(3, GameRules.nextStreak("2026-03-10", 3, today));   // same day -> unchanged
        assertEquals(1, GameRules.nextStreak("2026-03-07", 5, today));   // gap -> reset
        assertEquals(3, GameRules.displayStreak("2026-03-09", 3, today));
        assertEquals(0, GameRules.displayStreak("2026-03-07", 3, today));
    }

    @Test public void progressCalculation() {
        assertEquals(50, GameRules.progressPercent(3, 6));
        assertEquals(0, GameRules.progressPercent(0, 0));
        assertEquals(100, GameRules.progressPercent(6, 6));
    }

    private static QuestionEntity q(String type, String options, String answer) {
        QuestionEntity q = new QuestionEntity();
        q.type = type; q.options = options; q.answer = answer;
        return q;
    }

    @Test public void answerChecking() {
        assertTrue(QuizChecker.isCorrect(q("MCQ", "a\nb", "b"), "b"));
        assertFalse(QuizChecker.isCorrect(q("MCQ", "a\nb", "b"), "a"));
        assertTrue(QuizChecker.isCorrect(q("OUTPUT", "", "15"), "  15 "));
        assertTrue(QuizChecker.isCorrect(q("FILL", "", "i++~++i"), "++i"));
        assertFalse(QuizChecker.isCorrect(q("FILL", "", "print"), "Print"));
        assertTrue(QuizChecker.isCorrect(q("ARRANGE", "x\ny\nz", ""), "x\ny\nz"));
        assertFalse(QuizChecker.isCorrect(q("ARRANGE", "x\ny\nz", ""), "y\nx\nz"));
    }
}
