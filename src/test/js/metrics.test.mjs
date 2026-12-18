import test from 'node:test';
import assert from 'node:assert/strict';
import {distribution, invested, monthResult, day} from '../../main/resources/static/js/metrics.js';

const now = Date.parse('2026-03-01T00:00:00Z');
const flows = [{date:'2025-01-01',amountRub:100},{date:'2026-02-01',amountRub:50},
  {date:'2026-02-05',amountRub:-10}];

test('пополнения и выводы исключаются из результата за месяц', () => {
  assert.equal(invested(flows, now),140);
  assert.deepEqual(monthResult([{time:now-30*day,total:100}],150,flows,now),{profit:10,rate:10});
});

test('без истории месячный результат неизвестен', () => {
  assert.equal(monthResult([],150,flows,now),null);
  assert.equal(invested(null,now),null);
});

test('кэш учитывается в валюте только один раз', () => {
  const parts = distribution([{type:'currency',valueRub:40},{type:'share',valueRub:60}],10,100);
  assert.deepEqual(parts.map(p => p[1]),[60,30,10]);
  assert.deepEqual(distribution([],0,0),[]);
});
