# Практикум

Учебная платформа на Java 17, Spring Boot 3.4, Hibernate и PostgreSQL. Преподаватель составляет программу курса и проверяет задания. Студент записывается на курс, читает уроки, отправляет решение и проходит тест. Для студента есть веб-интерфейс на русском языке. Управление контентом и оценивание доступны через REST API.

## Запуск через Docker Compose

Из корня проекта выполните команды в терминале macOS или Linux с установленным Docker и Compose v2. Первая команда создаёт локальный пароль БД для первого запуска.

```sh
test -f .env || echo "DB_PASSWORD=$(openssl rand -hex 24)" > .env
docker compose up --build -d
```

Откройте [каталог курсов](http://localhost:8080). При занятом порте укажите в файле `.env` другую строку `APP_PORT=8081` или `DB_PORT=5434`. Посмотреть журнал можно командой `docker compose logs app`, остановить приложение и базу — `docker compose down`. Данные между запусками сохраняются в томе `course-data`.

## Сценарий для демонстрации

1. Откройте курс «Моделирование данных». В шапке выбран демостудент Илья Волков. Из программы доступны текст урока и ссылка на материал.
2. Нажмите «Записаться на курс». В задании «Схема библиотеки» введите решение и отправьте его. Появится статус «На проверке».
3. Ответьте на вопрос викторины. Результат сохраняется в процентах. Каждое повторное прохождение создаёт отдельную попытку.
4. Чтобы проверить решение, получите идентификаторы преподавателя, задания и отправленной работы запросами ниже. Подставьте свои значения в переменные. На чистой демобазе первые три значения обычно равны 1.

```sh
API=http://localhost:8080/api
curl "$API/courses"
COURSE=1
curl "$API/courses/$COURSE"   # course.teacher.id и modules[].lessons[].assignments[].id
TASK=1
curl "$API/assignments/$TASK/submissions"
WORK=1
TEACHER=1
curl -X PUT "$API/submissions/$WORK/grade" -H 'Content-Type: application/json' \
  -d "{\"teacherId\":$TEACHER,\"score\":9,\"feedback\":\"Связь описана верно\"}"
```

Обновите страницу студента, чтобы увидеть оценку и комментарий. После отписки работа и история попыток сохраняются. При повторной записи они снова отображаются в интерфейсе.

## Запуск с локальной PostgreSQL

Потребуются JDK 17+, Maven 3.9 и доступная БД PostgreSQL. Maven скачивает Java-библиотеки из Maven Central. Создайте пустую базу и пользователя, которому принадлежит схема, или поднимите только БД командой `docker compose up -d db` после создания `.env`.

```sh
# Для базы из Compose используйте пароль из .env
set -a
. ./.env
set +a
export DB_URL="jdbc:postgresql://localhost:${DB_PORT:-5432}/praktikum"
export DB_USER=praktikum
mvn spring-boot:run
```

Для своей БД задайте `DB_URL`, `DB_USER`, `DB_PASSWORD` в окружении. Профиль по умолчанию `dev` обновляет схему и при пустой таблице пользователей создаёт преподавателя, студента, курс, модуль, урок, материал, задание и тест. Инициализация выполняется в одной транзакции. Профиль `test` задаёт отдельный источник данных. Файл `.env` исключён из Git.

## Структура проекта и модель

| Пакет или каталог | Ответственность |
| --- | --- |
| `domain` | 16 JPA-сущностей, перечисление ролей, общий первичный ключ |
| `repository` | Spring Data JpaRepository для каждой сущности, CRUD и выборки по связям |
| `service` | Транзакции, правила записи, проверка ролей и оценок, расчёт результата, DTO запросов и ответов |
| `web` | REST-контроллеры, Bean Validation и единый формат ошибок |
| `resources/static` | Каталог и кабинет студента на HTML, CSS и JavaScript |
| `src/test` | Интеграционные проверки Spring и модульные проверки расчёта балла |
| `.github/workflows` | Проверка кода, сборка, прогоны тестов и сборка Docker-образа |

| Часть модели | Сущности и связи |
| --- | --- |
| Участники | User хранит имя, уникальный email и роль. Profile связан с User один к одному |
| Каталог | Course принадлежит Category и преподавателю User. У Course и Tag связь многие ко многим через course_tag |
| Программа | Course → CourseModule → Lesson. Каждый урок может иметь несколько Material и Assignment |
| Обучение | Enrollment связывает Course и User, хранит дату. CourseReview связывает студента с курсом и хранит отзыв |
| Домашние работы | Submission относится к Assignment и студенту, содержит текст, время, оценку и комментарий |
| Тестирование | Quiz относится к Course. Question принадлежит Quiz, AnswerOption принадлежит Question. QuizSubmission хранит студента, тест, дату и процент |

Коллекции загружаются лениво. `open-in-view=false`. Сервис формирует DTO программы курса внутри транзакции. Интеграционный тест `detachedCollectionAndSyllabus` воспроизводит LazyInitializationException при обращении к коллекции после закрытия сессии и проверяет чтение через сервис.

При удалении курса каскад охватывает его модули, уроки, материалы и задания. Записи студентов, отзывы, тесты и сданные работы защищены внешними ключами. При конфликте транзакция откатывается целиком. Уникальные ограничения на пары «курс + студент» и «задание + студент» действуют также при параллельных запросах. Профили, отзывы и теги доступны для CRUD через соответствующие репозитории.

## REST API

Все пути ниже указаны относительно `/api`. Для запросов с телом передавайте JSON и заголовок `Content-Type: application/json`. При создании сервер возвращает 201 и объект с `id`, при удалении — 204, при чтении и обновлении — 200.

| Метод | Путь | Тело |
| --- | --- | --- |
| POST | `/users` | Account |
| GET | `/users` | — |
| POST | `/categories` | Name |
| GET | `/categories` | — |
| POST | `/courses` | CourseData |
| GET | `/courses` | — |
| GET | `/courses/{id}` | — |
| PUT | `/courses/{id}` | CourseData |
| DELETE | `/courses/{id}` | — |
| POST | `/courses/{id}/modules` | Name |
| POST | `/modules/{id}/lessons` | LessonData |
| POST | `/lessons/{id}/materials` | Resource |
| POST | `/courses/{id}/students/{studentId}` | — |
| DELETE | `/courses/{id}/students/{studentId}` | — |
| GET | `/courses/{id}/students` | — |
| GET | `/users/{id}/courses` | — |
| POST | `/lessons/{id}/assignments` | Task |
| POST | `/assignments/{id}/submissions` | Work |
| PUT | `/submissions/{id}/grade` | Grade |
| GET | `/assignments/{id}/submissions` | — |
| GET | `/users/{id}/submissions` | — |
| POST | `/courses/{id}/quizzes` | Exam |
| GET | `/quizzes/{id}` | — |
| POST | `/quizzes/{id}/results` | Attempt |
| GET | `/courses/{id}/results` | — |
| GET | `/users/{id}/results` | — |
| GET | `/quizzes/{id}/students/{studentId}/results` | — |

### Тела запросов

Числа в примерах обозначают идентификаторы записей. Получите их из ответа сервера при создании или через каталог, программу курса и список пользователей.

| Тип | Пример JSON |
| --- | --- |
| Account | `{"name":"Ася","email":"asya@example.org","role":"STUDENT"}` |
| Name | `{"name":"Проектирование"}` |
| CourseData | `{"title":"SQL","description":"Основы запросов","teacherId":1,"categoryId":1}` |
| LessonData | `{"title":"Соединение таблиц","content":"Свяжем курс с категорией по внешнему ключу."}` |
| Resource | `{"title":"Справочник","url":"https://www.postgresql.org/docs/"}` |
| Task | `{"teacherId":1,"title":"Запрос","description":"Выберите все курсы","maxScore":10}` |
| Work | `{"studentId":2,"content":"SELECT * FROM course"}` |
| Grade | `{"teacherId":1,"score":8,"feedback":"Запрос работает"}` |
| Exam | `{"title":"SQL","questions":[{"prompt":"Какая команда читает строки?","options":[{"label":"SELECT","correct":true},{"label":"INSERT","correct":false}]}]}` |
| Attempt | `{"studentId":2,"optionIds":[1]}` |

В каждом вопросе ровно один правильный вариант. Студент получает ID и текст вариантов. Сервер проверяет принадлежность выбранных ID вопросам, вычисляет процент, округляя до целого, и сохраняет результат. Оценку домашней работы выставляет преподаватель курса в диапазоне от нуля до максимума задания.

Ошибки содержат поле `error`. Для некорректных полей формы ответ также содержит `fields`. Примеры кодов HTTP — 400 для неверного формата или оценки, 403 для сдачи без записи или проверки чужого курса, 404 для отсутствующего объекта, 409 для дубликата или удаления используемой записи. Роли и идентификаторы в этой учебной версии передаются клиентом. Вход по паролю и подтверждение личности пользователя в проект не входят.

## Тестирование

```sh
mvn verify
```

По умолчанию тесты поднимают Spring-контекст с отдельной H2 в режиме совместимости с PostgreSQL. Для проверки на PostgreSQL укажите **отдельную пустую тестовую базу**. Профиль test использует `create-drop` и пересоздаёт таблицы.

```sh
TEST_DB_URL=jdbc:postgresql://localhost:5432/praktikum_test \
TEST_DB_USER=praktikum TEST_DB_PASSWORD="$DB_PASSWORD" mvn verify
```

В проекте 14 интеграционных и 7 модульных тестов. Они проверяют CRUD курса, каскады, откат при зависимостях, ленивую загрузку, профиль и теги, запись и отписку, запрет повторной сдачи, оценивание, прохождение теста, выборки результатов, валидацию и HTTP-ошибки. Отчёты Maven находятся в `target/surefire-reports`.

GitHub Actions запускает Checkstyle, выполняет тесты на H2 и PostgreSQL и собирает Docker-образ при push и pull request. Локальная команда для проверки стиля:

```sh
mvn org.apache.maven.plugins:maven-checkstyle-plugin:3.5.0:check -Dcheckstyle.config.location=config/checkstyle.xml
```
