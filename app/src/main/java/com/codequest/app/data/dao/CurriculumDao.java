package com.codequest.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.QuestionEntity;

import java.util.List;

@Dao
public interface CurriculumDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertLessons(List<LessonEntity> lessons);

    @Insert
    void insertQuestions(List<QuestionEntity> questions);

    @Query("SELECT COUNT(*) FROM lessons")
    int lessonCount();

    @Query("SELECT * FROM lessons ORDER BY id")
    LiveData<List<LessonEntity>> allLessons();

    @Query("SELECT * FROM lessons WHERE id = :id")
    LiveData<LessonEntity> lessonLive(int id);

    @Query("SELECT * FROM questions WHERE lessonId = :lessonId ORDER BY id")
    List<QuestionEntity> questionsForLesson(int lessonId);

    @Query("SELECT q.* FROM questions q INNER JOIN lessons l ON q.lessonId = l.id WHERE l.language = :language")
    List<QuestionEntity> questionsForLanguage(String language);
}
