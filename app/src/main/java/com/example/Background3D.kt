package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BokehOrb(
  var x: Float,
  var y: Float,
  val radius: Float,
  val vx: Float,
  val vy: Float,
  val phase: Float,
  val tintIndex: Int,
)

private data class WavePoint(
  val pos: Offset,
  val crest: Float,
  val depthFade: Float,
)

@Composable
fun Futuristic3DBackground(
  isDark: Boolean,
  modifier: Modifier = Modifier,
) {
  val orbs = remember {
    val rnd = Random(108)
    List(10) { idx ->
      BokehOrb(
        x = rnd.nextFloat(),
        y = rnd.nextFloat() * 0.7f,
        radius = rnd.nextFloat() * 68f + 34f,
        vx = (rnd.nextFloat() - 0.5f) * 0.0005f,
        vy = (rnd.nextFloat() - 0.5f) * 0.0003f,
        phase = rnd.nextFloat() * (2f * PI.toFloat()),
        tintIndex = idx % 3,
      )
    }
  }

  var time by remember { mutableFloatStateOf(0f) }
  var parallaxX by remember { mutableFloatStateOf(0f) }
  var parallaxY by remember { mutableFloatStateOf(0f) }
  var tick by remember { mutableStateOf(0L) }

  LaunchedEffect(Unit) {
    while (true) {
      withFrameNanos { frameTime ->
        time += 0.017f
        for (o in orbs) {
          o.x += o.vx
          o.y += o.vy
          if (o.x < -0.1f) o.x = 1.1f
          if (o.x > 1.1f) o.x = -0.1f
          if (o.y < -0.05f) o.y = 0.74f
          if (o.y > 0.74f) o.y = -0.05f
        }
        tick = frameTime
      }
    }
  }

  val bgTop = if (isDark) Color(0xFF040712) else Color(0xFFF8FAFC)
  val bgMid = if (isDark) Color(0xFF071126) else Color(0xFFEEF3FB)
  val bgBot = if (isDark) Color(0xFF09182E) else Color(0xFFE4EEF9)

  val sapphire = if (isDark) Color(0xFF3B82F6) else Color(0xFF2563EB)
  val teal = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
  val lavender = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
  val crestSparkle = if (isDark) Color(0xFFE0F2FE) else Color(0xFF2563EB)
  val ribColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E40AF)

  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectDragGestures { _, dragAmount ->
            parallaxX = (parallaxX + dragAmount.x * 0.0022f).coerceIn(-0.9f, 0.9f)
            parallaxY = (parallaxY + dragAmount.y * 0.0018f).coerceIn(-0.6f, 0.6f)
          }
        }
  ) {
    @Suppress("UNUSED_EXPRESSION")
    tick

    val w = size.width
    val h = size.height
    val unit = size.minDimension * 0.30f

    // 1. Clean atmospheric sky gradient
    drawRect(
      brush = Brush.verticalGradient(listOf(bgTop, bgMid, bgBot)),
      size = size,
    )

    // 2. Soft Aurora horizon clouds
    val cloud1Center = Offset(w * 0.25f + parallaxX * 36f, h * 0.32f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(sapphire.copy(alpha = if (isDark) 0.22f else 0.11f), Color.Transparent),
        center = cloud1Center,
        radius = size.maxDimension * 0.48f,
      ),
      center = cloud1Center,
      radius = size.maxDimension * 0.48f,
    )

    val cloud2Center = Offset(w * 0.78f - parallaxX * 30f, h * 0.50f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(teal.copy(alpha = if (isDark) 0.20f else 0.10f), Color.Transparent),
        center = cloud2Center,
        radius = size.maxDimension * 0.46f,
      ),
      center = cloud2Center,
      radius = size.maxDimension * 0.46f,
    )

    val cloud3Center = Offset(w * 0.5f, h * 0.20f + parallaxY * 22f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(lavender.copy(alpha = if (isDark) 0.14f else 0.07f), Color.Transparent),
        center = cloud3Center,
        radius = size.maxDimension * 0.40f,
      ),
      center = cloud3Center,
      radius = size.maxDimension * 0.40f,
    )

    // 3. Soft Depth-of-Field Bokeh Orbs
    for (o in orbs) {
      val ox = o.x * w + parallaxX * (16f + o.tintIndex * 8f)
      val oy = o.y * h + sin(time * 0.6f + o.phase) * 14f + parallaxY * 12f
      val col = when (o.tintIndex) {
        0 -> teal
        1 -> sapphire
        else -> lavender
      }
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            col.copy(alpha = if (isDark) 0.18f else 0.10f),
            col.copy(alpha = if (isDark) 0.05f else 0.03f),
            Color.Transparent,
          ),
          center = Offset(ox - o.radius * 0.2f, oy - o.radius * 0.2f),
          radius = o.radius,
        ),
        center = Offset(ox, oy),
        radius = o.radius,
      )
    }

    // 4. 3D Flowing Aurora Ribbon Wave Mesh (back-to-front painter's order)
    val cols = 34
    val rows = 22
    val fov = 4.6f

    val grid = Array(rows) { rz ->
      val nz = rz.toFloat() / (rows - 1)
      val fade = 1f - nz
      Array(cols) { cx ->
        val nx = (cx.toFloat() / (cols - 1) - 0.5f) * 2f
        val wave1 = sin(nx * 3.3f + time * 0.95f + nz * 2.3f) * 0.46f
        val wave2 = cos(nx * 2.1f - time * 0.65f - nz * 4.2f) * 0.36f
        val wave3 = sin((nx + nz) * 4.6f + time * 1.1f) * 0.16f
        val crest = (wave1 + wave2 + wave3) * (0.55f + nz * 0.65f)

        val worldX = nx * 5.6f + parallaxX * 0.9f * (1f - nz * 0.35f)
        val worldZ = 1.6f + nz * 9.8f
        val worldY = 1.95f - crest + parallaxY * 0.45f * (1f - nz * 0.5f)

        val scale = fov / (fov + worldZ)
        WavePoint(
          pos = Offset(w * 0.5f + worldX * unit * scale, h * 0.48f + worldY * unit * scale),
          crest = crest,
          depthFade = fade,
        )
      }
    }

    val ribbonPath = Path()
    for (rz in rows - 1 downTo 0) {
      val row = grid[rz]
      val fade = 1f - rz.toFloat() / rows
      val rowAlpha = (if (isDark) 0.16f else 0.12f) + fade * (if (isDark) 0.58f else 0.40f)

      ribbonPath.reset()
      for (cx in 0 until cols) {
        val pt = row[cx].pos
        if (cx == 0) ribbonPath.moveTo(pt.x, pt.y) else ribbonPath.lineTo(pt.x, pt.y)
      }

      drawPath(
        path = ribbonPath,
        brush = Brush.horizontalGradient(
          colors = listOf(
            sapphire.copy(alpha = rowAlpha),
            teal.copy(alpha = rowAlpha),
            lavender.copy(alpha = rowAlpha),
          )
        ),
        style = Stroke(width = 1.0f + fade * 2.2f, cap = StrokeCap.Round),
      )

      // Cross-mesh perspective ribs
      if (rz < rows - 1) {
        val nextRow = grid[rz + 1]
        val ribAlpha = fade * (if (isDark) 0.20f else 0.11f)
        for (cx in 0 until cols step 2) {
          drawLine(
            color = ribColor.copy(alpha = ribAlpha),
            start = row[cx].pos,
            end = nextRow[cx].pos,
            strokeWidth = 0.8f + fade * 0.6f,
          )
        }
      }

      // Luminous crest sparkles on wave peaks
      for (cx in 0 until cols step 2) {
        val wp = row[cx]
        if (wp.crest > 0.14f) {
          val glow = ((wp.crest - 0.12f) * 1.15f).coerceIn(0f, 1f) * (0.28f + fade * 0.68f)
          drawCircle(
            color = crestSparkle.copy(alpha = if (isDark) glow else glow * 0.65f),
            radius = 1.4f + fade * 2.4f,
            center = wp.pos,
          )
        }
      }
    }
  }
}
