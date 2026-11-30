// Builds every drawn copy of the Topify mark in the app from its six pieces, which
// composeApp/src/commonMain/kotlin/com/kreskon/topify/ui/icon/TopifyMark.kt lists (the same pieces
// as the desktop app's LogoMark.svelte; this follows the desktop's scripts/logo-assets.mjs). It
// writes the vector drawables
//
//   androidApp/src/main/res/drawable/ic_launcher_foreground.xml  adaptive icon: the mark, its pinks running round it
//   androidApp/src/main/res/drawable/ic_launcher_background.xml  adaptive icon: the near-black plate, to the edges
//   androidApp/src/main/res/drawable/monochrome.xml              themed icon layer, and Android Auto's attribution icon
//   composeApp/.../composeResources/drawable/monochrome.xml      the same, faint on generated playlist covers
//   androidApp/.../drawable/mono.xml, core/media/media3/.../drawable/mono.xml,
//   composeApp/.../composeResources/drawable/mono.xml            the flat mark in white: notification icon, widget, share card
//
// and renders these PNGs with `cargo tauri icon` (Tauri CLI 2, which draws SVG with resvg, square
// only) and ffmpeg, both on PATH:
//
//   androidApp/src/main/res/mipmap-*/ic_launcher.png, ic_launcher_round.png
//                                    legacy icon: the desktop app icon, the mark raised on a round plate
//   composeApp/.../drawable/app_icon.png, androidApp/.../drawable/app_icon.png
//                                    the mark in its pinks, inset to fit a circle: About, the rail, the QR code
//   composeApp/.../drawable/circle_app_icon.png
//                                    the Discord badge (the mark on a dark disc), for the Discord card preview
//   composeApp/.../drawable/holder*.png, androidApp/.../drawable/holder*.png
//                                    artwork placeholders: the mark, shaded, faint on grey
//
// Run it from anywhere:
//
//     node scripts/logo-assets.mjs
import { copyFileSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const MARK_KT = 'composeApp/src/commonMain/kotlin/com/kreskon/topify/ui/icon/TopifyMark.kt';
const APP_RES = 'androidApp/src/main/res';
const MEDIA3_RES = 'core/media/media3/src/main/res';
const COMPOSE_RES = 'composeApp/src/commonMain/composeResources';

/** The mark's six pieces, as TopifyMark.kt lists them. */
function readPieces() {
	const src = readFileSync(join(ROOT, MARK_KT), 'utf8');
	const pieces = [...src.matchAll(/"(M[^"]+Z)"/g)].map((m) => m[1]);
	if (pieces.length !== 6) throw new Error(`${MARK_KT}: expected six pieces, found ${pieces.length}`);
	return pieces;
}

// Lightest to darkest.
const PINK = ['#FE8EBE', '#FF54A5', '#EB1287', '#C2026B'];

/** The pink at `t` (0 lightest … 1 darkest), straight between the four. */
function ramp(t) {
	const x = Math.min(1, Math.max(0, t)) * (PINK.length - 1);
	const i = Math.min(PINK.length - 2, Math.floor(x));
	const [a, b] = [PINK[i], PINK[i + 1]].map((h) => [1, 3, 5].map((k) => parseInt(h.slice(k, k + 2), 16)));
	const mix = a.map((v, k) => Math.round(v + (b[k] - v) * (x - i)));
	return '#' + mix.map((v) => v.toString(16).padStart(2, '0')).join('').toUpperCase();
}

// The colour runs clockwise round the pinwheel, light from the 10:30 ray back to dark at it; that
// ray crosses only empty space, so the seam never shows. The mark spans about 8%–92% of the turn:
// the four pinks are stretched over that.
const SEAM = 225; // degrees clockwise from 3 o'clock
const pinkAt = (u) => ramp((u - 0.08) / 0.84);

// SVG has no conic gradient, so for the PNGs it is drawn as the desktop draws it: thin wedges from
// the centre, clipped to the mark. Each wedge reaches over the whole next one, which is drawn on
// top: no pixel is left to two half-covering edges, which would show the background through as
// moiré. The silhouette underneath fills the mark's own antialiased edge.
function conic(silhouette, clipId) {
	const N = 120, R = 220, C = 135, STEP = 360 / N;
	const at = (deg) => {
		const r = (deg * Math.PI) / 180;
		return `${(C + R * Math.cos(r)).toFixed(2)} ${(C + R * Math.sin(r)).toFixed(2)}`;
	};
	const wedges = [];
	for (let i = 0; i < N; i++) {
		wedges.push(`<path d="M${C} ${C}L${at(SEAM + i * STEP)}L${at(SEAM + Math.min(i + 2, N) * STEP)}Z" fill="${pinkAt((i + 0.5) / N)}"/>`);
	}
	return `<path d="${silhouette}" fill="${ramp(0.5)}"/>\n<g clip-path="url(#${clipId})">\n${wedges.join('\n')}\n</g>`;
}

// Android's sweep gradient is a true conic one, but it starts at 3 o'clock: its stops are the
// pinks turned round to start at the seam, which takes a hard stop there.
function sweepStops() {
	const seam = SEAM / 360;
	const bends = [0, ...[0, 1, 2, 3].map((k) => 0.08 + (0.84 * k) / 3), 1];
	const stops = bends.map((u) => ({ u, at: u + seam >= 1 ? u + seam - 1 : u + seam }));
	stops.sort((a, b) => a.at - b.at || b.u - a.u);
	const wrap = pinkAt(1 - seam);
	return [[0, wrap], ...stops.map(({ u, at }) => [at, pinkAt(u)]), [1, wrap]];
}

const num = (x) => String(Number(x.toFixed(5)));

/** A vector drawable gradient as an aapt:attr fill, `indent` spaces in. */
function gradientFill(attrs, stops, indent) {
	const pad = ' '.repeat(indent);
	const attrLines = Object.entries(attrs).map(([k, v]) => `\n${pad}        android:${k}="${v}"`).join('');
	const items = stops
		.map(([at, color]) => `${pad}        <item android:offset="${num(at)}" android:color="${color}" />`)
		.join('\n');
	return `${pad}<aapt:attr name="android:fillColor">
${pad}    <gradient${attrLines}>
${items}
${pad}    </gradient>
${pad}</aapt:attr>`;
}

const NOTE = "<!-- Built by scripts/logo-assets.mjs from TopifyMark.kt's pieces: edit those, not this. -->";
const ANDROID = 'xmlns:android="http://schemas.android.com/apk/res/android"';
const AAPT = 'xmlns:aapt="http://schemas.android.com/aapt"';

// The adaptive icon's canvas is 108dp; launchers show the middle 72dp through their mask. The
// desktop icon's plate is 920 px across with the mark on it at x2 (540 px), so here the plate is
// the 72dp the mask shows and the mark keeps that proportion: 42.3dp, well inside the 66dp safe
// zone even at its corner arcs.
const MARK_SCALE = (72 / 920) * 2;
const MARK_AT = 54 - 135 * MARK_SCALE;
const markGroup = (body) => `    <group
        android:scaleX="${num(MARK_SCALE)}"
        android:scaleY="${num(MARK_SCALE)}"
        android:translateX="${num(MARK_AT)}"
        android:translateY="${num(MARK_AT)}">
${body}
    </group>`;

const header = (note, size, viewport, aapt = false) => `<?xml version="1.0" encoding="utf-8"?>
${note ? note + '\n' : ''}<vector ${ANDROID}${aapt ? `\n    ${AAPT}` : ''}
    android:width="${size}dp"
    android:height="${size}dp"
    android:viewportWidth="${viewport}"
    android:viewportHeight="${viewport}">`;

/** The vector drawables: each file's path from the repo root, and its content. */
function vectors(sil) {
	const foreground = `${header(NOTE, 108, 108, true)}
${markGroup(`        <path android:pathData="${sil}">
${gradientFill({ type: 'sweep', centerX: 135, centerY: 135 }, sweepStops(), 12)}
        </path>
        <!-- The desktop icon's gloss: light at the top, a little shade at the bottom. -->
        <path android:pathData="${sil}">
${gradientFill({ type: 'linear', startX: 0, startY: 0, endX: 0, endY: 270 }, [[0, '#3DFFFFFF'], [0.5, '#00FFFFFF'], [1, '#29000000']], 12)}
        </path>`)}
</vector>
`;
	// The plate's gradient and the dome of light on it span the 72dp the mask shows.
	const background = `${header(NOTE, 108, 108, true)}
    <path android:pathData="M0,0h108v108h-108z">
${gradientFill({ type: 'linear', startX: 54, startY: 18, endX: 54, endY: 90 }, [[0, '#34333A'], [0.5, '#151417'], [1, '#050506']], 8)}
    </path>
    <path android:pathData="M0,0h108v108h-108z">
${gradientFill({ type: 'radial', centerX: 54, centerY: 25.2, gradientRadius: 57.6 }, [[0, '#1AFFFFFF'], [1, '#00FFFFFF']], 8)}
    </path>
</vector>
`;
	// Compose resources get no comment: Compose Multiplatform parses those files itself.
	const monochrome = (note) => `${header(note, 108, 108)}
${markGroup(`        <path
            android:fillColor="#000000"
            android:pathData="${sil}" />`)}
</vector>
`;
	// Edge to edge but for 15 units round the 270, as a status bar icon wants.
	const mono = (note) => `${header(note, 48, 300)}
    <group
        android:translateX="15"
        android:translateY="15">
        <path
            android:fillColor="#FFFFFF"
            android:pathData="${sil}" />
    </group>
</vector>
`;
	return {
		[`${APP_RES}/drawable/ic_launcher_foreground.xml`]: foreground,
		[`${APP_RES}/drawable/ic_launcher_background.xml`]: background,
		[`${APP_RES}/drawable/monochrome.xml`]: monochrome(NOTE),
		[`${COMPOSE_RES}/drawable/monochrome.xml`]: monochrome(''),
		[`${APP_RES}/drawable/mono.xml`]: mono(NOTE),
		[`${MEDIA3_RES}/drawable/mono.xml`]: mono(NOTE),
		[`${COMPOSE_RES}/drawable/mono.xml`]: mono('')
	};
}

// The mark's farthest point from its centre is on the corner arcs: 85 past their centres, which
// sit 50√2 out.
const REACH = 85 + 50 * Math.SQRT2;

/** The SVGs the PNGs are rendered from, by name. */
function sources(sil) {
	const clip = `<clipPath id="mark"><path d="${sil}"/></clipPath>`;
	const mark = conic(sil, 'mark');
	const placed = (cx, cy, scale, body) => `<g transform="translate(${cx} ${cy}) scale(${num(scale)}) translate(-135 -135)">\n${body}\n</g>`;
	// The desktop's placeholder: the mark in one colour, light top right to full bottom left.
	const holder = (size, cy, bg, ink) => `<svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}" xmlns="http://www.w3.org/2000/svg">
<defs><linearGradient id="shade" gradientUnits="userSpaceOnUse" x1="235" y1="15" x2="35" y2="255">
  <stop offset="0" stop-color="${ink}" stop-opacity=".45"/><stop offset="1" stop-color="${ink}"/>
</linearGradient></defs>
<rect width="${size}" height="${size}" fill="${bg}"/>
${placed(size / 2, cy, HOLDER_MARK / 270, `<path d="${sil}" fill="url(#shade)"/>`)}
</svg>
`;
	return {
		// The desktop's assets/app-icon.svg: the mark at x2 (540 px), lifted 4 px off centre to sit
		// over its own shadow, on a round near-black plate.
		'app-icon': `<svg width="1024" height="1024" viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg">
<defs>
  <linearGradient id="plate-fill" x1="0" y1="0" x2="0" y2="1">
    <stop offset="0" stop-color="#34333a"/><stop offset=".5" stop-color="#151417"/><stop offset="1" stop-color="#050506"/>
  </linearGradient>
  <radialGradient id="dome" cx=".5" cy=".1" r=".8">
    <stop offset="0" stop-color="#fff" stop-opacity=".1"/><stop offset="1" stop-color="#fff" stop-opacity="0"/>
  </radialGradient>
  <linearGradient id="rim" x1="0" y1="0" x2="0" y2="1">
    <stop offset="0" stop-color="#fff" stop-opacity=".32"/><stop offset=".45" stop-color="#fff" stop-opacity=".03"/><stop offset="1" stop-color="#fff" stop-opacity=".08"/>
  </linearGradient>
  <linearGradient id="gloss" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="0" y2="270">
    <stop offset="0" stop-color="#fff" stop-opacity=".24"/><stop offset=".5" stop-color="#fff" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".16"/>
  </linearGradient>
  ${clip}
  <filter id="plate-shadow" x="-10%" y="-10%" width="120%" height="125%" color-interpolation-filters="sRGB">
    <feDropShadow dx="0" dy="8" stdDeviation="8" flood-color="#000" flood-opacity=".4"/>
  </filter>
  <filter id="emboss" x="-20%" y="-20%" width="140%" height="150%" color-interpolation-filters="sRGB">
    <feOffset in="SourceAlpha" dy="8" result="down"/>
    <feComposite in="SourceAlpha" in2="down" operator="out"/>
    <feGaussianBlur stdDeviation="2.5" result="top-edge"/>
    <feFlood flood-color="#fff" flood-opacity=".5"/>
    <feComposite in2="top-edge" operator="in"/>
    <feComposite in2="SourceAlpha" operator="in" result="light"/>
    <feOffset in="SourceAlpha" dy="-10" result="up"/>
    <feComposite in="SourceAlpha" in2="up" operator="out"/>
    <feGaussianBlur stdDeviation="4" result="bottom-edge"/>
    <feFlood flood-color="#3a0020" flood-opacity=".38"/>
    <feComposite in2="bottom-edge" operator="in"/>
    <feComposite in2="SourceAlpha" operator="in" result="shade"/>
    <feGaussianBlur in="SourceAlpha" stdDeviation="14"/>
    <feOffset dy="16" result="drop"/>
    <feFlood flood-color="#000" flood-opacity=".55"/>
    <feComposite in2="drop" operator="in" result="shadow"/>
    <feMerge><feMergeNode in="shadow"/><feMergeNode in="SourceGraphic"/><feMergeNode in="shade"/><feMergeNode in="light"/></feMerge>
  </filter>
</defs>
<circle cx="512" cy="512" r="460" fill="url(#plate-fill)" filter="url(#plate-shadow)"/>
<circle cx="512" cy="512" r="460" fill="url(#dome)"/>
<circle cx="512" cy="512" r="457" fill="none" stroke="url(#rim)" stroke-width="6"/>
<g filter="url(#emboss)">
<g transform="translate(242 238) scale(2)">
${mark}
<rect width="270" height="270" fill="url(#gloss)" clip-path="url(#mark)"/>
</g>
</g>
</svg>
`,
		// The flat mark, small enough that a circle clip (About, the rail) leaves its corner arcs whole.
		'flat': `<svg width="512" height="512" viewBox="0 0 512 512" xmlns="http://www.w3.org/2000/svg">
<defs>${clip}</defs>
${placed(256, 256, 252 / REACH, mark)}
</svg>
`,
		// The desktop's assets/discord/badge.svg.
		'badge': `<svg width="512" height="512" viewBox="0 0 512 512" xmlns="http://www.w3.org/2000/svg">
<defs>${clip}</defs>
<circle cx="256" cy="256" r="256" fill="#141218"/>
${placed(256, 256, 0.9111, mark)}
</svg>
`,
		// The video holders are 1529x860: drawn on a square and cropped to the middle band.
		'holder': holder(860, 430, ...HOLDER_DARK),
		'holder_light': holder(860, 430, ...HOLDER_LIGHT),
		'holder_video': holder(1529, VIDEO_TOP + 430, ...HOLDER_DARK),
		'holder_video_light': holder(1529, VIDEO_TOP + 430, ...HOLDER_LIGHT)
	};
}

// The placeholders keep the old ones' greys: [background, mark].
const HOLDER_DARK = ['#222326', '#3e3e40'];
const HOLDER_LIGHT = ['#dddcd9', '#c1c1bf'];
const HOLDER_MARK = 516; // 60% of the 860 px height
const VIDEO_TOP = 334; // (1529 - 860) / 2, rounded down

function tauriIcon(input, out, pngSizes) {
	execFileSync('cargo', ['tauri', 'icon', input, '-o', out, '--png', pngSizes], { cwd: dirname(input), stdio: 'inherit' });
}

function ffmpeg(input, out, filters) {
	execFileSync('ffmpeg', ['-v', 'error', '-y', '-i', input, ...(filters ? ['-vf', filters] : []), '-pix_fmt', 'rgb24', out]);
}

const DENSITIES = { mdpi: 48, hdpi: 72, xhdpi: 96, xxhdpi: 144, xxxhdpi: 192 };

function renderPngs(sil) {
	const tmp = mkdtempSync(join(tmpdir(), 'topify-logo-'));
	const to = (path) => join(ROOT, path);
	try {
		const svg = {};
		for (const [name, content] of Object.entries(sources(sil))) {
			svg[name] = join(tmp, `${name}.svg`);
			writeFileSync(svg[name], content);
		}

		tauriIcon(svg['app-icon'], join(tmp, 'launcher'), Object.values(DENSITIES).join(','));
		for (const [density, px] of Object.entries(DENSITIES)) {
			for (const file of ['ic_launcher.png', 'ic_launcher_round.png']) {
				copyFileSync(join(tmp, 'launcher', `${px}x${px}.png`), to(`${APP_RES}/mipmap-${density}/${file}`));
			}
		}

		tauriIcon(svg['flat'], join(tmp, 'flat'), '512');
		copyFileSync(join(tmp, 'flat', '512x512.png'), to(`${COMPOSE_RES}/drawable/app_icon.png`));
		copyFileSync(join(tmp, 'flat', '512x512.png'), to(`${APP_RES}/drawable/app_icon.png`));

		tauriIcon(svg['badge'], join(tmp, 'badge'), '512');
		copyFileSync(join(tmp, 'badge', '512x512.png'), to(`${COMPOSE_RES}/drawable/circle_app_icon.png`));

		// Opaque, so stored without alpha.
		for (const name of ['holder', 'holder_light', 'holder_video', 'holder_video_light']) {
			const video = name.startsWith('holder_video');
			const size = video ? 1529 : 860;
			tauriIcon(svg[name], join(tmp, name), String(size));
			ffmpeg(join(tmp, name, `${size}x${size}.png`), to(`${COMPOSE_RES}/drawable/${name}.png`), video ? `crop=1529:860:0:${VIDEO_TOP}` : null);
		}
		copyFileSync(to(`${COMPOSE_RES}/drawable/holder.png`), to(`${APP_RES}/drawable/holder.png`));
		copyFileSync(to(`${COMPOSE_RES}/drawable/holder_video.png`), to(`${APP_RES}/drawable/holder_video.png`));
	} finally {
		rmSync(tmp, { recursive: true, force: true });
	}
}

const sil = readPieces().join('');
for (const [path, content] of Object.entries(vectors(sil))) writeFileSync(join(ROOT, path), content);
renderPngs(sil);
