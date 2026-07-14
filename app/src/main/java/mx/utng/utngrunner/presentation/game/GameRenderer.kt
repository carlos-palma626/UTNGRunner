package mx.utng.utngrunner.presentation.game

import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import mx.utng.utngrunner.domain.model.GameState
import mx.utng.utngrunner.domain.model.Player
import mx.utng.utngrunner.domain.model.Obstacle
import mx.utng.utngrunner.domain.model.Coin
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

class GameColors {
    val skyStart = Color(0xFF0D1B4A)
    val skyEnd = Color(0xFF1A237E)
    val ground = Color(0xFF3E2723)
    val groundTop = Color(0xFF4CAF50)
    val coin = Color(0xFFFFD700)
    val obstacle = Color(0xFFD32F2F)
    val text = Color.White
    val accent = Color(0xFFF9A825)
}

object GameRenderer {

    private val COLORS = GameColors()

    fun draw(canvas: Canvas, size: Size, state: GameState, frame: Long) {
        drawBackground(canvas, size)
        drawGround(canvas, size)
        drawCoins(canvas, state.coins, frame)
        drawObstacles(canvas, state.obstacles)
        drawPlayer(canvas, state.player, frame)
        drawHUD(canvas, size, state)
    }

    private fun drawBackground(canvas: Canvas, size: Size) {
        val paint = Paint().apply {
            shader = LinearGradientShader(
                from = Offset(0f, 0f),
                to = Offset(0f, size.height),
                colors = listOf(COLORS.skyStart, COLORS.skyEnd)
            )
        }
        canvas.drawRect(Rect(Offset.Zero, size), paint)
    }

    private fun drawGround(canvas: Canvas, size: Size) {
        val floorY = Player.FLOOR_Y + 20f
        
        val paintGround = Paint().apply {
            color = COLORS.ground
        }
        canvas.drawRect(Rect(0f, floorY, size.width, size.height), paintGround)

        val paintGrass = Paint().apply {
            color = COLORS.groundTop
        }
        canvas.drawRect(Rect(0f, floorY, size.width, floorY + 4f), paintGrass)
    }

    private fun drawCoins(canvas: Canvas, coins: List<Coin>, frame: Long) {
        coins.forEach { coin ->
            if (!coin.collected) {
                val bob = sin(frame * 0.2f + coin.phase) * 3f
                
                val nativePaint = android.graphics.Paint().apply {
                    color = COLORS.coin.toArgb()
                    isAntiAlias = true
                    style = android.graphics.Paint.Style.FILL
                }
                canvas.nativeCanvas.drawCircle(coin.x, coin.y + bob, 8f, nativePaint)

                val innerPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.rgb(255, 165, 0)
                    isAntiAlias = true
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = 2f
                }
                canvas.nativeCanvas.drawCircle(coin.x, coin.y + bob, 8f, innerPaint)
            }
        }
    }

    private fun drawObstacles(canvas: Canvas, obstacles: List<Obstacle>) {
        val floorY = Player.FLOOR_Y + 20f
        obstacles.forEach { o ->
            val nativePaint = android.graphics.Paint().apply {
                color = COLORS.obstacle.toArgb()
                isAntiAlias = true
                style = android.graphics.Paint.Style.FILL
            }
            val left = o.x
            val top = floorY - o.height
            val right = o.x + o.width
            val bottom = floorY
            
            canvas.nativeCanvas.drawRect(left, top, right, bottom, nativePaint)

            val textPaint = android.graphics.Paint().apply {
                color = Color.White.toArgb()
                textSize = 10f
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.nativeCanvas.drawText(o.type.label, o.x + o.width / 2f, floorY - o.height / 2f + 4f, textPaint)
        }
    }

    private fun drawPlayer(canvas: Canvas, player: Player, frame: Long) {
        val alpha = if (player.isInvincible && (frame / 4) % 2 == 0L) 0.3f else 1f
        val legSwing = if (player.isJumping) 0f else sin(frame * 0.3f) * 8f
        val yPos = player.y

        val bodyPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(230, 81, 0)
            this.alpha = (alpha * 255).toInt()
            isAntiAlias = true
        }
        val bodyTop = if (player.isSliding) yPos + 2f else yPos - 10f
        val bodyBot = yPos + 14f
        canvas.nativeCanvas.drawRect(player.x - 6f, bodyTop, player.x + 14f, bodyBot, bodyPaint)

        val helmetPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(26, 35, 126)
            this.alpha = (alpha * 255).toInt()
            isAntiAlias = true
        }
        val helmetTop = if (player.isSliding) yPos - 10f else yPos - 24f
        val helmetBot = if (player.isSliding) yPos + 2f else yPos - 14f
        canvas.nativeCanvas.drawRect(player.x - 5f, helmetTop, player.x + 13f, helmetBot, helmetPaint)

        val visorPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.rgb(0, 188, 212)
            this.alpha = (alpha * 255).toInt()
            isAntiAlias = true
        }
        val visorTop = if (player.isSliding) yPos - 7f else yPos - 21f
        val visorBot = if (player.isSliding) yPos - 2f else yPos - 16f
        canvas.nativeCanvas.drawRect(player.x + 3f, visorTop, player.x + 11f, visorBot, visorPaint)

        val legPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            this.alpha = (alpha * 255).toInt()
            isAntiAlias = true
            strokeWidth = 3f
        }
        canvas.nativeCanvas.drawLine(player.x - 2f, yPos + 14f, player.x - 2f - legSwing, yPos + 22f, legPaint)
        canvas.nativeCanvas.drawLine(player.x + 8f, yPos + 14f, player.x + 8f + legSwing, yPos + 22f, legPaint)
    }

    private fun drawHUD(canvas: Canvas, size: Size, state: GameState) {
        val cx = size.width / 2f

        drawCenteredText(canvas, getSystemTime(), cx, 30f, 14f, Color.White)

        drawCenteredText(canvas, "${state.score} pts", cx, size.height - 24f, 13f, COLORS.accent)

        val hrText = "❤️ ${state.heartRate}"
        drawCenteredText(canvas, hrText, size.width - 32f, size.height / 2f, 11f, Color.White)

        val lvlText = "NIVEL ${state.level}"
        drawCenteredText(canvas, lvlText, 36f, size.height / 2f, 11f, COLORS.accent)

        repeat(state.lives) { i ->
            drawHeart(canvas, 24f + i * 16f, 50f)
        }
    }

    private fun drawCenteredText(canvas: Canvas, text: String, x: Float, y: Float, textSize: Float, color: Color) {
        val nativePaint = android.graphics.Paint().apply {
            this.color = color.toArgb()
            this.textSize = textSize * 1.5f
            this.textAlign = android.graphics.Paint.Align.CENTER
            this.isAntiAlias = true
            this.typeface = Typeface.DEFAULT_BOLD
        }
        canvas.nativeCanvas.drawText(text, x, y, nativePaint)
    }

    private fun getSystemTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun drawHeart(canvas: Canvas, x: Float, y: Float) {
        val nativePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.RED
            isAntiAlias = true
            style = android.graphics.Paint.Style.FILL
        }
        val path = android.graphics.Path().apply {
            moveTo(x, y + 3f)
            cubicTo(x - 5f, y - 3f, x - 10f, y + 1f, x, y + 9f)
            cubicTo(x + 10f, y + 1f, x + 5f, y - 3f, x, y + 3f)
        }
        canvas.nativeCanvas.drawPath(path, nativePaint)
    }
}
