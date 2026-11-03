package com.mooncademy.application.module.race.bo

import com.mooncademy.application.module.race.entity.Race

interface RaceProvider {
    fun fetchRaces(): List<Race>
}
