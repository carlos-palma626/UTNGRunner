package mx.utng.utngrunner.presentation.game

import org.junit.Assert.*
import org.junit.Test
import mx.utng.utngrunner.domain.model.GameState
import mx.utng.utngrunner.domain.model.GamePhase
import mx.utng.utngrunner.domain.model.Player
import mx.utng.utngrunner.domain.model.Obstacle
import mx.utng.utngrunner.domain.model.ObstacleType

class GameEngineTest {

    @Test
    fun playerFallsDueToGravity() {
        val state = GameState(phase = GamePhase.PLAYING,
            player = Player(y = 100f, velocityY = 0f))
        val next = GameEngine.update(state, frame = 0)
        assertTrue(next.player.y > 100f)  // cayó
    }

    @Test
    fun scoreIncreasesEveryFrame() {
        val state = GameState(phase = GamePhase.PLAYING, score = 0)
        val next = GameEngine.update(state, frame = 0)
        assertEquals(1, next.score)
    }

    @Test
    fun levelIncreasesAtScore300() {
        val state = GameState(phase = GamePhase.PLAYING, score = 299)
        val next = GameEngine.update(state, frame = 0)
        assertEquals(2, next.level)
    }

    @Test
    fun livesDecreaseOnObstacleCollision() {
        val obstacle = Obstacle(x = Player(y = 160f).x - 5f,
            width = 20, height = 35, type = ObstacleType.TAREA)
        val state = GameState(phase = GamePhase.PLAYING,
            player = Player(y = 160f, isInvincible = false),
            obstacles = listOf(obstacle), lives = 3)
        val next = GameEngine.update(state, frame = 0)
        assertTrue(next.lives < 3)
    }

    @Test
    fun gameOverWhenLivesReachZero() {
        val state = GameState(phase = GamePhase.PLAYING, lives = 0)
        val next = GameEngine.update(state, frame = 0)
        assertEquals(GamePhase.DEAD, next.phase)
    }
}
