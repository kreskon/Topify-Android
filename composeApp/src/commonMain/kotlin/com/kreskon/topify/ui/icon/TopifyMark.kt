package com.kreskon.topify.ui.icon

/**
 * Topify's logo: six pieces of a pinwheel, clockwise from the top, on a square grid of 85-unit
 * cells with a 100x100 opening in the middle, [SIZE] units square. The corner quarters are true
 * arcs of radius 85; the two inner fillets are arcs of radius 30, tangent to the edges they join,
 * and ride with the square next to them, in one outline with it. Pieces that touch share their
 * edge exactly and never overlap. The same pieces as the desktop app's LogoMark.svelte.
 *
 * scripts/logo-assets.mjs builds every drawn copy of the mark (launcher and notification icons,
 * the logo and placeholder images) from [PIECES]: edit them here, then run it.
 */
object TopifyMark {
    const val SIZE = 270f

    val PIECES =
        listOf(
            "M100 0H185V85H100Z",
            "M185 0A85 85 0 0 1 270 85H185Z",
            "M155 85H270V170H185V115A30 30 0 0 0 155 85Z",
            "M85 185H170V270H85Z",
            "M85 270A85 85 0 0 1 0 185H85Z",
            "M0 100H85V155A30 30 0 0 0 115 185H0Z",
        )

    /**
     * The pieces as one path. Two shapes that meet each cover the pixel on their edge only in
     * part, so the page shows through a hairline between them; the pieces all run clockwise, so
     * in one path an edge two of them share cancels out and there is no hairline.
     */
    val SILHOUETTE = PIECES.joinToString("")
}
