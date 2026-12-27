package ru.praktikum.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.praktikum.domain.*;
import ru.praktikum.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class Homework {
    private final Directory directory;
    private final Registration registration;
    private final LessonRepository lessons;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;

    private void requireTeacher(Lesson lesson, long id) {
        if (lesson.getModule().getCourse().getTeacher().getId() != id)
            throw new Problem(HttpStatus.FORBIDDEN, "Доступно преподавателю этого курса");
    }

    public Views.AssignmentView create(long lessonId, Forms.Task data) {
        var lesson = lessons.findById(lessonId).orElseThrow(Problem::missing);
        requireTeacher(lesson, data.teacherId());
        var task = new Assignment().setLesson(lesson).setTitle(data.title())
                .setDescription(data.description()).setMaxScore(data.maxScore());
        return Views.AssignmentView.of(assignments.save(task));
    }

    public Views.WorkView submit(long id, Forms.Work data) {
        var task = assignments.findById(id).orElseThrow(Problem::missing);
        var student = registration.participant(task.getLesson().getModule().getCourse().getId(), data.studentId());
        return Views.WorkView.of(submissions.save(new Submission().setAssignment(task).setStudent(student).setContent(data.content())));
    }

    public Views.WorkView grade(long id, Forms.Grade data) {
        var work = submissions.findById(id).orElseThrow(Problem::missing);
        var task = work.getAssignment();
        requireTeacher(task.getLesson(), data.teacherId());
        if (data.score() < 0 || data.score() > task.getMaxScore()) throw Problem.invalid("Оценка вне диапазона задания");
        return Views.WorkView.of(work.setScore(data.score()).setFeedback(data.feedback()));
    }

    public List<Views.WorkView> byTask(long id) {
        assignments.findById(id).orElseThrow(Problem::missing);
        return submissions.findByAssignmentIdOrderById(id).stream().map(Views.WorkView::of).toList();
    }

    public List<Views.WorkView> byStudent(long id) {
        directory.user(id);
        return submissions.findByStudentIdOrderById(id).stream().map(Views.WorkView::of).toList();
    }
}
