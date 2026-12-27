package com.codequest.app.models;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Achievements {
    private Achievements() {}

    public static final class Def {
        public final String code, title, description, badge;
        Def(String code, String title, String description, String badge) {
            this.code = code; this.title = title; this.description = description; this.badge = badge;
        }
    }

    public static final List<Def> ALL = Collections.unmodifiableList(Arrays.asList(
            new Def("FIRST_LESSON", "First Lesson", "Complete your first lesson.", "\uD83D\uDCD8"),
            new Def("FIRST_QUIZ", "First Quiz", "Finish your first quiz.", "\uD83C\uDFAF"),
            new Def("PERFECT_SCORE", "Perfect Score", "Get 100% on a quiz.", "\uD83D\uDCAF"),
            new Def("STREAK_3", "3-Day Streak", "Learn 3 days in a row.", "\uD83D\uDD25"),
            new Def("STREAK_7", "7-Day Streak", "Learn 7 days in a row.", "\u26A1"),
            new Def("STREAK_30", "30-Day Streak", "Learn 30 days in a row.", "\uD83C\uDF0B"),
            new Def("PYTHON_BEGINNER", "Python Beginner", "Complete 3 Python lessons.", "\uD83D\uDC0D"),
            new Def("JAVA_BEGINNER", "Java Beginner", "Complete 3 Java lessons.", "\u2615"),
            new Def("DEBUGGING_MASTER", "Debugging Master", "Solve 10 debugging challenges.", "\uD83D\uDC1B"),
            new Def("XP_1000", "1000 XP Club", "Earn 1,000 XP.", "\uD83C\uDFC6")
    ));

    public static Def byCode(String code) {
        for (Def d : ALL) if (d.code.equals(code)) return d;
        return null;
    }
}
