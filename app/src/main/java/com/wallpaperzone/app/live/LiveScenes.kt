package com.wallpaperzone.app.live

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * A procedurally drawn animation. The same instance type renders the in-app preview and the
 * real wallpaper, so what the user sees is what gets applied. Frames depend only on [time].
 */
interface LiveScene {
    fun draw(canvas: Canvas, width: Int, height: Int, time: Float)
}

class ParticlesScene : LiveScene {
    private class Dot(val x: Float, val y: Float, val vx: Float, val vy: Float)

    private val dots = Random(7).let { r ->
        List(55) { Dot(r.nextFloat() * 2, r.nextFloat() * 2, r.nextFloat() * .06f - .03f, r.nextFloat() * .04f - .02f) }
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val px = FloatArray(dots.size)
    private val py = FloatArray(dots.size)

    private fun bounce(v: Float): Float = abs(((v % 2f) + 2f) % 2f - 1f)

    override fun draw(canvas: Canvas, width: Int, height: Int, time: Float) {
        canvas.drawColor(Color.rgb(6, 3, 14))
        dots.forEachIndexed { i, d ->
            px[i] = bounce(d.x + d.vx * time) * width
            py[i] = bounce(d.y + d.vy * time) * height
        }
        val reach = width * .22f
        paint.strokeWidth = width * .002f
        for (i in dots.indices) for (j in i + 1 until dots.size) {
            val distance = hypot(px[i] - px[j], py[i] - py[j])
            if (distance < reach) {
                paint.color = Color.argb((150 * (1 - distance / reach)).toInt(), 168, 85, 247)
                canvas.drawLine(px[i], py[i], px[j], py[j], paint)
            }
        }
        for (i in dots.indices) {
            paint.color = Color.argb(60, 192, 132, 252)
            canvas.drawCircle(px[i], py[i], width * .016f, paint)
            paint.color = Color.rgb(233, 213, 255)
            canvas.drawCircle(px[i], py[i], width * .005f, paint)
        }
    }
}

class SynthwaveScene : LiveScene {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var sky: Shader? = null
    private var sun: Shader? = null
    private var builtFor = 0L

    override fun draw(canvas: Canvas, width: Int, height: Int, time: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val horizon = h * .6f
        val radius = w * .32f
        val sunY = horizon - radius * .7f
        val key = width.toLong() shl 32 or height.toLong()
        if (key != builtFor) {
            builtFor = key
            sky = LinearGradient(0f, 0f, 0f, horizon, Color.rgb(8, 3, 24), Color.rgb(94, 24, 110), Shader.TileMode.CLAMP)
            sun = LinearGradient(0f, sunY - radius, 0f, sunY + radius, Color.rgb(255, 230, 109), Color.rgb(255, 46, 151), Shader.TileMode.CLAMP)
        }
        paint.shader = sky
        canvas.drawRect(0f, 0f, w, horizon, paint)
        paint.shader = sun
        canvas.drawCircle(w / 2, sunY, radius, paint)
        paint.shader = null
        paint.color = Color.rgb(70, 17, 86)
        for (i in 0 until 6) {
            val y = sunY + ((i + time * .25f) % 6) / 6f * radius
            canvas.drawRect(0f, y, w, y + 3f + (y - sunY) / radius * h * .008f, paint)
        }
        paint.color = Color.rgb(5, 2, 12)
        canvas.drawRect(0f, horizon, w, h, paint)
        paint.color = Color.rgb(168, 85, 247)
        paint.strokeWidth = w * .004f
        for (i in -8..8) canvas.drawLine(w / 2 + i * w * .045f, horizon, w / 2 + i * w * .32f, h, paint)
        for (i in 0 until 12) {
            val p = ((i + time * .8f) % 12) / 12f
            val y = horizon + (h - horizon) * p * p
            canvas.drawLine(0f, y, w, y, paint)
        }
    }
}

class RainScene : LiveScene {
    private class Drop(val x: Float, val offset: Float, val speed: Float, val length: Float, val color: Int)

    private val drops = Random(21).let { r ->
        val colors = intArrayOf(Color.rgb(168, 85, 247), Color.rgb(232, 121, 249), Color.rgb(56, 225, 255))
        List(90) {
            Drop(r.nextFloat(), r.nextFloat(), .18f + r.nextFloat() * .35f, .05f + r.nextFloat() * .12f, colors[r.nextInt(3)])
        }
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    override fun draw(canvas: Canvas, width: Int, height: Int, time: Float) {
        canvas.drawColor(Color.rgb(3, 2, 9))
        for (d in drops) {
            val x = d.x * width
            val head = ((d.offset + time * d.speed) % 1.3f) * height
            val length = d.length * height
            paint.color = d.color
            for (segment in 0 until 6) {
                paint.alpha = 255 - segment * 40
                paint.strokeWidth = width * .007f * (1 - segment * .12f)
                val from = head - length * segment / 6
                canvas.drawLine(x, from, x, from - length / 6, paint)
            }
        }
    }
}

class OrbsScene : LiveScene {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = intArrayOf(
        Color.rgb(123, 44, 255), Color.rgb(255, 46, 151), Color.rgb(45, 160, 255),
        Color.rgb(168, 85, 247), Color.rgb(80, 20, 190),
    )

    // One unit-radius gradient per orb, moved with canvas transforms to avoid per-frame allocation.
    private val shaders = colors.map {
        RadialGradient(0f, 0f, 1f, Color.argb(200, Color.red(it), Color.green(it), Color.blue(it)), Color.TRANSPARENT, Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: Canvas, width: Int, height: Int, time: Float) {
        canvas.drawColor(Color.rgb(5, 2, 12))
        shaders.forEachIndexed { i, shader ->
            val phase = i * 2f * PI.toFloat() / shaders.size
            val x = width * (.5f + .38f * sin(time * (.17f + i * .03f) + phase))
            val y = height * (.5f + .36f * cos(time * (.13f + i * .02f) + phase * 1.7f))
            val radius = width * (.5f + .08f * sin(time * .4f + i))
            paint.shader = shader
            canvas.save()
            canvas.translate(x, y)
            canvas.scale(radius, radius)
            canvas.drawCircle(0f, 0f, 1f, paint)
            canvas.restore()
        }
    }
}
