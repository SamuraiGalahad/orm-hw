package ru.praktikum.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.praktikum.domain.*;
import ru.praktikum.repository.EnrollmentRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class Registration {
    private final Directory directory;
    private final EnrollmentRepository enrollments;

    public Views.Ref enroll(long courseId, long studentId) {
        var course = directory.course(courseId);
        var student = directory.withRole(studentId, Role.STUDENT);
        var entry = enrollments.save(new Enrollment().setCourse(course).setStudent(student));
        return new Views.Ref(entry.getId(), student.getName());
    }

    public void cancel(long courseId, long studentId) {
        enrollments.delete(enrollments.findByCourseIdAndStudentId(courseId, studentId).orElseThrow(Problem::missing));
    }

    User participant(long courseId, long studentId) {
        var student = directory.withRole(studentId, Role.STUDENT);
        if (!enrollments.existsByCourseIdAndStudentId(courseId, studentId))
            throw new Problem(HttpStatus.FORBIDDEN, "Сначала запишитесь на курс");
        return student;
    }

    public List<Views.CourseCard> courses(long id) {
        directory.user(id);
        return enrollments.findByStudentIdOrderById(id).stream().map(e -> Views.CourseCard.of(e.getCourse())).toList();
    }

    public List<Views.Account> students(long id) {
        directory.course(id);
        return enrollments.findByCourseIdOrderById(id).stream().map(e -> Views.Account.of(e.getStudent())).toList();
    }
}
