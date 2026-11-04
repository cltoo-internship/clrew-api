package com.mooncademy.application.util

import kotlin.math.roundToInt

object DistanceUtils {
    private const val METERS_PER_KM = 1000

    fun toDistanceM(distanceKm: Double): Int = (distanceKm * METERS_PER_KM).roundToInt()

    fun toDistanceKm(distanceM: Int): Double = distanceM / METERS_PER_KM.toDouble()
}
