package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.QuizSubmission;
import java.util.*;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByQuizCourseIdOrderById(long courseId);
    List<QuizSubmission> findByStudentIdOrderById(long studentId);
    List<QuizSubmission> findByQuizIdAndStudentIdOrderById(long quizId, long studentId);
}
