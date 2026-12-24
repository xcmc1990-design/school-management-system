// The web page of the School Management System.
// It only shows data and sends requests. All school rules are checked by the server.
'use strict';

const MARK_TYPES = { HOMEWORK: 'Homework', TEST: 'Test', EXAM: 'Exam' };
const MAX_SEATS_AS_SQUARES = 20;

const elements = Object.fromEntries(
  ['navigation', 'page-title', 'search', 'add-button', 'content', 'dialog', 'message']
    .map((id) => [id, document.getElementById(id)]));
let messageTimer;
let loadNumber = 0;
let counts = {};

const fullName = (person) => `${person.firstName} ${person.lastName}`;
const fetchAll = (...names) => Promise.all(names.map((name) => request('GET', name)));

/** Describes every table: its columns, form fields and texts. */
const SECTIONS = {
  students: {
    title: 'Students',
    one: 'student',
    name: fullName,
    columns: [
      ['Name', fullName, 'strong'],
      ['Grade', (student) => student.gradeLevel, 'number'],
    ],
    fields: async () => [
      { name: 'firstName', label: 'First name', maxLength: 50 },
      { name: 'lastName', label: 'Last name', maxLength: 50 },
      { name: 'gradeLevel', label: 'Grade (1-12)', type: 'number', min: 1, max: 12 },
    ],
    extraAction: ['Report card', (student) => showReportCard(student.id)],
    deleteNote: 'All enrollments and marks of this student will be deleted too.',
  },
  teachers: {
    title: 'Teachers',
    one: 'teacher',
    name: fullName,
    columns: [
      ['Name', fullName, 'strong'],
      ['Subject', (teacher) => teacher.subject],
    ],
    fields: async () => [
      { name: 'firstName', label: 'First name', maxLength: 50 },
      { name: 'lastName', label: 'Last name', maxLength: 50 },
      { name: 'subject', label: 'Subject', maxLength: 50 },
    ],
  },
  courses: {
    title: 'Courses',
    one: 'course',
    name: (course) => course.title,
    columns: [
      ['Course', (course) => course.title, 'strong'],
      ['Teacher', (course) => course.teacher],
      ['Places', createSeats],
    ],
    fields: async () => {
      const [teachers] = await fetchAll('teachers');
      return [
        { name: 'title', label: 'Title', maxLength: 50 },
        {
          name: 'teacherId',
          label: 'Teacher',
          options: teachers.map((teacher) => [teacher.id, `${fullName(teacher)}, ${teacher.subject}`]),
        },
        { name: 'capacity', label: 'Places (1-100)', type: 'number', min: 1, max: 100 },
      ];
    },
  },
  enrollments: {
    title: 'Enrollments',
    one: 'enrollment',
    addText: 'Enroll student',
    name: (enrollment) => `${enrollment.student} in ${enrollment.course}`,
    columns: [
      ['Student', (enrollment) => enrollment.student, 'strong'],
      ['Course', (enrollment) => enrollment.course],
    ],
    fields: async () => {
      const [students, courses] = await fetchAll('students', 'courses');
      return [
        {
          name: 'studentId',
          label: 'Student',
          options: students.map((student) => [student.id, `${fullName(student)}, grade ${student.gradeLevel}`]),
        },
        {
          name: 'courseId',
          label: 'Course',
          options: courses.map((course) => {
            const free = course.capacity - course.enrolled;
            return [course.id, `${course.title} (${free > 0 ? `${free} free` : 'full'})`, free <= 0];
          }),
        },
      ];
    },
    readOnly: true,
    deleteNote: 'The marks of this enrollment will be deleted too.',
  },
  marks: {
    title: 'Marks',
    one: 'mark',
    name: (mark) => `${mark.student}, ${mark.course}, ${MARK_TYPES[mark.type]}: ${mark.score}`,
    columns: [
      ['Student', (mark) => mark.student, 'strong'],
      ['Course', (mark) => mark.course],
      ['Type', (mark) => MARK_TYPES[mark.type]],
      ['Score', (mark) => mark.score, 'number'],
    ],
    fields: async (mark) => {
      const fields = [
        { name: 'type', label: 'Type', options: Object.entries(MARK_TYPES) },
        { name: 'score', label: 'Score (0-100)', type: 'number', min: 0, max: 100 },
      ];
      if (!mark) {
        const [enrollments] = await fetchAll('enrollments');
        fields.unshift({
          name: 'enrollmentId',
          label: 'Student and course',
          options: enrollments.map((item) => [item.id, `${item.student}, ${item.course}`]),
        });
      }
      return fields;
    },
  },
};

