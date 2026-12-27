package ru.praktikum;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import ru.praktikum.domain.*;
import ru.praktikum.repository.*;
import ru.praktikum.service.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlatformIntegrationTest {
    @Autowired Directory directory;
    @Autowired Catalog catalog;
    @Autowired Registration registration;
    @Autowired Homework homework;
    @Autowired Exams exams;
    @Autowired CourseRepository courses;
    @Autowired LessonRepository lessons;
    @Autowired ProfileRepository profiles;
    @Autowired TagRepository tags;
    @Autowired UserRepository users;
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired TransactionTemplate tx;
    long teacher, student, category, course, lesson, task;

    @BeforeEach void setup() {
        String unique = UUID.randomUUID().toString();
        teacher = directory.register(new Forms.Account("Преподаватель", unique + "t@example.org", Role.TEACHER)).id();
        student = directory.register(new Forms.Account("Студент", unique + "s@example.org", Role.STUDENT)).id();
        category = directory.addCategory(new Forms.Name(unique)).id();
        course = catalog.create(courseData("Java")).id();
        long module = catalog.addModule(course, new Forms.Name("Основы")).id();
        lesson = catalog.addLesson(module, new Forms.LessonData("Урок", "Материал")).id();
        task = homework.create(lesson, new Forms.Task(teacher, "Задание", "Подготовьте ответ", 10)).id();
    }

    private Forms.CourseData courseData(String title) { return new Forms.CourseData(title, "Описание", teacher, category); }

    @Test void courseCrudAndCascade() {
        catalog.edit(course, courseData("SQL"));
        assertThat(catalog.syllabus(course).course().title()).isEqualTo("SQL");
        catalog.delete(course);
        assertThat(courses.existsById(course)).isFalse();
        assertThat(lessons.existsById(lesson)).isFalse();
    }

    @Test void detachedCollectionAndSyllabus() {
        var detached = courses.findById(course).orElseThrow();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
        catalog.addMaterial(lesson, new Forms.Resource("Справка", "https://example.org/guide"));
        var view = catalog.syllabus(course).modules().get(0).lessons().get(0);
        assertThat(view.materials().get(0).title()).isEqualTo("Справка");
        assertThat(view.assignments().get(0).id()).isEqualTo(task);
    }

    @Test void profileAndTagsRoundTrip() {
        long profile = tx.execute(s -> {
            var c = courses.findById(course).orElseThrow();
            c.getTags().add(tags.save(new Tag().setName(UUID.randomUUID().toString())));
            return profiles.save(new Profile().setUser(users.getReferenceById(student)).setBio("Биография")).getId();
        });
        tx.executeWithoutResult(s -> {
            assertThat(courses.findById(course).orElseThrow().getTags()).hasSize(1);
            assertThat(profiles.findById(profile).orElseThrow().getUser().getId()).isEqualTo(student);
        });
    }

    @Test void enrollmentListsAndCancellation() {
        registration.enroll(course, student);
        assertThat(registration.students(course)).extracting(Views.Account::id).containsExactly(student);
        assertThat(registration.courses(student)).extracting(Views.CourseCard::id).containsExactly(course);
        registration.cancel(course, student);
        assertThat(registration.courses(student)).isEmpty();
    }

    @Test void duplicateEnrollmentReturnsConflict() throws Exception {
        String path = "/api/courses/" + course + "/students/" + student;
        http.perform(post(path)).andExpect(status().isCreated());
        http.perform(post(path)).andExpect(status().isConflict());
    }

    @Test void enrolledCourseDeletionRollsBack() {
        registration.enroll(course, student);
        assertThatThrownBy(() -> catalog.delete(course)).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(lessons.existsById(lesson)).isTrue();
    }

    @Test void teacherCannotEnroll() {
        assertThatThrownBy(() -> registration.enroll(course, teacher)).isInstanceOf(Problem.class);
    }

    @Test void homeworkSubmissionAndGrade() {
        registration.enroll(course, student);
        long id = homework.submit(task, new Forms.Work(student, "Решение")).id();
        assertThat(homework.byTask(task).get(0).score()).isNull();
        homework.grade(id, new Forms.Grade(teacher, 8, "Верно"));
        assertThat(homework.byStudent(student).get(0).score()).isEqualTo(8);
        assertThatThrownBy(() -> homework.submit(task, new Forms.Work(student, "Ещё раз")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test void gradeRequiresOwnerAndValidScore() {
        registration.enroll(course, student);
        long id = homework.submit(task, new Forms.Work(student, "Ответ")).id();
        assertThatThrownBy(() -> homework.grade(id, new Forms.Grade(student, 1, ""))).isInstanceOf(Problem.class);
        assertThatThrownBy(() -> homework.grade(id, new Forms.Grade(teacher, 11, ""))).isInstanceOf(Problem.class);
        assertThat(homework.byTask(task).get(0).score()).isNull();
    }

    @Test void submissionRequiresEnrollment() {
        assertThatThrownBy(() -> homework.submit(task, new Forms.Work(student, "Ответ"))).isInstanceOf(Problem.class);
    }

    @Test void quizCascadeAndResultHistory() throws Exception {
        long quiz = exams.create(course, new Forms.Exam("Экзамен", List.of(new Forms.Item("2 + 2?",
                List.of(new Forms.Option("3", false), new Forms.Option("4", true)))))).id();
        registration.enroll(course, student);
        var question = exams.show(quiz).questions().get(0);
        var answer = new Forms.Attempt(student, List.of(question.options().get(1).id()));
        http.perform(get("/api/quizzes/" + quiz)).andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
        http.perform(post("/api/quizzes/" + quiz + "/results").contentType("application/json")
                .content(json.writeValueAsString(answer))).andExpect(status().isCreated()).andExpect(jsonPath("$.percent").value(100));
        assertThat(exams.byCourse(course)).extracting(Views.Result::studentId).containsExactly(student);
        assertThat(exams.byStudent(student)).extracting(Views.Result::quizId).containsExactly(quiz);
        assertThat(exams.history(quiz, student)).extracting(Views.Result::percent).containsExactly(100);
    }

    @Test void quizRequiresExactlyOneCorrectOption() {
        var question = new Forms.Item("Вопрос", List.of(new Forms.Option("А", true), new Forms.Option("Б", true)));
        assertThatThrownBy(() -> exams.create(course, new Forms.Exam("Тест", List.of(question)))).isInstanceOf(Problem.class);
    }

    @Test void missingCourseIs404() throws Exception {
        http.perform(get("/api/courses/999999999")).andExpect(status().isNotFound());
    }

    @Test void invalidEmailIs400() throws Exception {
        var account = new Forms.Account("Имя", "почта", Role.STUDENT);
        http.perform(post("/api/users").contentType("application/json").content(json.writeValueAsString(account)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields[0]").value("email"));
    }
}
