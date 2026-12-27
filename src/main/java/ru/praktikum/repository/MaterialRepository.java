package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {
}
