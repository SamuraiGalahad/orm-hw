package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
