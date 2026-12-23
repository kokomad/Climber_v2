package com.khader.climber

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.*

// يثني الصورة كشبكة، فتتحرك الأطراف بدون تقطيعها
class PuppetView(c: Context, private val w: Int) : View(c) {
    private val bmp = BitmapFactory.decodeResource(resources, R.drawable.hero)
    val h = w * bmp.height / bmp.width
    val pad = w / 4
    private val cols = 18
    private val rows = 32
    private val verts = FloatArray((cols + 1) * (rows + 1) * 2)
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    private var clock = 0f
    private var swing = 0f
    private var speed = 0f
    private var flail = 0f

    fun push(force: Float) {
        speed += force.coerceIn(-6f, 6f) * 0.7f
        flail = min(1f, flail + abs(force) * 0.08f)
    }

    fun step(p: Float) {
        phase = p
        clock += 0.033f
        speed += -swing * 0.1f - speed * 0.12f // زنبرك التوازن
        swing = (swing + speed).coerceIn(-14f, 14f)
        flail *= 0.96f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val a = w * 0.09f
        val s = sin(phase)
        val co = cos(phase)
        val wave = sin(clock * 16f) * flail * w * 0.16f
        // x, y, نصف القطر, إزاحة x, إزاحة y  (x الموجبة = بعيداً عن الحافة)
        val limbs = arrayOf(
            floatArrayOf(0.10f, 0.88f, 0.20f, max(0f, co) * a, s * a),                       // اليد الممسكة
            floatArrayOf(0.12f, 0.20f, 0.22f, max(0f, -co) * a, -s * a),                     // الرجل
            floatArrayOf(0.65f, 0.08f, 0.24f, co * a + wave, s * a * 1.6f + wave),           // اليد الحرة
            floatArrayOf(0.72f, 0.70f, 0.22f, sin(clock * 1.3f) * a * 0.3f - swing * w * 0.004f,
                sin(clock * 2.4f) * a * 0.3f)                                                // الرأس
        )
        var i = 0
        for (r in 0..rows) for (c in 0..cols) {
            val u = c / cols.toFloat()
            val v = r / rows.toFloat()
            var x = u * w
            var y = v * h
            for (l in limbs) {
                val dx = (u - l[0]) * w
                val dy = (v - l[1]) * h
                val rad = l[2] * w * 1.3f
                val k = exp(-(dx * dx + dy * dy) / (rad * rad))
                x += l[3] * k
                y += l[4] * k
            }
            x += sin(clock * 2.4f) * w * 0.012f * sin(v * PI.toFloat()) // تنفس
            verts[i++] = x + pad
            verts[i++] = y + pad
        }
        canvas.save()
        canvas.rotate(swing, pad.toFloat(), pad + h * 0.85f) // يتمرجح حول يده
        canvas.drawBitmapMesh(bmp, cols, rows, verts, 0, null, 0, paint)
        canvas.restore()
    }
}
