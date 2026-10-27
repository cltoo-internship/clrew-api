package com.mooncademy.application.module.race.repository

import com.mooncademy.application.module.race.entity.Race
import org.springframework.data.jpa.repository.JpaRepository

interface RaceJpaRepository : JpaRepository<Race, Long>
