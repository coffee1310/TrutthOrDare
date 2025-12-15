package com.example.truthordare.ui.wheel


import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.truthordare.R
import kotlin.math.cos
import kotlin.math.sin

class FortuneWheelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var players: List<String> = emptyList()
    private var rotationAngle: Float = 0f
    private var selectedSector: Int = -1

    // Кисти
    private val sectorPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sectorBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sectorHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val innerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val decorationPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val wheelColors = listOf(
        ContextCompat.getColor(context, R.color.wheel_purple_1),
        ContextCompat.getColor(context, R.color.wheel_purple_2),
        ContextCompat.getColor(context, R.color.wheel_purple_3),
        ContextCompat.getColor(context, R.color.wheel_blue_1),
        ContextCompat.getColor(context, R.color.wheel_blue_2),
        ContextCompat.getColor(context, R.color.wheel_red_1),
        ContextCompat.getColor(context, R.color.wheel_red_2),
        ContextCompat.getColor(context, R.color.wheel_pink),
        ContextCompat.getColor(context, R.color.theme_purple_light),
        ContextCompat.getColor(context, R.color.theme_blue_light)
    )

    init {
        setupPaints()
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    private fun setupPaints() {
        sectorPaint.style = Paint.Style.FILL
        sectorPaint.isAntiAlias = true

        sectorBorderPaint.style = Paint.Style.STROKE
        sectorBorderPaint.strokeWidth = 3f
        sectorBorderPaint.color = Color.WHITE
        sectorBorderPaint.alpha = 150

        sectorHighlightPaint.style = Paint.Style.FILL
        sectorHighlightPaint.color = Color.WHITE
        sectorHighlightPaint.alpha = 50

        textPaint.color = Color.WHITE
        textPaint.textSize = 34f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.setShadowLayer(5f, 2f, 2f, Color.argb(150, 0, 0, 0))

        centerPaint.style = Paint.Style.FILL
        centerPaint.isAntiAlias = true

        pointerPaint.style = Paint.Style.FILL
        pointerPaint.isAntiAlias = true
        pointerPaint.color = ContextCompat.getColor(context, R.color.accent_gold)

        outerRingPaint.style = Paint.Style.STROKE
        outerRingPaint.strokeWidth = 6f
        outerRingPaint.color = ContextCompat.getColor(context, R.color.theme_purple_light)
        outerRingPaint.isAntiAlias = true

        innerRingPaint.style = Paint.Style.STROKE
        innerRingPaint.strokeWidth = 3f
        innerRingPaint.color = ContextCompat.getColor(context, R.color.theme_blue_light)
        innerRingPaint.isAntiAlias = true

        decorationPaint.style = Paint.Style.FILL
        decorationPaint.color = ContextCompat.getColor(context, R.color.accent_silver)
        decorationPaint.isAntiAlias = true
    }

    fun setPlayers(playerList: List<String>) {
        players = playerList
        invalidate()
    }

    override fun setRotation(angle: Float) {
        rotationAngle = angle
        invalidate()
    }

    fun setSelectedSector(sector: Int) {
        selectedSector = sector
        invalidate()
    }

    fun spinToSector(sector: Int, duration: Long = 3500L) {
        if (players.isEmpty() || sector !in players.indices) return

        val sectorAngle = 360f / players.size
        val targetAngle = 360f * 6 + (sectorAngle * sector)

        val animator = ValueAnimator.ofFloat(rotationAngle, targetAngle)
        animator.duration = duration
        animator.interpolator = android.view.animation.DecelerateInterpolator(1.8f)

        animator.addUpdateListener {
            rotationAngle = it.animatedValue as Float
            invalidate()
        }

        animator.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (players.isEmpty()) return

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = (minOf(width, height) * 0.8f) / 2f
        val sectors = players.size
        val sectorAngle = 360f / sectors

        val backgroundGradient = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            ContextCompat.getColor(context, R.color.theme_purple_dark),
            ContextCompat.getColor(context, R.color.theme_background),
            Shader.TileMode.CLAMP
        )
        canvas.drawPaint(Paint().apply {
            shader = backgroundGradient
            isAntiAlias = true
        })

        canvas.drawCircle(centerX, centerY, radius + 12, outerRingPaint)

        canvas.drawCircle(centerX, centerY, radius - 8, innerRingPaint)

        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.rotate(rotationAngle)

        for (i in 0 until sectors) {
            val startAngle = i * sectorAngle
            val sweepAngle = sectorAngle - 0.5f

            val colorIndex = i % wheelColors.size
            sectorPaint.color = wheelColors[colorIndex]

            val rectF = RectF(-radius, -radius, radius, radius)
            canvas.drawArc(rectF, startAngle, sweepAngle, true, sectorPaint)

            canvas.drawArc(rectF, startAngle, sweepAngle, true, sectorBorderPaint)

            if (i == selectedSector) {
                canvas.drawArc(rectF, startAngle, sweepAngle, true, sectorHighlightPaint)
            }

            val textRadius = radius * 0.55f
            val textAngle = startAngle + sectorAngle / 2
            val textX = textRadius * cos(Math.toRadians(textAngle.toDouble())).toFloat()
            val textY = textRadius * sin(Math.toRadians(textAngle.toDouble())).toFloat()

            canvas.save()
            canvas.translate(textX, textY)
            canvas.rotate(textAngle + 90)

            val playerName = players[i]
            val displayText = if (playerName.length > 8) {
                "${playerName.substring(0, 7)}…"
            } else {
                playerName
            }

            canvas.drawText(displayText, 0f, 0f, textPaint)
            canvas.restore()

            val decorationRadius = radius * 0.92f
            val decorationAngle = startAngle + sectorAngle / 2
            val decorationX = decorationRadius * cos(Math.toRadians(decorationAngle.toDouble())).toFloat()
            val decorationY = decorationRadius * sin(Math.toRadians(decorationAngle.toDouble())).toFloat()

            canvas.drawCircle(decorationX, decorationY, 5f, decorationPaint)

            val dotBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
                color = ContextCompat.getColor(context, R.color.accent_gold)
            }
            canvas.drawCircle(decorationX, decorationY, 5f, dotBorderPaint)
        }

        canvas.restore()

        val centerRadius = radius * 0.14f
        val centerGradient = RadialGradient(
            centerX, centerY, centerRadius,
            intArrayOf(
                ContextCompat.getColor(context, R.color.theme_purple_light),
                ContextCompat.getColor(context, R.color.theme_purple)
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        centerPaint.shader = centerGradient
        canvas.drawCircle(centerX, centerY, centerRadius, centerPaint)

        val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, R.color.theme_red)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, centerRadius * 0.4f, centerDotPaint)

        val pointerLength = radius * 1.2f
        val pointerPath = Path()
        pointerPath.moveTo(centerX, centerY - pointerLength)
        pointerPath.lineTo(centerX - 25f, centerY - pointerLength + 60f)
        pointerPath.lineTo(centerX + 25f, centerY - pointerLength + 60f)
        pointerPath.close()

        val pointerGradient = LinearGradient(
            centerX, centerY - pointerLength,
            centerX, centerY - pointerLength + 60f,
            intArrayOf(
                ContextCompat.getColor(context, R.color.accent_gold),
                ContextCompat.getColor(context, R.color.theme_red)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        pointerPaint.shader = pointerGradient

        pointerPaint.setShadowLayer(10f, 0f, 5f, Color.argb(100, 0, 0, 0))
        canvas.drawPath(pointerPath, pointerPaint)

        val pointerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.WHITE
        }
        canvas.drawPath(pointerPath, pointerBorderPaint)

        val pointerAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, R.color.theme_red)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY - pointerLength + 15f, 10f, pointerAccentPaint)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredSize = 600

        val width = when (MeasureSpec.getMode(widthMeasureSpec)) {
            MeasureSpec.EXACTLY -> MeasureSpec.getSize(widthMeasureSpec)
            MeasureSpec.AT_MOST -> minOf(desiredSize, MeasureSpec.getSize(widthMeasureSpec))
            else -> desiredSize
        }

        val height = when (MeasureSpec.getMode(heightMeasureSpec)) {
            MeasureSpec.EXACTLY -> MeasureSpec.getSize(heightMeasureSpec)
            MeasureSpec.AT_MOST -> minOf(desiredSize, MeasureSpec.getSize(heightMeasureSpec))
            else -> desiredSize
        }

        setMeasuredDimension(width, height)
    }
}