package ru.praktikum.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ru.praktikum.domain.Role;
import java.util.List;

public final class Forms {
    private Forms() {}

    public record Name(@NotBlank @Size(max = 200) String name) {}
    public record Account(@NotBlank @Size(max = 200) String name, @NotBlank @Email @Size(max = 254) String email, @NotNull Role role) {}
    public record CourseData(@NotBlank @Size(max = 200) String title, @NotNull String description,
                             @Positive long teacherId, @Positive long categoryId) {}
    public record LessonData(@NotBlank @Size(max = 200) String title, @NotBlank String content) {}
    public record Resource(@NotBlank @Size(max = 200) String title, @NotBlank @Pattern(regexp = "https?://[^\\s]+") String url) {}
    public record Task(@Positive long teacherId, @NotBlank @Size(max = 200) String title,
                       @NotBlank String description, @Min(1) @Max(1000) int maxScore) {}
    public record Work(@Positive long studentId, @NotBlank String content) {}
    public record Grade(@Positive long teacherId, @NotNull @PositiveOrZero Integer score, @NotNull String feedback) {}
    public record Option(@NotBlank String label, boolean correct) {}
    public record Item(@NotBlank String prompt, @NotNull @Size(min = 2, max = 20) List<@NotNull @Valid Option> options) {}
    public record Exam(@NotBlank @Size(max = 200) String title,
                       @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> questions) {}
    public record Attempt(@Positive long studentId, @NotEmpty List<@NotNull @Positive Long> optionIds) {}
}
