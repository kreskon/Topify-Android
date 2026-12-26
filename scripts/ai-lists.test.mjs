import assert from 'node:assert/strict'
import { test } from 'node:test'
import { assertPlausible, encode, key, normName, parseChannels, parseNames } from './ai-lists.mjs'

test('keys and names match the app (AiFilterTest vectors)', () => {
	assert.equal(key(''), 0xcbf29ce484222325n)
	assert.equal(key('a'), 0xaf63dc4c8601ec8cn)
	assert.equal(normName('\tVelvet\u00a0\n Sundown\u2003'), 'velvet sundown')
})

test('channel ids are read once each, comments ignored', () => {
	const id = 'UC' + 'a'.repeat(22)
	assert.deepEqual(parseChannels(`! title\n${id}\n${id} ! note\nUCshort\n`), [id])
})

test('only verified AI artists are listed, short names are only marked', () => {
	const row = (name, verified, votes) => ({ name, verified, votes })
	const got = parseNames([
		row('Cara  Bloom', true, 9),
		row('Aven', true, 9),
		row('Unsure', false, 9),
		row('Human Band', true, -9),
		row('human band', true, 3),
	])
	assert.deepEqual(got, { hide: ['cara bloom'], mark: ['aven'] })
})

test('the file has the layout AiFile.decode reads', () => {
	const b = encode(2, 7, ['b', 'a'], ['c'])
	assert.equal(b.toString('latin1', 0, 4), 'LMAI')
	assert.deepEqual([b[4], b[5], b.readBigUInt64LE(8), b.readUInt32LE(16), b.readUInt32LE(20)], [1, 2, 7n, 2, 1])
	assert.equal(b.length, 24 + 8 * 3)
	assert.ok(b.readBigUInt64LE(24) < b.readBigUInt64LE(32))
})

test('a list that is too small or jumps in a day is refused', () => {
	const of = (n) => encode(1, 0, Array.from({ length: n }, (_, i) => `x${i}`))
	assert.throws(() => assertPlausible('l', of(5), null, 10))
	assert.throws(() => assertPlausible('l', of(120), of(100), 10))
	assert.doesNotThrow(() => assertPlausible('l', of(103), of(100), 10))
})
