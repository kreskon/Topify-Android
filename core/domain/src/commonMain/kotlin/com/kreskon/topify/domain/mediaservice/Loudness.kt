package com.kreskon.topify.domain.mediaservice

/**
 * Volume normalization's gain, in millibels, for a track YouTube measured at [loudnessDb]: what
 * brings it to 0 dB. A reading past ±20 dB is not trusted and leaves the track as it is.
 */
fun normalizeGainMb(loudnessDb: Float?): Int {
    val mb = ((loudnessDb ?: 0f) * 100).toInt()
    return if (mb in -2000..2000) -mb else 0
}

/**
 * The gain for the audio session every player shares while a crossfade is on (upstream #79). The
 * outgoing track still plays near full when the incoming one's gain arrives, so a gain that is
 * higher than the current one would make the outgoing track jump up: the quieter of the two holds
 * until the fade ends, then the incoming track's own goes on ([gainSteps]).
 */
fun gainDuringFade(
    currentMb: Int,
    nextMb: Int,
): Int = minOf(currentMb, nextMb)

/**
 * The gains to walk through from [fromMb] to [toMb], at most [stepMb] apart, ending on [toMb], so
 * a track turned down during a fade comes back up without a jump. Turning down is one step: it
 * cannot make anything louder.
 */
fun gainSteps(
    fromMb: Int,
    toMb: Int,
    stepMb: Int,
): List<Int> {
    if (fromMb == toMb) return emptyList()
    if (toMb < fromMb) return listOf(toMb)
    return generateSequence(fromMb + stepMb) { it + stepMb }
        .takeWhile { it < toMb }
        .toList() + toMb
}
