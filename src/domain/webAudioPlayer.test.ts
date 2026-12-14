import test from 'node:test';
import assert from 'node:assert/strict';
import { createEqualPowerCrossfadeCurves } from './webAudioPlayer';

test('equal-power crossfade curves have exact endpoints and constant power', () => {
  const [outgoing, incoming] = createEqualPowerCrossfadeCurves();

  assert.equal(outgoing.length, 65);
  assert.equal(incoming.length, 65);
  assert.equal(outgoing[0], 1);
  assert.equal(incoming[0], 0);
  assert.equal(outgoing[outgoing.length - 1], 0);
  assert.equal(incoming[incoming.length - 1], 1);

  for (let i = 0; i < outgoing.length; i++) {
    const power = outgoing[i] ** 2 + incoming[i] ** 2;
    assert.ok(Math.abs(power - 1) < 1e-6);
  }
});
