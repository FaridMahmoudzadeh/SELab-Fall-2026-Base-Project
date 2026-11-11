import { api } from '../api.js';
import { el, messageBox } from '../dom.js';
import { getCurrentUser, isInstructor } from '../state.js';
import { formatDateTime, gradeLabel } from '../format.js';

export async function renderGrades(route, refresh) {
  const page = el('section', { className: 'page' },
    el('div', { className: 'page-head' },
      el('h2', { text: 'نمرات و بازخوردها' }),
      el('p', { className: 'muted', text: 'نمره‌ها و بازخوردهای ثبت‌شده برای پاسخ‌های شما.' })));

  if (isInstructor()) {
    page.append(messageBox('این صفحه مخصوص دانشجویان است.', 'muted'));
    return page;
  }

  const user = getCurrentUser();
  if (!user || user.role !== 'STUDENT') {
    page.append(messageBox('کاربر فعلی دانشجو نیست.', 'muted'));
    return page;
  }

  const submissions = await api.mySubmissions();
  if (submissions.length === 0) {
    page.append(messageBox('هنوز پاسخی ارسال نکرده‌اید.', 'muted'));
    return page;
  }

  const rows = submissions.map((submission) => el('tr', {},
    el('td', { text: submission.assignmentTitle }),
    el('td', { text: formatDateTime(submission.submittedAt) }),
    el('td', { text: gradeLabel(submission.grade, submission.letter) }),
    el('td', { text: submission.feedback || '—' })));

  page.append(el('div', { className: 'table-wrap' },
    el('table', {},
      el('thead', {}, el('tr', {},
        el('th', { text: 'تکلیف' }),
        el('th', { text: 'زمان ارسال' }),
        el('th', { text: 'نمره' }),
        el('th', { text: 'بازخورد' }))),
      el('tbody', {}, ...rows))));

  return page;
}
