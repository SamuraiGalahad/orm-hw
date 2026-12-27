package ru.praktikum;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.praktikum.domain.*;
import ru.praktikum.service.*;

class QuizScoringTest {
    private Question question(long firstId) {
        AnswerOption correct = mock(AnswerOption.class);
        when(correct.getId()).thenReturn(firstId);
        when(correct.isCorrect()).thenReturn(true);
        AnswerOption wrong = mock(AnswerOption.class);
        when(wrong.getId()).thenReturn(firstId + 1);
        return new Question().setOptions(List.of(correct, wrong));
    }

    private final List<Question> questions = List.of(question(1), question(3), question(5));

    @Test void perfect() { assertThat(QuizScoring.percent(questions, List.of(5L, 1L, 3L))).isEqualTo(100); }
    @Test void partialRoundsToNearestPercent() { assertThat(QuizScoring.percent(questions, List.of(2L, 3L, 5L))).isEqualTo(67); }
    @Test void allWrong() { assertThat(QuizScoring.percent(questions, List.of(2L, 4L, 6L))).isZero(); }
    @Test void missingAnswer() { invalid(List.of(1L, 3L)); }
    @Test void duplicateOption() { invalid(List.of(1L, 1L, 5L)); }
    @Test void foreignOption() { invalid(List.of(1L, 3L, 99L)); }
    @Test void twoFromOneQuestion() { invalid(List.of(1L, 2L, 5L)); }

    private void invalid(List<Long> answers) {
        assertThatThrownBy(() -> QuizScoring.percent(questions, answers)).isInstanceOf(Problem.class);
    }
}
