package com.example.psrwars

import androidx.core.graphics.toColorInt
import kotlin.math.abs

data class Move(val chip: Chip, val nextX: Int, val nextY: Int)

class Game {
    val teams: List<Team>
    private var currentTeamIndex = 0

    init {
        val team1 = Team(
            name = "Red",
            direction = Direction.NORTH,
            colour = "#EF9A9A".toColorInt(),
            spawnIndex = 4,
            spawnType = ChipType.PAPER
        )

        val team2 = Team(
            name = "Blue",
            direction = Direction.SOUTH,
            colour = "#90CAF9".toColorInt(),
            spawnIndex = 4,
            spawnType = ChipType.SCISSORS
        )

        teams = listOf(team1, team2)
    }

    fun restart() {
        teams.forEach { it.chips.clear() }
        currentTeamIndex = 0
    }

    fun turn(): List<Chip> {
        val currentTeam = teams[currentTeamIndex]

        val (allChips, occupiedSpaces) = getChipInfo()
        spawnPhase(currentTeam, occupiedSpaces)

        val chipsToRemove = mutableSetOf<Chip>()
        chipsToRemove.addAll(attackPhase(getChipInfo().first))

        movePhase(currentTeam, getChipInfo().first)

        chipsToRemove.addAll(attackPhase(getChipInfo().first))

        cleanupPhase()

        currentTeamIndex = (currentTeamIndex + 1) % teams.size
        return chipsToRemove.toList()
    }

    private fun getChipInfo(): Pair<List<Chip>, Set<Pair<Int, Int>>> {
        val allChips = teams.flatMap { it.chips }
        val occupiedSpaces = allChips.map { it.x to it.y }.toSet()
        return Pair(allChips, occupiedSpaces)
    }

    private fun spawnPhase(currentTeam: Team, occupiedSpaces: Set<Pair<Int, Int>>) {
        val spawnX = currentTeam.spawnIndex
        val spawnY = if (currentTeam.direction == Direction.NORTH) 9 else -1

        if (!occupiedSpaces.contains(spawnX to spawnY)) {
            currentTeam.createChip(spawnX, spawnY, currentTeam.spawnType)
        }
    }

    fun removeChips(chipsToRemove: List<Chip>) {
        teams.forEach { team ->
            team.chips.removeAll(chipsToRemove)
        }
    }

    private fun movePhase(currentTeam: Team, allChips: List<Chip>) {
        val occupiedSpaces = allChips.map { it.x to it.y }.toSet()
        val moves = currentTeam.chips.map { chip ->
            val nextY = if (chip.team.direction == Direction.NORTH) chip.y - 1 else chip.y + 1
            Move(chip, chip.x, nextY)
        }

        val validMoves = moves.filter { move ->
            !occupiedSpaces.contains(move.nextX to move.nextY)
        }

        validMoves.forEach { move ->
            move.chip.x = move.nextX
            move.chip.y = move.nextY
        }
    }

    private fun attackPhase(allChips: List<Chip>): List<Chip> {
        val chipsToRemove = mutableSetOf<Chip>()

        for (attacker in allChips) {
            val targetType = getTargetType(attacker.type)
            for (potentialTarget in allChips) {
                if (attacker.team != potentialTarget.team &&
                    isAdjacent(attacker, potentialTarget) &&
                    potentialTarget.type == targetType) {
                    chipsToRemove.add(potentialTarget)
                }
            }
        }
        return chipsToRemove.toList()
    }

    private fun cleanupPhase() {
        teams.forEach { team ->
            team.chips.removeIf { chip ->
                chip.x < 0 || chip.x > 8 || chip.y < 0 || chip.y > 8
            }
        }
    }

    private fun isAdjacent(chip1: Chip, chip2: Chip): Boolean {
        val dx = abs(chip1.x - chip2.x)
        val dy = abs(chip1.y - chip2.y)
        return dx <= 1 && dy <= 1 && chip1 !== chip2
    }

    private fun getTargetType(chipType: ChipType): ChipType {
        return when (chipType) {
            ChipType.ROCK -> ChipType.SCISSORS
            ChipType.SCISSORS -> ChipType.PAPER
            ChipType.PAPER -> ChipType.ROCK
        }
    }
}