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
public class Exams {
    private final Directory directory;
    private final Registration registration;
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository results;

    public Views.Ref create(long courseId, Forms.Exam data) {
        var quiz = new Quiz().setCourse(directory.course(courseId)).setTitle(data.title());
        for (var item : data.questions()) {
            if (item.options().stream().filter(Forms.Option::correct).count() != 1)
                throw Problem.invalid("У вопроса должен быть один правильный ответ");
            var question = new Question().setQuiz(quiz).setPrompt(item.prompt());
            for (var option : item.options()) {
                question.getOptions().add(new AnswerOption().setQuestion(question).setLabel(option.label()).setCorrect(option.correct()));
            }
            quiz.getQuestions().add(question);
        }
        quizzes.save(quiz);
        return new Views.Ref(quiz.getId(), quiz.getTitle());
    }

    private Quiz quiz(long id) { return quizzes.findById(id).orElseThrow(Problem::missing); }

    public Views.QuizView show(long id) {
        var quiz = quiz(id);
        return new Views.QuizView(id, quiz.getTitle(), quiz.getQuestions().stream()
                .map(q -> new Views.QuestionView(q.getId(), q.getPrompt(), q.getOptions().stream()
                        .map(o -> new Views.Ref(o.getId(), o.getLabel())).toList())).toList());
    }

    public Views.Result take(long id, Forms.Attempt data) {
        var quiz = quiz(id);
        var student = registration.participant(quiz.getCourse().getId(), data.studentId());
        int percent = QuizScoring.percent(quiz.getQuestions(), data.optionIds());
        return Views.Result.of(results.save(new QuizSubmission().setQuiz(quiz).setStudent(student).setPercent(percent)));
    }

    public List<Views.Result> byCourse(long id) {
        directory.course(id);
        return results.findByQuizCourseIdOrderById(id).stream().map(Views.Result::of).toList();
    }

    public List<Views.Result> byStudent(long id) {
        directory.user(id);
        return results.findByStudentIdOrderById(id).stream().map(Views.Result::of).toList();
    }

    public List<Views.Result> history(long id, long studentId) {
        quiz(id);
        directory.user(studentId);
        return results.findByQuizIdAndStudentIdOrderById(id, studentId).stream().map(Views.Result::of).toList();
    }
}
