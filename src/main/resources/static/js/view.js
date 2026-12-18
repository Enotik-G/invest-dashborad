export const byId = id => document.getElementById(id);
export const set = (id, value) => { byId(id).textContent = value; };
export function element(tag, style, text = '') {
  const node = document.createElement(tag);
  node.className = style;
  node.textContent = text;
  return node;
}

export function badge(value) {
  return element('span', value === '—' ? '' : 'badge' + (/^[−-]/.test(value) ? ' badge--loss' : ''), value);
}

export function assets(rows) {
  const names = [];
  byId('assets').replaceChildren(...rows.map(([ticker, name, price, change]) => {
    const row = element('li', 'asset');
    const label = element('div', 'asset__label');
    const quote = element('div', 'asset__quote');
    const title = element('span', '', name);
    names.push(title);
    label.append(element('b', '', ticker), title);
    quote.append(element('b', '', price), badge(change));
    row.append(label, quote);
    return row;
  }));
  return names;
}

export function allocation(items, demo = false) {
  const ring = byId('ring');
  const stops = [];
  let start = 0;
  byId('legend').replaceChildren(...items.map(([name, weight, color, index]) => {
    const item = element('li', 'allocation__item');
    const dot = element('i', 'allocation__dot');
    dot.style.background = index < 5 ? 'url(assets/Ellipse' + (index || '') + '.svg)' : color;
    const end = start + weight;
    stops.push(color + ' ' + start + '% ' + end + '%');
    start = end;
    item.append(dot, element('b', '', name), element('span', '', weight.toLocaleString('ru-RU', {maximumFractionDigits: 2}) + ' %'));
    return item;
  }));
  ring.classList.toggle('allocation__ring--live', !demo);
  const drawable = items.every(([, weight]) => weight >= 0) && Math.abs(start - 100) < 0.1;
  ring.hidden = !drawable;
  ring.style.background = demo ? 'url(assets/Donut.svg)' : drawable ? 'conic-gradient(' + stops.join(',') + ')' : '';
  if (!items.length) set('legend', 'Нет данных о структуре');
}

export function axes(labels, months) {
  const plot = byId('plot');
  plot.replaceChildren();
  byId('lines').hidden = false;
  labels.forEach((value, i) => {
    const grid = element('div', 'plot__grid');
    grid.style.top = i * 25 + '%';
    grid.append(element('span', 'plot__scale', value));
    plot.append(grid);
  });
  months.forEach((month, i) => {
    const label = element('span', 'plot__month', month);
    label.style.left = 100 * i / (months.length - 1) + '%';
    plot.append(label);
  });
  return plot;
}
