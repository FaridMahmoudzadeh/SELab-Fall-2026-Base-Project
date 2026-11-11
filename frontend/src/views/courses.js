import { api } from '../api.js';
import { el, formRow, messageBox } from '../dom.js';
import { getCurrentUser, isInstructor } from '../state.js';
import { courseStatusLabel } from '../format.js';

function introFor(user) {
  return user.role === 'INSTRUCTOR'
    ? 'درس‌های خود را مدیریت کنید، اعلان بگذارید و تکالیف را منتشر کنید.'
    : 'درس‌های منتشرشده را ببینید و در آن‌ها ثبت‌نام کنید.';
}

function courseCard(course, refresh) {
  const user = getCurrentUser();
  const canEnroll = user.role === 'STUDENT'
    && course.status === 'PUBLISHED'
    && !course.enrolled;

  const actions = el('div', { className: 'card-actions' },
    el('a', { className: 'button secondary', href: `#/courses/${course.id}`, text: 'مشاهده درس' }));

  if (canEnroll) {
    const enrollButton = el('button', { className: 'button', type: 'button', text: 'ثبت‌نام در درس' });
    enrollButton.addEventListener('click', async () => {
      enrollButton.disabled = true;
      try {
        await api.enroll(course.id);
        refresh();
      } catch (error) {
        enrollButton.disabled = false;
        actions.append(messageBox(error.message, 'error'));
      }
    });
    actions.append(enrollButton);
  }

  return el('article', { className: 'card' },
    el('div', { className: 'card-head' },
      el('h3', { text: course.title }),
      el('span', { className: `badge ${course.status === 'PUBLISHED' ? 'badge-ok' : 'badge-draft'}`, text: courseStatusLabel(course.status) })),
    el('p', { className: 'muted', text: `کد درس: ${course.code}` }),
    el('p', { className: 'muted', text: `استاد: ${course.instructorName}` }),
    el('p', { className: 'muted', text: `تعداد ثبت‌نامی: ${course.enrollmentCount}` }),
    course.enrolled ? el('p', { className: 'badge badge-enrolled', text: 'ثبت‌نام‌شده' }) : null,
    actions);
}

function createCourseForm(refresh) {
  const code = el('input', { type: 'text', name: 'code', required: true, maxlength: 20, placeholder: 'مثلاً CS110' });
  const title = el('input', { type: 'text', name: 'title', required: true, maxlength: 200, placeholder: 'نام درس' });
  const feedback = el('div');
  const form = el('form', { className: 'panel form' },
    el('h3', { text: 'ایجاد درس جدید' }),
    el('p', { className: 'muted', text: 'درس ابتدا به شکل پیش‌نویس ساخته می‌شود.' }),
    formRow('کد درس', code),
    formRow('نام درس', title),
    el('button', { className: 'button', type: 'submit', text: 'ایجاد درس' }),
    feedback);
  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    feedback.replaceChildren();
    try {
      await api.createCourse({ code: code.value.trim(), title: title.value.trim() });
      refresh();
    } catch (error) {
      feedback.replaceChildren(messageBox(error.message, 'error'));
    }
  });
  return form;
}

export async function renderCourses(route, refresh) {
  const user = getCurrentUser();
  const courses = await api.courses();
  const page = el('section', { className: 'page' });
  page.append(el('div', { className: 'page-head' },
    el('h2', { text: 'درس‌ها' }),
    el('p', { className: 'muted', text: introFor(user) })));
  if (isInstructor()) {
    page.append(createCourseForm(refresh));
  }
  if (courses.length === 0) {
    page.append(messageBox('درسی برای نمایش وجود ندارد.', 'muted'));
  } else {
    page.append(el('div', { className: 'card-grid' }, ...courses.map((course) => courseCard(course, refresh))));
  }
  return page;
}
