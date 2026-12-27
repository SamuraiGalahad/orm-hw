package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
}
