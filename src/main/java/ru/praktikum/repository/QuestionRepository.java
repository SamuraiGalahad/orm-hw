package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
}
