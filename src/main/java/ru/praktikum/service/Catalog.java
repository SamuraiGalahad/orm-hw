package ru.praktikum.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.praktikum.domain.*;
import ru.praktikum.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class Catalog {
    private final Directory directory;
    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final MaterialRepository materials;
    private final QuizRepository quizzes;

    private Views.CourseCard save(Course course, Forms.CourseData data) {
        course.setTitle(data.title().strip()).setDescription(data.description())
                .setTeacher(directory.withRole(data.teacherId(), Role.TEACHER)).setCategory(directory.category(data.categoryId()));
        return Views.CourseCard.of(courses.save(course));
    }

    public Views.CourseCard create(Forms.CourseData data) { return save(new Course(), data); }
    public Views.CourseCard edit(long id, Forms.CourseData data) { return save(directory.course(id), data); }
    public void delete(long id) { courses.delete(directory.course(id)); }

    @Transactional(readOnly = true)
    public List<Views.CourseCard> list() {
        return courses.findAllByOrderByIdAsc().stream().map(Views.CourseCard::of).toList();
    }

    @Transactional(readOnly = true)
    public Views.Syllabus syllabus(long id) {
        var c = directory.course(id);
        return new Views.Syllabus(Views.CourseCard.of(c), c.getModules().stream().map(Views.ModuleView::of).toList(),
                quizzes.findByCourseIdOrderById(id).stream().map(q -> new Views.Ref(q.getId(), q.getTitle())).toList());
    }

    public Views.Ref addModule(long id, Forms.Name data) {
        var module = modules.save(new CourseModule().setCourse(directory.course(id)).setTitle(data.name()));
        return new Views.Ref(module.getId(), module.getTitle());
    }

    public Views.LessonView addLesson(long id, Forms.LessonData data) {
        var module = modules.findById(id).orElseThrow(Problem::missing);
        return Views.LessonView.of(lessons.save(new Lesson().setModule(module).setTitle(data.title()).setContent(data.content())));
    }

    public Views.MaterialView addMaterial(long id, Forms.Resource data) {
        var lesson = lessons.findById(id).orElseThrow(Problem::missing);
        var m = materials.save(new Material().setLesson(lesson).setTitle(data.title()).setUrl(data.url()));
        return new Views.MaterialView(m.getId(), m.getTitle(), m.getUrl());
    }
}
