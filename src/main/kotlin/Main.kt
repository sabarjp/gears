package main.kotlin

import kotlin.math.abs
import kotlin.math.pow

data class GearCombo(val motorGear: Double, val counterShaftGear: Double, val rpms: List<Double>)

fun main() {
    val motorRpm = 1750
    val potentialGears = listOf(1.75, 2.0, 2.25, 2.5, 2.75, 3.0, 3.25, 3.5, 4.0, 4.5, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0)
    val stepPulley = listOf(2.0 / 4.0, 2.5 / 3.5, 3.5 / 2.5, 4.0 / 2.0)

    val counterShaftOptions = 2
    val rpmMin = 200.0
    val rpmMax = 2350.0

    val allCombos = buildAllCombos(motorRpm, potentialGears, stepPulley)

    val best = allCombos.combinations(counterShaftOptions)
        .minByOrNull { comboSet ->
            val combinedRpms = comboSet.flatMap { it.rpms }
            scoreDistribution(combinedRpms, rpmMin, rpmMax)
        }

    println("Best combination:")
    best?.forEach {
        println("Motor: ${it.motorGear}, Countershaft: ${it.counterShaftGear}, RPMs: ${it.rpms.map { r -> "%.1f".format(r) }}")
    }
}

// Generate all possible gear combos
fun buildAllCombos(motorRpm: Int, gears: List<Double>, steps: List<Double>): List<GearCombo> {
    val combos = mutableListOf<GearCombo>()
    for (m in gears) {
        for (c in gears) {
            val base = motorRpm * (m / c)
            val rpms = steps.map { it * base }
            combos.add(GearCombo(m, c, rpms))
        }
    }
    return combos
}

// Scoring with out-of-range penalty + edge coverage penalty
fun scoreDistribution(rpms: List<Double>, min: Double, max: Double): Double {
    val inRange = rpms.filter { it in min..max }
    val outRangeCount = rpms.size - inRange.size

    if (inRange.isEmpty()) return Double.MAX_VALUE

    val numBuckets = rpms.size
    val bucketSize = (max - min) / numBuckets
    val counts = IntArray(numBuckets)

    for (rpm in inRange) {
        val index = ((rpm - min) / bucketSize).toInt().coerceIn(0, numBuckets - 1)
        counts[index]++
    }

    val ideal = 1.0
    val variance = counts.map { (it - ideal).pow(2) }.sum()

    val lowEdge = min + (0.125 * min)  // e.g. 330
    val highEdge = max - (0.125 * (max - min)) // e.g. 2370

    val edgePenalty = abs(rpms.min() - min) + abs(max - rpms.max()) * 0.75

    return variance + (outRangeCount * 1000.0) + edgePenalty
}

// Generate all k-combinations from a list (non-recursive)
fun <T> List<T>.combinations(k: Int): Sequence<List<T>> = sequence {
    val n = this@combinations.size
    if (k > n) return@sequence
    val indices = IntArray(k) { it }
    while (true) {
        yield(indices.map { this@combinations[it] })
        var i = k - 1
        while (i >= 0 && indices[i] == n - k + i) i--
        if (i < 0) break
        indices[i]++
        for (j in i + 1 until k) indices[j] = indices[j - 1] + 1
    }
}
