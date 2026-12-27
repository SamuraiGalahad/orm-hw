package ru.praktikum.service;

import java.util.HashSet;
import java.util.List;
import ru.praktikum.domain.Question;

public final class QuizScoring {
    private QuizScoring() {}

    public static int percent(List<Question> questions, List<Long> selectedIds) {
        var selected = new HashSet<>(selectedIds);
        if (questions.isEmpty() || selectedIds.size() != questions.size() || selected.size() != selectedIds.size())
            throw Problem.invalid("Выберите по одному ответу на каждый вопрос");
        int correct = 0;
        for (var question : questions) {
            var answers = question.getOptions().stream().filter(o -> selected.contains(o.getId())).toList();
            if (answers.size() != 1) throw Problem.invalid("Вариант ответа не соответствует вопросу");
            if (answers.get(0).isCorrect()) correct++;
        }
        return Math.round(100f * correct / questions.size());
    }
}
