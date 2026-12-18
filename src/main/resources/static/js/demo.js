export const rows = [
  [
    "SBER",
    "Сбербанк",
    "318,40 ₽",
    "+1,84 %"
  ],
  [
    "LKOH",
    "Лукойл",
    "7 175 ₽",
    "+0,42 %"
  ],
  [
    "GAZP",
    "Газпром",
    "124,30 ₽",
    "−2,10 %"
  ],
  [
    "T",
    "Т-Технологии",
    "3 285 ₽",
    "+3,27 %"
  ],
  [
    "OZON",
    "Ozon",
    "3 672 ₽",
    "−0,68 %"
  ],
  [
    "ROSN",
    "Роснефть",
    "534,20 ₽",
    "+1,12 %"
  ],
  [
    "YDEX",
    "Яндекс",
    "4 338 ₽",
    "+2,05 %"
  ],
  [
    "GMKN",
    "Норникель",
    "121,80 ₽",
    "−1,44 %"
  ],
  [
    "MOEX",
    "МосБиржа",
    "210,40 ₽",
    "+1,60 %"
  ],
  [
    "NVTK",
    "Новатэк",
    "1 168 ₽",
    "+0,74 %"
  ],
  [
    "PLZL",
    "Полюс",
    "19 260 ₽",
    "+1,98 %"
  ],
  [
    "SU26238",
    "ОФЗ 26238",
    "604,10 ₽",
    "−0,31 %"
  ]
];

import {assets, allocation, axes, badge, byId, element, set} from './view.js';

export function renderDemo() {
  document.title = 'Демо · Инвестиции';
  set('status', '');
  set('total', '4 128 640 ₽');
  byId('change').append(badge('+3,58 %'));
  set('period', '+142 380 ₽ за месяц');
  set('cash', '218 400 ₽');
  set('yield', '+18,4 %');
  set('profit', '+642 180 ₽');
  assets(rows);
  allocation(['Акции', 'Облигации', 'Фонды', 'Валюта', 'Кэш'].map((name, i) =>
    [name, [52,24,14,6,4][i], '', i]), true);
  set('caption', 'за 12 месяцев · с учётом пополнений');
  const plot = axes(['4,2','3,8','3,4','3,0','2,6'].map(v => v + ' млн'),
    'сен окт ноя дек янв фев мар апр май июн июл авг'.split(' '));
  for (const [file, y, height] of [['Vector',11,237],['Vector1',129.25,119.5],['Vector2',9.75,220.5]]) {
    const image = element('img', 'plot__image');
    image.src = 'assets/' + file + '.svg';
    image.alt = '';
    image.style.top = y / 248 * 100 + '%';
    image.style.height = height / 248 * 100 + '%';
    plot.append(image);
  }
  const dot = element('img','plot__dot');
  dot.src = 'assets/Ellipse5.svg';
  dot.alt = '';
  dot.style.left = '100%';
  dot.style.top = '4.44%';
  const tip = element('span','plot__tip','4 128 640 ₽');
  tip.style.right = '18px';
  tip.style.top = '4.44%';
  plot.append(dot, tip);
  byId('source').append('открывается из', element('b','','Результат за сегодня'));
}
