package ru.praktikum.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.praktikum.domain.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
