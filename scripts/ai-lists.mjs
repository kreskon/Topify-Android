#!/usr/bin/env node
// Builds the two lists behind "Hide AI-generated music" from their public sources.
// Usage: node scripts/ai-lists.mjs <out dir> [<dir with the previous lists>]
//
// channels.bin  AiSList's blocked channel ids (https://github.com/Override92/AiSList, CC BY-NC 4.0)
// names.bin     SoundProof's verified AI artists (https://github.com/NuclearBlox/SoundProof-Dumps,
//               ODbL 1.0, partly Soul Over AI, CC BY 4.0)
// The licences do not mix, so the two stay two files. .github/workflows/ai-lists.yml publishes them.
//
// Format, read by AiFile.decode (core/domain, AiFilter.kt), little-endian: `LMAI`, format 1, kind,
// two reserved bytes, build time (u64 seconds), count to hide (u32), count to mark (u32), then the
// sorted u64 keys. A key is FNV-1a 64 of a channel id, or of a name lowercased with its whitespace
// collapsed (normName there).
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import { join } from 'node:path'
import { pathToFileURL } from 'node:url'

const CHANNELS_URL =
	'https://raw.githubusercontent.com/Override92/AiSList/HEAD/AiSList/aislist_blocklist_channelids.txt'
const NAMES_URL =
	'https://raw.githubusercontent.com/NuclearBlox/SoundProof-Dumps/HEAD/data/artists.json'

/** Names this short collide with real artists too easily: badged, never hidden. */
const SHORT_NAME = 5
/** A day that moves a list by more than this is a broken source, not news. */
const MAX_CHANGE = 0.05

export function key(text) {
	let h = 0xcbf29ce484222325n
	for (const byte of Buffer.from(text, 'utf8')) h = ((h ^ BigInt(byte)) * 0x100000001b3n) & 0xffffffffffffffffn
	return h
}

export const normName = (name) => name.trim().replace(/\s+/g, ' ').toLowerCase()

export const parseChannels = (text) => [...new Set(text.match(/\bUC[\w-]{22}(?![\w-])/g) ?? [])]

export function parseNames(artists) {
	const verified = artists.filter((a) => a.verified === true && a.name)
	const human = new Set(verified.filter((a) => a.votes < 0).map((a) => normName(a.name)))
	const ai = new Set(verified.filter((a) => a.votes > 0).map((a) => normName(a.name)))
	const names = [...ai].filter((n) => n && !human.has(n))
	const short = (n) => [...n].length <= SHORT_NAME
	return { hide: names.filter((n) => !short(n)), mark: names.filter(short) }
}

export function encode(kind, builtAt, hide, mark = []) {
	const keys = (list) => [...new Set(list.map(key))].sort((a, b) => (a < b ? -1 : a > b ? 1 : 0))
	const [h, m] = [keys(hide), keys(mark)]
	const out = Buffer.alloc(24 + 8 * (h.length + m.length))
	out.write('LMAI', 0, 'latin1')
	out.writeUInt8(1, 4)
	out.writeUInt8(kind, 5)
	out.writeBigUInt64LE(BigInt(builtAt), 8)
	out.writeUInt32LE(h.length, 16)
	out.writeUInt32LE(m.length, 20)
	;[...h, ...m].forEach((k, i) => out.writeBigUInt64LE(k, 24 + 8 * i))
	return out
}

const count = (file) => (file.length - 24) / 8

export function assertPlausible(name, next, previous, floor) {
	if (count(next) < floor) throw new Error(`${name}: only ${count(next)} entries, expected at least ${floor}`)
	if (previous && Math.abs(count(next) - count(previous)) > count(previous) * MAX_CHANGE)
		throw new Error(`${name}: ${count(previous)} -> ${count(next)} entries is too big a jump for one day`)
}

async function get(url) {
	const res = await fetch(url, { signal: AbortSignal.timeout(60_000) })
	if (!res.ok) throw new Error(`${url}: HTTP ${res.status}`)
	return res.text()
}

async function main([outDir, previousDir]) {
	if (!outDir) throw new Error('usage: ai-lists.mjs <out dir> [<previous dir>]')
	const [channels, artists] = await Promise.all([get(CHANNELS_URL), get(NAMES_URL)])
	const now = Math.floor(Date.now() / 1000)
	const names = parseNames(JSON.parse(artists))
	const files = {
		'channels.bin': [encode(1, now, parseChannels(channels)), 50_000],
		'names.bin': [encode(2, now, names.hide, names.mark), 500],
	}
	mkdirSync(outDir, { recursive: true })
	for (const [name, [data, floor]] of Object.entries(files)) {
		const old = previousDir && join(previousDir, name)
		assertPlausible(name, data, old && existsSync(old) ? readFileSync(old) : null, floor)
		writeFileSync(join(outDir, name), data)
		console.log(`${name}: ${count(data)} entries`)
	}
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) await main(process.argv.slice(2))
