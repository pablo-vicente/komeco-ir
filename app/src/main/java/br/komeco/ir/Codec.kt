package br.komeco.ir

/** Estado do controle. mode: 0 frio, 1 seco, 2 auto, 3 calor, 4 ventilar. fan: 0 auto, 1..3. */
data class Ac(
    var power: Boolean = false, var mode: Int = 0, var fan: Int = 0, var temp: Int = 24,
    var swing: Boolean = false, var turbo: Boolean = false, var light: Boolean = true,
)

/** Protocolo Coolix (timings do IRremoteESP8266). Devolve padrão mark/space em µs, 38 kHz. */
object Codec {
    private val tempMap = intArrayOf(0, 1, 3, 2, 6, 7, 5, 4, 12, 13, 9, 8, 10, 11) // 17..30C
    const val SWING = 0xB26BE0
    const val TURBO = 0xB5F5A2
    const val LIGHT = 0xB5F5A5

    fun coolix(a: Ac, special: Int? = null): IntArray {
        val raw = special ?: if (!a.power) 0xB27BE0 else {
            val fanMode = a.mode == 4
            val mode = if (fanMode) 1 else a.mode
            val temp = if (fanMode) 0xE else tempMap[a.temp.coerceIn(17, 30) - 17]
            val fan = when (a.fan) { 1 -> 4; 2 -> 2; 3 -> 1; else -> if (a.mode == 1 || a.mode == 2) 0 else 5 }
            0xB20000 or (((fan shl 5) or 0x1F) shl 8) or (temp shl 4) or (mode shl 2)
        }
        val p = ArrayList<Int>()
        repeat(2) {
            p.add(4692); p.add(4416)
            for (i in 2 downTo 0) {
                val byte = (raw shr (i * 8)) and 0xFF
                for (v in intArrayOf(byte, byte xor 0xFF)) for (b in 7 downTo 0) {
                    p.add(552); p.add(if ((v shr b) and 1 == 1) 1656 else 552)
                }
            }
            p.add(552); p.add(5244)
        }
        return p.toIntArray()
    }
}
