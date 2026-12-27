package com.codequest.app.utils;

import com.codequest.app.data.entities.QuestionEntity;

/** Answer validation for all five question types. */
public final class QuizChecker {
    private QuizChecker() {}

    public static String normalize(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }

    /**
     * MCQ / DEBUG: userAnswer is the selected option text.
     * OUTPUT / FILL: userAnswer is typed text (FILL accepts alternatives separated by '~').
     * ARRANGE: userAnswer is the chosen blocks joined with a newline.
     */
    public static boolean isCorrect(QuestionEntity q, String userAnswer) {
        if (q == null || userAnswer == null) return false;
        switch (q.type) {
            case "ARRANGE":
                return userAnswer.equals(q.options);
            case "FILL":
                for (String alt : q.answer.split("~")) {
                    if (normalize(alt).equals(normalize(userAnswer))) return true;
                }
                return false;
            default:
                return normalize(q.answer).equals(normalize(userAnswer));
        }
    }
}
