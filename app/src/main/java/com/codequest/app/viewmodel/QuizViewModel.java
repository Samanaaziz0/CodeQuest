package com.codequest.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.codequest.app.data.entities.QuestionEntity;
import com.codequest.app.data.repository.AppRepository;
import com.codequest.app.data.repository.QuizOutcome;

import java.util.List;

/** Holds quiz state so it survives configuration changes. */
public class QuizViewModel extends AndroidViewModel {
    private final AppRepository repo;

    public final MutableLiveData<List<QuestionEntity>> questions = new MutableLiveData<>();
    public final MutableLiveData<QuizOutcome> outcome = new MutableLiveData<>();

    public int index, correct, debugCorrect, lessonId;
    public String language = "python";
    public boolean daily;
    private long startMs;
    private boolean started, finishing;

    public QuizViewModel(@NonNull Application app) {
        super(app);
        repo = AppRepository.get(app);
    }

    public void start(int lessonId, String language, boolean daily) {
        if (started) return;
        this.lessonId = lessonId;
        this.language = language;
        this.daily = daily;
        load();
    }

    private void load() {
        started = true;
        finishing = false;
        index = 0; correct = 0; debugCorrect = 0;
        startMs = System.currentTimeMillis();
        repo.loadQuestions(lessonId, language, daily, questions::setValue);
    }

    public void restart() {
        outcome.setValue(null);
        questions.setValue(null);
        load();
    }

    public void finish() {
        if (finishing) return;
        finishing = true;
        List<QuestionEntity> qs = questions.getValue();
        int total = qs == null ? 0 : qs.size();
        int seconds = (int) ((System.currentTimeMillis() - startMs) / 1000);
        repo.completeQuiz(lessonId, language, correct, total, seconds, debugCorrect, daily, outcome::setValue);
    }
}
