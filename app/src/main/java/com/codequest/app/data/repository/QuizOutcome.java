package com.codequest.app.data.repository;

import com.codequest.app.models.Achievements;

import java.util.ArrayList;
import java.util.List;

/** Result of finishing a quiz, used to render the results panel. */
public class QuizOutcome {
    public int correct, total, percent, xpEarned, oldLevel, newLevel;
    public boolean lessonNewlyCompleted, perfect, daily, passed;
    public final List<Achievements.Def> unlocked = new ArrayList<>();
}
