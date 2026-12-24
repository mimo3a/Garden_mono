import { describe, expect, it } from 'vitest'
import { getStatus } from './thresholds'

describe('getStatus', () => {
  it.each([
    ['temperature', 4.9, 'critical'],
    ['temperature', 5, 'warn'],
    ['temperature', 9.9, 'warn'],
    ['temperature', 10, 'ok'],
    ['temperature', 35, 'ok'],
    ['temperature', 35.1, 'warn'],
    ['temperature', 40, 'warn'],
    ['temperature', 40.1, 'critical'],
    ['soil1', 19, 'critical'],
    ['soil1', 20, 'warn'],
    ['soil1', 39, 'warn'],
    ['soil1', 40, 'ok'],
    ['soil1', 80, 'ok'],
    ['soil1', 81, 'critical'],
    ['battery', 3399, 'critical'],
    ['battery', 3400, 'warn'],
    ['battery', 3599, 'warn'],
    ['battery', 3600, 'ok'],
    ['battery', 4300, 'ok'],
    ['battery', 4301, 'critical'],
  ])('%s %d is %s', (type, value, expected) => {
    expect(getStatus(type, value)).toBe(expected)
  })

  it('uses the soil limits for every soil channel', () => {
    expect(getStatus('soil16', 30)).toBe('warn')
  })
})
