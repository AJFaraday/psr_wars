package com.example.psrwars

import androidx.annotation.ColorInt

enum class Direction {
    NORTH, SOUTH
}

enum class ChipType {
    PAPER, SCISSORS, ROCK
}

class Team(
    val name: String,
    val direction: Direction,
    @ColorInt val colour: Int,
    var lives: Int = 10,
    var spawnIndex: Int = 4,
    var spawnType: ChipType = ChipType.ROCK
) {
    val chips: MutableList<Chip> = mutableListOf()

    fun createChip(x: Int, y: Int, type: ChipType) {
        chips.add(Chip(this, x, y, type))
    }
}

data class Chip(
    val team: Team,
    var x: Int,
    var y: Int,
    val type: ChipType
)