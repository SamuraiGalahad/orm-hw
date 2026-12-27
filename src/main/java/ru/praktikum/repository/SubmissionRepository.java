package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Submission;
import java.util.*;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentIdOrderById(long assignmentId);
    List<Submission> findByStudentIdOrderById(long studentId);
}
