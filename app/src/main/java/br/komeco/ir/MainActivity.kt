package br.komeco.ir

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.HapticFeedbackConstants
import android.widget.*

class MainActivity : Activity() {
    private val ac = Ac()
    private lateinit var ir: ConsumerIrManager
    private val blue = Color.parseColor("#1E88E5")
    private val chips = HashMap<String, TextView>()
    private lateinit var tempView: TextView
    private lateinit var status: TextView
    private lateinit var power: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, r: Int = 16, stroke: Int = 0) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(r).toFloat(); if (stroke != 0) setStroke(dp(1), stroke)
    }

    private fun chip(key: String, label: String, f: () -> Unit) = TextView(this).apply {
        text = label; gravity = Gravity.CENTER; textSize = 14f; minHeight = dp(48)
        setPadding(dp(4), dp(8), dp(4), dp(8))
        setOnClickListener { performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); f() }
        chips[key] = this
    }

    private fun row(root: LinearLayout, vararg v: View) = root.addView(LinearLayout(this).apply {
        gravity = Gravity.CENTER
        v.forEach { addView(it, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }) }
    })

    private fun label(root: LinearLayout, t: String) = root.addView(TextView(this).apply {
        text = t; textSize = 12f; setTextColor(Color.GRAY); setPadding(dp(4), dp(16), 0, dp(2))
    })

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as ConsumerIrManager
        getPreferences(MODE_PRIVATE).let { p ->
            ac.power = p.getBoolean("power", false); ac.mode = p.getInt("mode", 0); ac.fan = p.getInt("fan", 0)
            ac.temp = p.getInt("temp", 24).coerceIn(17, 30); ac.swing = p.getBoolean("swing", false)
            ac.turbo = p.getBoolean("turbo", false); ac.light = p.getBoolean("light", true)
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(24), dp(20), dp(24)) }

        root.addView(TextView(this).apply { text = "Ar-condicionado"; textSize = 24f; typeface = Typeface.DEFAULT_BOLD })
        status = TextView(this).apply { textSize = 13f; setTextColor(Color.GRAY) }
        root.addView(status)

        val card = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL; background = shape(Color.WHITE, 24); setPadding(dp(8), dp(16), dp(8), dp(16))
        }
        tempView = TextView(this).apply { textSize = 60f; gravity = Gravity.CENTER; typeface = Typeface.DEFAULT_BOLD }
        fun round(t: String, d: Int) = TextView(this).apply {
            text = t; textSize = 28f; gravity = Gravity.CENTER; setTextColor(blue); background = shape(Color.parseColor("#E3F2FD"), 40)
            setOnClickListener { performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); ac.temp = (ac.temp + d).coerceIn(17, 30); send() }
        }
        card.addView(round("−", -1), LinearLayout.LayoutParams(dp(64), dp(64)))
        card.addView(tempView, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(round("+", 1), LinearLayout.LayoutParams(dp(64), dp(64)))
        root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })

        label(root, "MODO")
        // índices são os códigos do Codec (3 = calor, não existe neste aparelho)
        val modes = listOf(0 to "Frio", 1 to "Seco", 2 to "Auto", 4 to "Vent.")
        row(root, *modes.map { (i, m) -> chip("m$i", m) { ac.mode = i; send() } }.toTypedArray())
        label(root, "VENTILADOR")
        val fans = listOf("Auto", "Baixa", "Média", "Alta")
        row(root, *fans.mapIndexed { i, m -> chip("f$i", m) { ac.fan = i; send() } }.toTypedArray())
        label(root, "EXTRAS (alternam no aparelho)")
        row(root,
            chip("swing", "Swing") { ac.swing = !ac.swing; send(Codec.SWING) },
            chip("turbo", "Turbo") { ac.turbo = !ac.turbo; send(Codec.TURBO) },
            chip("light", "Display") { ac.light = !ac.light; send(Codec.LIGHT) })

        power = TextView(this).apply {
            textSize = 18f; gravity = Gravity.CENTER; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
            setOnClickListener { performHapticFeedback(HapticFeedbackConstants.CONFIRM); ac.power = !ac.power; send(force = true) }
        }
        root.addView(power, LinearLayout.LayoutParams(-1, dp(60)).apply { topMargin = dp(28) })

        setContentView(ScrollView(this).apply { setBackgroundColor(Color.parseColor("#F4F6F8")); addView(root) })
        refresh()
    }

    /** [special] = comando avulso (toggle). Com o aparelho desligado só atualiza a tela, não transmite. */
    private fun send(special: Int? = null, force: Boolean = false) {
        if (!ir.hasIrEmitter()) { Toast.makeText(this, "Este celular não tem emissor IR", Toast.LENGTH_LONG).show() }
        else if (ac.power || force) ir.transmit(38000, Codec.coolix(ac, special))
        refresh()
    }

    private fun refresh() {
        getPreferences(MODE_PRIVATE).edit().putBoolean("power", ac.power).putInt("mode", ac.mode).putInt("fan", ac.fan)
            .putInt("temp", ac.temp).putBoolean("swing", ac.swing).putBoolean("turbo", ac.turbo).putBoolean("light", ac.light).apply()
        tempView.text = "${ac.temp}°C"
        status.text = if (ac.power) "Ligado" else "Desligado"
        power.text = if (ac.power) "DESLIGAR" else "LIGAR"
        power.background = shape(Color.parseColor(if (ac.power) "#E53935" else "#43A047"), 30)
        val on = mapOf("m${ac.mode}" to true, "f${ac.fan}" to true, "swing" to ac.swing, "turbo" to ac.turbo, "light" to ac.light)
        chips.forEach { (k, v) ->
            val sel = on[k] == true
            v.setTextColor(if (sel) Color.WHITE else Color.parseColor("#37474F"))
            v.background = if (sel) shape(blue, 14) else shape(Color.WHITE, 14, Color.parseColor("#CFD8DC"))
        }
    }
}
