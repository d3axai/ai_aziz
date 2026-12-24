package com.aziz.ai.presentation

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.aziz.ai.core.*
import kotlin.math.*

@Composable
fun Orb(modifier: Modifier) {
    val pulse = rememberInfiniteTransition(label = "Halo").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "Breathing"
    )
    Box(modifier.drawWithCache {
        val r = size.minDimension * .348f
        val c = Offset(size.width / 2, size.height / 2)
        val halo = Brush.radialGradient(listOf(Violet, Cyan.copy(.38f), Color.Transparent), c, r * 1.44f)
        val sphere = Brush.radialGradient(
            0f to Color(0xff09132c), .65f to Color(0xff102859),
            .92f to Color(0xff2556aa), 1f to Cyan, center = c, radius = r
        )
        val spectrum = Brush.linearGradient(listOf(Cyan, Color(0xff8feaff), Violet),
            c - Offset(r, r * .4f), c + Offset(r, r * .4f))
        val waves = List(39) { i ->
            Path().apply {
                val t = (i - 19) / 20f
                for (j in 0..100) {
                    val x = j / 50f - 1
                    val y = sqrt(1f - x*x) * (t * .64f + .29f * sin(4*x + 3*t))
                    if (j == 0) moveTo(c.x - r, c.y) else lineTo(c.x + x*r, c.y + y*r)
                }
            }
        }
        onDrawBehind {
            val strength = pulse.value
            drawCircle(halo, r * 1.44f, alpha = .48f + .5f * strength)
            drawCircle(sphere, r)
            waves.forEachIndexed { index, wave ->
                drawPath(wave, spectrum, alpha = .32f + .55f * abs(cos(index * .16f)), style = Stroke(r * .007f))
            }
            drawCircle(spectrum, r, style = Stroke(r * .018f))
            drawCircle(spectrum, r * (1.06f + .06f * strength), alpha = .35f, style = Stroke(r * .005f))
            for (i in 0..47) {
                val a = i * PI / 24
                drawCircle(if (i % 3 == 0) Violet else Cyan, r * (if (i%6 == 0) .014f else .006f),
                    c + Offset(cos(a).toFloat(), sin(a).toFloat()) * (r * 1.2f))
            }
        }
    })
}
