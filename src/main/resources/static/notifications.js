'use strict';

// Одна панель на всех личных страницах. Текст событий не интерпретируется как HTML.
const inbox = document.querySelector('.inbox');
const {url, token, header} = inbox.dataset;
const toggle = document.querySelector('#inbox-button');
const panel = document.querySelector('#panel');
const messages = document.querySelector('#messages');
const count = document.querySelector('#unread');
const toast = document.querySelector('#toast');
const owner = document.querySelector('.account').textContent;
let previous;
let timer;
let hideToast;
let revision = 0;

/** Открывает и закрывает панель, сохраняя состояние для экранного диктора. */
function show(open) {
    panel.hidden = !open;
    toggle.setAttribute('aria-expanded', String(open));
    if (open) toast.hidden = true;
}

toggle.addEventListener('click', () => show(panel.hidden));
document.addEventListener('click', event => {
    if (!inbox.contains(event.target)) show(false);
});
document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && !panel.hidden) {
        show(false);
        toggle.focus();
    }
});

/** Сообщает о поступлении уведомления или недоступности сервера. */
function announce(text) {
    clearTimeout(hideToast);
    toast.textContent = text;
    toast.hidden = false;
    hideToast = setTimeout(() => { toast.hidden = true; }, 9000);
}

/** Формирует карточку с действием только для непрочитанного сообщения. */
function card(item) {
    const article = document.createElement('article');
    const title = document.createElement(item.read ? 'p' : 'strong');
    title.textContent = item.message;
    const date = document.createElement('small');
    date.textContent = 'Получено ' + item.createdAt.slice(0, 10).split('-').reverse().join('.')
        + ' в ' + item.createdAt.slice(11, 16) + (item.read ? ' · Прочитано' : '');
    article.append(title, date);
    if (!item.read) {
        const button = document.createElement('button');
        button.textContent = 'Прочитано';
        button.addEventListener('click', async () => {
            button.disabled = true;
            try {
                const response = await fetch(url + '/' + item.id + '/read', {
                    method: 'POST', headers: {[header]: token}
                });
                if (!response.ok) throw new Error();
                await refresh();
            } catch {
                announce('Не удалось отметить уведомление. Попробуйте снова.');
            } finally {
                button.disabled = false;
            }
        });
        article.append(button);
    }
    return article;
}

/** Принимает только свежий ответ. Сохраняет фокус, пока список не меняется. */
async function refresh() {
    clearTimeout(timer);
    const current = ++revision;
    try {
        const response = await fetch(url, {cache: 'no-store', signal: AbortSignal.timeout(9000)});
        if (current !== revision) return;
        if (response.status === 401 || (response.ok &&
                decodeURIComponent(response.headers.get('X-Calendar-User')) !== owner)) {
            ++revision;
            window.location.replace('/');

            return;
        }
        if (!response.ok) throw new Error();
        const items = await response.json();
        if (current !== revision) return;
        const unread = items.filter(item => !item.read);
        if (previous && unread.some(item => !previous.has(item.id))) {
            announce('Напоминание · ' + unread[0].message);
        }
        if (!previous || previous.size !== items.length || items.some(item => previous.get(item.id) !== item.read)) {
            messages.replaceChildren(...items.map(card));
            if (!items.length) messages.textContent = 'Пока нет уведомлений';
            count.textContent = String(unread.length);
            count.hidden = !unread.length;
            previous = new Map(items.map(item => [item.id, item.read]));
        }
    } catch {
        if (current === revision) {
            announce('Не удалось обновить уведомления. Повторим через 10 секунд.');
            if (!previous) messages.textContent = 'Нет связи с сервером';
        }
    } finally {
        if (current === revision) timer = setTimeout(refresh, 10000);
    }
}

document.addEventListener('visibilitychange', () => {
    if (!document.hidden) refresh();
});
refresh();
