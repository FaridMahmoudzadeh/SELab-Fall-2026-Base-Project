import { api } from '../api.js';
import { el, messageBox } from '../dom.js';

export async function renderReports(route, refresh) {
  const reports = await api.reports();
  const page = el('section', { className: 'page' },
    el('div', { className: 'page-head' },
      el('h2', { text: 'گزارش‌ها' }),
      el('p', { className: 'muted', text: 'تعداد ثبت‌نام و درصد پاسخ‌گویی تکالیف.' })));

  if (reports.length === 0) {
    page.append(messageBox('گزارشی برای نمایش وجود ندارد.', 'muted'));
    return page;
  }

  const cards = reports.map((report) => {
    const rows = report.assignments.map((assignment) => el('tr', {},
      el('td', { text: assignment.title }),
      el('td', { text: assignment.submissionCount }),
      el('td', { text: `${assignment.ratePercent}٪` })));

    return el('section', { className: 'panel' },
      el('div', { className: 'card-head' },
        el('h3', { text: `${report.title}` }),
        el('span', { className: 'badge', text: `${report.enrollmentCount} ثبت‌نامی` })),
      el('p', { className: 'muted', text: `کد درس: ${report.code}` }),
      rows.length === 0
        ? messageBox('تکلیفی برای این درس ثبت نشده است.', 'muted')
        : el('div', { className: 'table-wrap' },
          el('table', {},
            el('thead', {}, el('tr', {},
              el('th', { text: 'تکلیف' }),
              el('th', { text: 'تعداد پاسخ' }),
              el('th', { text: 'درصد پاسخ‌گویی' }))),
            el('tbody', {}, ...rows))));
  });

  page.append(...cards);
  return page;
}
