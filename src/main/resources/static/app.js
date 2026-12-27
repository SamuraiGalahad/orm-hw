const byId = id => document.getElementById(id);
const studentId = () => Number(byId('student').value);
let activeCourse;
let renderVersion = 0;

function el(tag, text, cls) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (cls) node.className = cls;
  return node;
}

async function api(path, method = 'GET', body) {
  const response = await fetch('/api/' + path, {
    method, headers: {'Content-Type': 'application/json'}, body: JSON.stringify(body)
  });
  if (!response.ok) throw new Error((await response.json()).error || 'Ошибка запроса');
  return response.status === 204 ? null : response.json();
}

function report(error) { byId('status').textContent = error.message; }
function action(label, callback) {
  const button = el('button', label);
  button.type = 'button';
  button.onclick = async () => {
    button.disabled = true;
    byId('status').textContent = '';
    try { await callback(); } catch (error) { report(error); }
    finally { button.disabled = false; }
  };
  return button;
}

function assignmentBox(task, submitted) {
  const box = el('form');
  box.append(el('h3', task.title), el('p', task.description));
  if (submitted) {
    box.append(el('p', 'Ваш ответ · ' + submitted.content));
    box.append(el('strong', submitted.score === null ? 'На проверке' :
      'Оценка ' + submitted.score + ' / ' + task.maxScore + ' · ' + submitted.feedback));
  } else {
    const answer = el('textarea');
    answer.required = true;
    answer.setAttribute('aria-label', 'Решение задания');
    const send = el('button', 'Отправить решение');
    box.append(answer, send);
    box.onsubmit = async event => {
      event.preventDefault();
      send.disabled = true;
      try {
        await api('assignments/' + task.id + '/submissions', 'POST', {studentId: studentId(), content: answer.value});
        await openCourse(activeCourse);
      } catch (error) { report(error); } finally { send.disabled = false; }
    };
  }
  return box;
}

async function quizBox(ref) {
  const [quiz, history] = await Promise.all([
    api('quizzes/' + ref.id), api('quizzes/' + ref.id + '/students/' + studentId() + '/results')
  ]);
  const form = el('form');
  form.append(el('h3', quiz.title));
  if (history.length) form.append(el('p', 'Последний результат · ' + history.at(-1).percent + '%'));
  for (const question of quiz.questions) {
    const group = el('fieldset');
    group.append(el('legend', question.prompt));
    for (const opt of question.options) {
      const label = el('label');
      const input = el('input');
      Object.assign(input, {type: 'radio', name: String(question.id), value: String(opt.id), required: true});
      label.append(input, ' ' + opt.name);
      group.append(label);
    }
    form.append(group);
  }
  const submit = el('button', 'Проверить ответы');
  form.append(submit);
  form.onsubmit = async event => {
    event.preventDefault();
    submit.disabled = true;
    try {
      await api('quizzes/' + ref.id + '/results', 'POST', {
        studentId: studentId(), optionIds: Array.from(new FormData(form).values(), Number)
      });
      await openCourse(activeCourse);
    } catch (error) { report(error); } finally { submit.disabled = false; }
  };
  return form;
}

async function openCourse(id) {
  const version = ++renderVersion;
  activeCourse = id;
  byId('status').textContent = '';
  byId('detail').textContent = 'Загружаем курс…';
  for (const item of byId('courses').children) item.setAttribute('aria-current', String(Number(item.dataset.id) === id));
  const student = studentId();
  const [data, enrolledCourses, works] = await Promise.all([
    api('courses/' + id), student ? api('users/' + student + '/courses') : [],
    student ? api('users/' + student + '/submissions') : []
  ]);
  if (version !== renderVersion) return;
  const enrolled = enrolledCourses.some(c => c.id === id);
  const course = data.course;
  const fragment = document.createDocumentFragment();
  const hero = el('div', undefined, 'hero');
  hero.append(el('small', course.category.name), el('h1', course.title), el('p', course.description),
    el('p', 'Преподаватель · ' + course.teacher.name));
  if (student) hero.append(action(enrolled ? 'Отписаться от курса' : 'Записаться на курс', async () => {
    await api('courses/' + id + '/students/' + student, enrolled ? 'DELETE' : 'POST');
    await openCourse(id);
  }));
  fragment.append(hero, el('h2', 'Программа курса'));
  for (const mod of data.modules) {
    const section = el('section');
    section.append(el('h3', mod.title));
    for (const lesson of mod.lessons) {
      const details = el('details');
      details.open = true;
      details.append(el('summary', lesson.title), el('p', lesson.content));
      for (const m of lesson.materials) {
        const link = el('a', m.title);
        link.href = m.url;
        details.append(link, el('br'));
      }
      if (enrolled) for (const task of lesson.assignments)
        details.append(assignmentBox(task, works.find(s => s.assignmentId === task.id)));
      section.append(details);
    }
    fragment.append(section);
  }
  if (enrolled && data.quizzes.length) fragment.append(el('h2', 'Тесты'), ...await Promise.all(data.quizzes.map(quizBox)));
  if (version === renderVersion) byId('detail').replaceChildren(fragment);
}

async function init() {
  const [accounts, courses] = await Promise.all([api('users'), api('courses')]);
  for (const student of accounts.filter(u => u.role === 'STUDENT')) {
    byId('student').add(new Option(student.name, student.id));
  }
  for (const course of courses) {
    const button = action(course.title, () => openCourse(course.id));
    button.dataset.id = course.id;
    byId('courses').append(button);
  }
  byId('student').onchange = () => openCourse(activeCourse).catch(report);
  if (courses.length) await openCourse(courses[0].id);
  else byId('detail').textContent = 'Каталог пока пуст.';
}
init().catch(report);
