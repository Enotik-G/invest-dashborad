export const day = 86400000;
export const number = (n, digits = 2) => n.toLocaleString('ru-RU', {maximumFractionDigits: digits});
export const money = n => Number.isFinite(n) ? number(n) + ' ₽' : '—';
export const signed = n => (n > 0 ? '+' : '') + number(n);
export const percent = n => Number.isFinite(n) ? signed(n) + ' %' : '—';

export function invested(flows, time) {
  if (!flows?.length) return null;
  return flows.reduce((sum, flow) => Date.parse(flow.date) <= time ? sum + flow.amountRub : sum, 0);
}

export function monthResult(points, total, flows, now) {
  if (!flows?.length) return null;
  const cutoff = now - 30 * day;
  const start = points.findLast(p => p.time <= cutoff);
  if (!start || cutoff - start.time > day) return null;
  const profit = total - start.total - (invested(flows, now) - invested(flows, start.time));
  return {profit, rate: start.total > 0 ? profit / start.total * 100 : null};
}

export function distribution(items, cash, total) {
  const groups = {
    share:['Акции','#ffdd2d',0], bond:['Облигации','#30d158',1], etf:['Фонды','#0088ff',2],
    currency:['Валюта','#ff9f0a',3], cash:['Кэш','#636366',4], futures:['Фьючерсы','#c895ff',5],
    option:['Опционы','#57cbcc',6], structuredProduct:['Структурные продукты','#e795c5',7],
    dfa:['ЦФА','#aebbff',8]
  };
  if (!total) return [];
  const values = new Map(items.map(item => [item.type,item.valueRub]));
  if (cash > 0 && cash <= values.get('currency')) {
    values.set('cash', cash);
    values.set('currency', values.get('currency') - cash);
  }
  return [...values].filter(([,v]) => v !== 0).map(([key,v]) => {
    const [label,color,index] = groups[key] || [key,'#ccc',9];
    return [label, v / total * 100, color, index];
  }).sort((a,b) => a[3] - b[3]);
}