// ---------- Requests ----------

async function request(method, path, body) {
  let response;
  try {
    response = await fetch(path, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : {},
      body: body && JSON.stringify(body),
    });
  } catch {
    throw new Error('The server does not answer. Check that Tomcat is running.');
  }
  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    throw new Error(`The server sent an unexpected answer (${response.status}).`);
  }
  if (!response.ok) {
    throw new Error(data?.error ?? `The request failed (${response.status}).`);
  }
  return data;
}

// ---------- Building the page ----------

/** Creates an element. Text is added as text, so names can never run as HTML. */
function create(tag, properties = {}, ...children) {
  const element = Object.assign(document.createElement(tag), properties);
  element.append(...children.filter((child) => child !== null && child !== undefined)
    .map((child) => (child instanceof Node ? child : String(child))));
  return element;
}

function createButton(text, className, onClick) {
  return create('button', { type: 'button', className, onclick: onClick }, text);
}

function createSeats(course) {
  const seats = create('div', {
    className: course.enrolled >= course.capacity ? 'seats full' : 'seats',
  });
  if (course.capacity <= MAX_SEATS_AS_SQUARES) {
    for (let i = 0; i < course.capacity; i += 1) {
      seats.append(create('span', { className: i < course.enrolled ? 'seat taken' : 'seat' }));
    }
  }
  seats.append(create('span', { className: 'seats-text' },
    `${course.enrolled} of ${course.capacity} taken`));
  return seats;
}

function createTable(section, path, items) {
  const heads = section.columns.map(([title, , className = '']) =>
    create('th', { className, scope: 'col' }, title));
  heads.push(create('th', { className: 'actions', scope: 'col' }, 'Actions'));

  const rows = items.map((item) => {
    const cells = section.columns.map(([, value, className = '']) =>
      create('td', { className }, value(item)));
    const actions = create('td', { className: 'actions' });
    if (section.extraAction) {
      const [text, action] = section.extraAction;
      actions.append(createButton(text, 'text-button', () => run(() => action(item))));
    }
    if (!section.readOnly) {
      actions.append(createButton('Edit', 'text-button', () => run(() => showForm(section, path, item))));
    }
    actions.append(createButton('Delete', 'text-button danger', () => confirmDelete(section, path, item)));
    return create('tr', {}, ...cells, actions);
  });
  return create('div', { className: 'panel table-wrap' },
    create('table', {}, create('thead', {}, create('tr', {}, ...heads)),
      create('tbody', {}, ...rows)));
}

function createOverview(ranking, courses) {
  const places = ranking.map((item, index) => {
    const bar = create('span');
    bar.style.width = `${item.average}%`;
    return create('li', {},
      create('span', { className: 'place' }, index + 1),
      createButton(item.student, 'text-button', () => run(() => showReportCard(item.studentId))),
      create('div', { className: 'bar' }, bar),
      create('span', { className: 'number strong' }, item.average.toFixed(1)));
  });
  const courseRows = courses.map((course) => create('div', { className: 'course' },
    create('div', { className: 'course-title' },
      create('span', { className: 'strong' }, course.title),
      create('small', {}, course.teacher)),
    createSeats(course)));
  return create('div', { className: 'overview' },
    create('section', { className: 'panel' }, create('h2', {}, 'Student ranking'),
      places.length ? create('ol', { className: 'ranking' }, ...places)
        : create('p', { className: 'empty' }, 'Add marks to see the ranking.')),
    create('section', { className: 'panel' }, create('h2', {}, 'Places in courses'),
      ...(courseRows.length ? courseRows
        : [create('p', { className: 'empty' }, 'There are no courses yet.')])));
}

