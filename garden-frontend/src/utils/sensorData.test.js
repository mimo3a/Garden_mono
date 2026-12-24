import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { aggregateSeries, latestByType, toDate } from './sensorData'

const NOW = '2026-07-15T12:30:00Z'
const HOUR = 60 * 60 * 1000

const reading = (timestamp, value, type = 'temperature') => ({ timestamp, value, type })

describe('toDate', () => {
  it('treats a timestamp without a zone as UTC', () => {
    expect(toDate('2026-07-15T10:00:00').toISOString()).toBe('2026-07-15T10:00:00.000Z')
  })

  it.each([
    ['2026-07-15T10:00:00Z', '2026-07-15T10:00:00.000Z'],
    ['2026-07-15T10:00:00+02:00', '2026-07-15T08:00:00.000Z'],
    ['2026-07-15T10:00:00-05:00', '2026-07-15T15:00:00.000Z'],
  ])('keeps the zone of %s', (timestamp, expected) => {
    expect(toDate(timestamp).toISOString()).toBe(expected)
  })

  it.each([null, undefined, ''])('returns null for %s', timestamp => {
    expect(toDate(timestamp)).toBeNull()
  })
})

describe('latestByType', () => {
  it('takes the first reading of each type, because the API sends the newest first', () => {
    const newest = reading('2026-07-15T12:00:00', 21)
    const soil = reading('2026-07-15T11:00:00', 55, 'soil1')
    const older = reading('2026-07-15T10:00:00', 19)
    expect(latestByType([newest, soil, older])).toEqual({ temperature: newest, soil1: soil })
  })

  it('returns an empty object without history', () => {
    expect(latestByType()).toEqual({})
  })
})

describe('aggregateSeries', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date(NOW))
  })
  afterEach(() => vi.useRealTimers())

  const label = (timestamp, withTime = true) => new Date(timestamp).toLocaleString([], {
    month: 'short',
    day: 'numeric',
    hour: withTime ? '2-digit' : undefined,
    minute: withTime ? '2-digit' : undefined,
  })

  it('averages readings per hour, rounds to 2 digits and sorts by time', () => {
    const history = [
      reading('2026-07-15T12:10:00', 30),
      reading('2026-07-15T10:59:59', 21),
      reading('2026-07-15T10:20:00', 20),
      reading('2026-07-15T10:00:00', 20),
    ]
    expect(aggregateSeries(history, 'temperature', 24)).toEqual([
      { time: label('2026-07-15T10:00:00Z'), value: 20.33 },
      { time: label('2026-07-15T12:00:00Z'), value: 30 },
    ])
  })

  it('ignores other types and readings outside the range', () => {
    const start = new Date(NOW).getTime() - 24 * HOUR
    const history = [
      reading('2026-07-15T12:00:00', 50, 'soil1'),
      reading(new Date(start).toISOString(), 10),
      reading(new Date(start - 1).toISOString(), 99),
    ]
    expect(aggregateSeries(history, 'temperature', 24).map(point => point.value)).toEqual([10])
  })

  it('uses 6-hour buckets for a week', () => {
    const history = [reading('2026-07-15T06:00:00', 20), reading('2026-07-15T05:59:00', 12), reading('2026-07-15T00:00:00', 10)]
    expect(aggregateSeries(history, 'temperature', 168)).toEqual([
      { time: label('2026-07-15T00:00:00Z'), value: 11 },
      { time: label('2026-07-15T06:00:00Z'), value: 20 },
    ])
  })

  it('uses daily buckets without a time for longer ranges', () => {
    const history = [reading('2026-07-14T23:59:00', 20), reading('2026-07-14T00:00:00', 10)]
    expect(aggregateSeries(history, 'temperature', 720)).toEqual([
      { time: label('2026-07-14T00:00:00Z', false), value: 15 },
    ])
  })

  it('returns an empty list without readings', () => {
    expect(aggregateSeries([], 'temperature', 24)).toEqual([])
  })
})
