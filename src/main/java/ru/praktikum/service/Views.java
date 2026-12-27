package ru.praktikum.service;

import java.time.Instant;
import java.util.List;
import ru.praktikum.domain.*;

public final class Views {
    private Views() {}

    public record Ref(long id, String name) {}
    public record Account(long id, String name, String email, Role role) {
        static Account of(User u) { return new Account(u.getId(), u.getName(), u.getEmail(), u.getRole()); }
    }
    public record CourseCard(long id, String title, String description, Ref category, Ref teacher) {
        static CourseCard of(Course c) {
            return new CourseCard(c.getId(), c.getTitle(), c.getDescription(),
                    new Ref(c.getCategory().getId(), c.getCategory().getName()),
                    new Ref(c.getTeacher().getId(), c.getTeacher().getName()));
        }
    }
    public record MaterialView(long id, String title, String url) {}
    public record AssignmentView(long id, String title, String description, int maxScore) {
        static AssignmentView of(Assignment a) {
            return new AssignmentView(a.getId(), a.getTitle(), a.getDescription(), a.getMaxScore());
        }
    }
    public record LessonView(long id, String title, String content, List<MaterialView> materials, List<AssignmentView> assignments) {
        static LessonView of(Lesson l) {
            return new LessonView(l.getId(), l.getTitle(), l.getContent(),
                    l.getMaterials().stream().map(m -> new MaterialView(m.getId(), m.getTitle(), m.getUrl())).toList(),
                    l.getAssignments().stream().map(AssignmentView::of).toList());
        }
    }
    public record ModuleView(long id, String title, List<LessonView> lessons) {
        static ModuleView of(CourseModule m) {
            return new ModuleView(m.getId(), m.getTitle(), m.getLessons().stream().map(LessonView::of).toList());
        }
    }
    public record Syllabus(CourseCard course, List<ModuleView> modules, List<Ref> quizzes) {}
    public record WorkView(long id, long assignmentId, long studentId, String content, Integer score, String feedback, Instant submittedAt) {
        static WorkView of(Submission s) {
            return new WorkView(s.getId(), s.getAssignment().getId(), s.getStudent().getId(),
                    s.getContent(), s.getScore(), s.getFeedback(), s.getSubmittedAt());
        }
    }
    public record QuestionView(long id, String prompt, List<Ref> options) {}
    public record QuizView(long id, String title, List<QuestionView> questions) {}
    public record Result(long id, long quizId, long studentId, int percent, Instant takenAt) {
        static Result of(QuizSubmission s) { return new Result(s.getId(), s.getQuiz().getId(), s.getStudent().getId(), s.getPercent(), s.getTakenAt()); }
    }
}