// ---------- Windows ----------

function openDialog(className, ...children) {
  elements.dialog.className = className;
  elements.dialog.replaceChildren(...children);
  if (!elements.dialog.open) {
    elements.dialog.showModal();
  }
}

function closeDialog() {
  elements.dialog.close();
}

function createField(field, item) {
  const value = item?.[field.name];
  let input;
  if (field.options) {
    input = create('select', { name: field.name, required: true },
      create('option', { value: '' }, 'Choose'),
      ...field.options.map(([id, text, disabled = false]) =>
        create('option', { value: id, disabled }, text)));
    input.value = value ?? '';
  } else {
    const { name, type = 'text', min, max, maxLength } = field;
    input = create('input', { name, type, required: true, autocomplete: 'off', value: value ?? '' });
    if (type === 'number') {
      Object.assign(input, { min, max, step: 1 });
    } else {
      input.maxLength = maxLength;
    }
  }
  return create('label', {}, field.label, input);
}

async function showForm(section, path, item = null) {
  const fields = await section.fields(item);
  const error = create('p', { className: 'form-error', hidden: true });
  error.setAttribute('role', 'alert');
  const save = create('button', { type: 'submit', className: 'button' }, 'Save');
  const form = create('form', {},
    create('h2', {}, item ? `Edit ${section.one}` : section.addText ?? `Add ${section.one}`),
    error, ...fields.map((field) => createField(field, item)),
    create('div', { className: 'dialog-buttons' },
      createButton('Cancel', 'button secondary', closeDialog), save));

  form.onsubmit = async (event) => {
    event.preventDefault();
    const body = {};
    for (const field of fields) {
      const value = form.elements[field.name].value;
      const isNumber = field.type === 'number' || field.name.endsWith('Id');
      body[field.name] = isNumber ? Number(value) : value;
    }
    save.disabled = true;
    try {
      await request(item ? 'PUT' : 'POST', item ? `${path}/${item.id}` : path, body);
      closeDialog();
      showMessage('Saved');
      await load();
    } catch (exception) {
      // The server names JSON fields. People see the labels of the form instead.
      error.textContent = fields.reduce((text, field) =>
        text.replace(`"${field.name}"`, field.label), exception.message);
      error.hidden = false;
    } finally {
      save.disabled = false;
    }
  };
  openDialog('', form);
}

function confirmDelete(section, path, item) {
  const button = createButton('Delete', 'button danger', async () => {
    button.disabled = true;
    closeDialog();
    await run(async () => {
      await request('DELETE', `${path}/${item.id}`);
      showMessage('Deleted');
      await load();
    });
  });
  openDialog('', create('h2', {}, `Delete ${section.one}?`),
    create('p', { className: 'strong' }, section.name(item)),
    section.deleteNote ? create('p', {}, section.deleteNote) : '',
    create('div', { className: 'dialog-buttons' },
      createButton('Cancel', 'button secondary', closeDialog), button));
}

