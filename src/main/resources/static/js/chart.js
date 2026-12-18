import {axes, byId, element, set} from './view.js';
import {day, money} from './metrics.js';

let observer;
export function chart(points, hint) {
  observer?.disconnect();
  const plot = byId('plot');
  byId('lines').hidden = true;
  set('caption','');
  set('source','');
  if (points.length < 2) {
    plot.replaceChildren(element('p','plot__empty', hint));
    return;
  }
  const last = points.at(-1);
  const from = points[0].time;
  const duration = last.time - from || 1;
  const withFlows = last.invested != null;
  const values = points.flatMap(p => withFlows ? [p.total,p.invested] : [p.total]);
  const low = Math.min(...values);
  const high = Math.max(...values);
  const pad = (high - low) * .06 || Math.abs(low) * .01 || 1;
  const range = high - low + pad * 2;
  const y = v => (high + pad - v) / range;
  const x = p => (p.time - from) / duration;
  const format = new Intl.NumberFormat('ru-RU',{notation:'compact',maximumFractionDigits:2});
  const dates = new Intl.DateTimeFormat('ru-RU', duration > 180 * day ? {month:'short'} :
    duration >= 5 * day ? {day:'numeric', month:'short'} : duration > day ? {day:'numeric', month:'numeric',hour:'2-digit'} : {hour:'2-digit',minute:'2-digit'});
  const count = duration > 180 * day ? 12 : 6;
  function draw() {
    const w = plot.clientWidth, h = plot.clientHeight;
    if (!w || !h) return;
    const ticks = w < 480 ? 4 : count;
    axes(Array.from({length:5}, (_,i) => format.format(high + pad - i * range / 4)),
      Array.from({length:ticks}, (_,i) => dates.format(from + duration * i / (ticks - 1))));
    byId('invested').hidden = !withFlows;
    const canvas = element('canvas','plot__canvas');
    const scale = window.devicePixelRatio || 1;
    canvas.width = w * scale;
    canvas.height = h * scale;
    const ctx = canvas.getContext('2d');
    ctx.scale(scale,scale);
    const line = key => {
      ctx.beginPath();
      for (const p of points) ctx.lineTo(w * x(p), h * y(p[key]));
    };
    line('total');
    ctx.strokeStyle = '#fff';
    ctx.lineWidth = 2.5;
    ctx.stroke();
    ctx.lineTo(w,h);
    ctx.lineTo(0,h);
    const fill = ctx.createLinearGradient(0,0,0,h);
    fill.addColorStop(0,'#ffdd2d88');
    fill.addColorStop(1,'#ffdd2d05');
    ctx.fillStyle = fill;
    ctx.fill();
    if (withFlows) {
      line('invested');
      ctx.setLineDash([6,5]);
      ctx.strokeStyle = '#ababaf';
      ctx.lineWidth = 1.5;
      ctx.stroke();
    }
    const tip = element('span','plot__tip');
    const dot = element('img','plot__dot');
    dot.src = 'assets/Ellipse5.svg';
    dot.alt = '';
    plot.append(canvas,dot,tip);
    function show(p) {
      dot.style.left = x(p) * w + 'px';
      dot.style.top = tip.style.top = y(p.total) * h + 'px';
      tip.textContent = money(p.total);
      tip.style.left = Math.max(0, x(p) * w - tip.offsetWidth - 14) + 'px';
      set('source', new Date(p.time).toLocaleString('ru-RU',{dateStyle:'short',timeStyle:'short'}) +
        (withFlows ? ' · Вложено ' + money(p.invested) : ''));
    }
    canvas.onpointermove = event => {
      const t = event.offsetX / w;
      show(points.reduce((a,b) => Math.abs(x(a)-t) < Math.abs(x(b)-t) ? a : b));
    };
    canvas.onpointerleave = () => show(last);
    show(last);
  }
  set('caption','за ' + Math.max(1, Math.ceil(duration / day)) + ' дн.' + (withFlows ? ' · с учётом пополнений' : ''));
  observer = new ResizeObserver(draw);
  observer.observe(plot);
}
