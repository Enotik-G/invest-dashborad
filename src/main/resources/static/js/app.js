import {assets, allocation, badge, byId, element, set} from './view.js';
import {money, percent, signed, distribution, monthResult, invested, number} from './metrics.js';
import {chart} from './chart.js';

const selector = byId('accounts');
const refresh = byId('refresh');
const names = new Map();
let active;
async function request(path, signal) {
  const response = await fetch('/api/' + path, {signal, cache:'no-store'});
  if (!response.ok) throw new Error((await response.json().catch(() => ({}))).error || 'Ошибка ' + response.status);
  return response.headers.get('content-type')?.includes('json') ? response.json() : response.text();
}

async function labelAssets(positions, labels, signal) {
  for (const [index, position] of positions.entries()) {
    const id = position.instrumentUid;
    if (!id || signal.aborted) continue;
    if (!names.has(id)) {
      try {
        names.set(id, await request('instruments/' + encodeURIComponent(id) + '/name', signal));
      } catch { return; }
      await new Promise(resolve => setTimeout(resolve,300));
    }
    labels[index].textContent = names.get(id);
  }
}

function render(p, cash, flows, history, signal) {
  const now = Date.now();
  const points = (history || []).map(s => ({time:Date.parse(s.capturedAt), total:s.totalRub}));
  const capital = invested(flows, now);
  const month = monthResult(points,p.totalRub,flows,now);
  set('total', money(p.totalRub));
  set('cash',money(cash));
  set('yield', percent(p.yieldPercent));
  byId('yield').classList.toggle('returns__value--loss',p.yieldPercent < 0);
  set('profit',capital == null ? '' : signed(p.totalRub - capital) + ' ₽ сверх чистых вложений');
  const rate = month ? month.rate : p.dailyYieldPercent;
  const gain = month ? month.profit : p.dailyYield?.value;
  byId('change').replaceChildren(badge(percent(rate)));
  set('period',gain == null ? 'Нет данных за период' : signed(gain) + ' ₽ ' + (month ? 'за 30 дней' : 'сегодня'));
  allocation(distribution(p.allocation,cash,p.totalRub));
  const positions = p.positions.filter(a => a.ticker !== 'RUB000UTSTOM' && a.ticker !== 'RUB');
  const labels = assets(positions.map(a => {
    const price = a.currentPrice, avg = a.averagePrice;
    const percentChange = avg?.value > 0 && avg.currency === price?.currency ?
      (price.value / avg.value - 1) * 100 * Math.sign(a.quantity) : null;
    return [a.ticker || a.figi || a.type, number(a.quantity ?? 0) + ' шт.',
      price ? number(price.value, 5) + ' ' + (price.currency.toLowerCase() === 'rub' ? '₽' : price.currency.toUpperCase()) : '—',
      percent(percentChange)];
  }));
  labelAssets(positions,labels,signal);
  set('status', !positions.length ? 'Нет открытых позиций' : !flows ? 'Нет данных о чистых вложениях' : '');
  if (points.length && now > points.at(-1).time) points.push({time:now,total:p.totalRub});
  chart(points.map(pt => ({...pt,invested:invested(flows,pt.time)})),
    history ? 'Ожидаем первый снимок портфеля' : 'Для истории стоимости запустите сервер с профилем postgres');
}

async function load() {
  active?.abort();
  active = new AbortController();
  const {signal} = active;
  refresh.disabled = true;
  set('status','Загрузка…');
  for (const id of ['total','cash','yield']) set(id,'—');
  for (const id of ['change','period','profit','assets','legend']) set(id,'');
  byId('ring').hidden = true;
  chart([], '');
  try {
    const accounts = await request('accounts',signal);
    const previous = selector.value;
    selector.replaceChildren(...accounts.map(a => new Option(a.name || a.type,a.id)));
    if (accounts.some(a => a.id === previous)) selector.value = previous;
    selector.hidden = accounts.length < 2;
    if (!accounts.length) throw new Error('Нет открытых счетов');
    const get = path => request('accounts/' + encodeURIComponent(selector.value) + '/' + path,signal);
    const optional = path => get(path).catch(() => null);
    const data = await Promise.all([get('portfolio'),optional('cash'),optional('flows'),optional('history?days=365')]);
    if (!signal.aborted) render(...data,signal);
  } catch (error) {
    if (signal.aborted) return;
    set('status',error.message);
    const demo = element('a','','Посмотреть демо');
    demo.href = '?demo';
    byId('status').append(' · ',demo);
  } finally {
    if (!signal.aborted) refresh.disabled = false;
  }
}

if (new URLSearchParams(location.search).has('demo')) {
  document.querySelector('.dashboard').classList.add('dashboard--demo');
  (await import('./demo.js')).renderDemo();
} else {
  refresh.hidden = false;
  refresh.onclick = selector.onchange = load;
  load();
}