async function showReportCard(studentId) {
  const report = await request('GET', `reports/students/${studentId}`);
  const format = (average) => (average === null ? 'No marks' : average.toFixed(1));
  const rows = report.courses.map((course) => create('tr', {},
    create('td', {}, course.course),
    create('td', { className: 'number' }, course.marks),
    create('td', { className: 'number strong' }, format(course.average))));
  openDialog('wide',
    create('h2', {}, `Report card: ${report.student}`),
    create('p', { className: 'muted' }, `Grade ${report.gradeLevel}`),
    rows.length
      ? create('table', {}, create('thead', {}, create('tr', {},
        create('th', {}, 'Course'), create('th', { className: 'number' }, 'Marks'),
        create('th', { className: 'number' }, 'Average'))), create('tbody', {}, ...rows))
      : create('p', {}, 'This student is not enrolled in any course.'),
    create('div', { className: 'total' }, create('span', {}, 'Overall average'),
      create('span', {}, format(report.overallAverage))),
    create('div', { className: 'dialog-buttons' }, createButton('Close', 'button', closeDialog)));
}

function showMessage(text, isError = false) {
  elements.message.textContent = text;
  elements.message.className = isError ? 'message error' : 'message';
  elements.message.hidden = false;
  clearTimeout(messageTimer);
  messageTimer = setTimeout(() => { elements.message.hidden = true; }, isError ? 7000 : 2500);
}

/** Runs an action and shows its error to the user. */
async function run(action) {
  try {
    await action();
  } catch (error) {
    showMessage(error.message, true);
  }
}

// ---------- Opening sections ----------

function currentPath() {
  const path = location.hash.slice(1);
  return Object.hasOwn(SECTIONS, path) ? path : 'overview';
}

function showNavigation(path) {
  const links = [['overview', 'Overview'],
    ...Object.entries(SECTIONS).map(([key, section]) => [key, section.title])];
  elements.navigation.replaceChildren(...links.map(([key, title]) => {
    const link = create('a', { href: `#${key}` }, title,
      create('span', { className: 'count' }, counts[key] ?? ''));
    if (key === path) {
      link.setAttribute('aria-current', 'page');
    }
    return link;
  }));
}

function filterRows() {
  const words = elements.search.value.trim().toLowerCase();
  elements.content.querySelectorAll('tbody tr').forEach((row) => {
    const cells = [...row.cells].slice(0, -1);
    row.hidden = !cells.some((cell) => cell.textContent.toLowerCase().includes(words));
  });
}

async function load() {
  loadNumber += 1;
  const currentLoad = loadNumber;
  const path = currentPath();
  const section = SECTIONS[path];
  const title = section?.title ?? 'Overview';
  elements['page-title'].textContent = title;
  document.title = `${title} | School Management System`;
  elements.search.hidden = !section;
  elements['add-button'].hidden = !section;
  if (section) {
    elements['add-button'].textContent = section.addText ?? `Add ${section.one}`;
    elements['add-button'].onclick = () => run(() => showForm(section, path));
  }

  try {
    const names = Object.keys(SECTIONS);
    const [ranking, ...lists] = await fetchAll('reports/ranking', ...names);
    if (currentLoad !== loadNumber) {
      return; // Another section was opened in the meantime.
    }
    const data = Object.fromEntries(names.map((name, index) => [name, lists[index]]));
    counts = Object.fromEntries(names.map((name) => [name, data[name].length]));
    showNavigation(path);
    if (!section) {
      elements.content.replaceChildren(createOverview(ranking, data.courses));
      return;
    }
    elements.content.replaceChildren(data[path].length
      ? createTable(section, path, data[path])
      : create('p', { className: 'panel empty' }, `There are no ${path} yet.`));
    filterRows();
  } catch (error) {
    if (currentLoad === loadNumber) {
      elements.content.replaceChildren(create('div', { className: 'panel empty' },
        create('p', {}, error.message), createButton('Try again', 'button', load)));
    }
  }
}

/** Removes the old section at once, so its buttons cannot be pressed by mistake. */
function openSection() {
  showNavigation(currentPath());
  elements.content.replaceChildren(create('p', { className: 'panel empty' }, 'Loading'));
  return load();
}

elements.search.addEventListener('input', filterRows);
window.addEventListener('hashchange', () => {
  elements.search.value = '';
  openSection();
});
openSection();
