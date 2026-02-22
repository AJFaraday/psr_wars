package com.example.psrwars

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class GridView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var game: Game? = null
    private val chipsAnimatingOff = mutableListOf<Chip>()
    private var animationProgress = 0f
    var onColumnTappedListener: ((Int) -> Unit)? = null

    private val gridPaint = Paint().apply {
        color = Color.DKGRAY
        strokeWidth = 4f
    }

    private val textPaint = Paint().apply {
        textAlign = Paint.Align.CENTER
    }

    fun setGame(game: Game) {
        this.game = game
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val column = (event.x / (width / 9f)).toInt()
            onColumnTappedListener?.invoke(column)
        }
        return true
    }

    fun animateChipRemoval(chips: List<Chip>, onAnimationEnd: () -> Unit) {
        chipsAnimatingOff.clear()
        chipsAnimatingOff.addAll(chips)

        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 500 // half a second
        animator.addUpdateListener {
            animationProgress = it.animatedValue as Float
            invalidate()
        }
        animator.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                chipsAnimatingOff.clear()
                animationProgress = 0f
                onAnimationEnd()
            }
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })
        animator.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val cellWidth = width / 9f
        val cellHeight = height / 9f
        textPaint.textSize = cellWidth * 0.6f

        drawGrid(canvas, cellWidth, cellHeight)
        drawChips(canvas, cellWidth, cellHeight)
    }

    private fun drawGrid(canvas: Canvas, cellWidth: Float, cellHeight: Float) {
        for (i in 0..9) {
            val x = i * cellWidth
            canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
        }
        for (i in 0..9) {
            val y = i * cellHeight
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
        }
    }

    private fun drawChips(canvas: Canvas, cellWidth: Float, cellHeight: Float) {
        game?.teams?.forEach { team ->
            team.chips.forEach { chip ->
                if (chip in chipsAnimatingOff) {
                    val startX = chip.x * cellWidth
                    val startY = chip.y * cellHeight
                    val distance = height.toFloat()

                    // Fly in the opposite direction of the team
                    val verticalOffset = if (chip.team.direction == Direction.NORTH) {
                        distance * animationProgress
                    } else {
                        -distance * animationProgress
                    }
                    
                    val currentY = startY + verticalOffset
                    drawChipAt(canvas, chip, startX, currentY, cellWidth, cellHeight)
                } else {
                    val x = chip.x * cellWidth
                    val y = chip.y * cellHeight
                    drawChipAt(canvas, chip, x, y, cellWidth, cellHeight)
                }
            }
        }
    }

    private fun drawChipAt(canvas: Canvas, chip: Chip, left: Float, top: Float, cellWidth: Float, cellHeight: Float) {
        val chipBgPaint = Paint().apply { color = chip.team.colour }
        textPaint.alpha = 255 // Make sure text is fully visible

        val right = left + cellWidth
        val bottom = top + cellHeight

        canvas.drawRect(left, top, right, bottom, chipBgPaint)

        val emoji = when (chip.type) {
            ChipType.PAPER -> "📝"
            ChipType.SCISSORS -> "✂️"
            ChipType.ROCK -> "🪨"
        }
        val centerX = left + cellWidth / 2
        val centerY = top + cellHeight / 2
        val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(emoji, centerX, textY, textPaint)
    }
}