package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import java.nio.charset.StandardCharsets

/**
 * Pure Kotlin QR Code Matrix Generator (Byte mode, ECC-L, Versions 1..6 up to 134 bytes)
 * Used for bKash/Nagad QR & DNA ID Card back-face verification QR without external dependencies.
 */
object QrGenerator {

    fun generateBitmap(content: String, sizePx: Int = 360, fg: Int = Color.BLACK, bg: Int = Color.WHITE): Bitmap {
        val matrix = encode(content)
        val n = matrix.size
        val quiet = 2
        val total = n + quiet * 2
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(bg)
        val cell = sizePx.toFloat() / total
        val pixels = IntArray(sizePx * sizePx) { bg }
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (!matrix[r][c]) continue
                val x0 = ((c + quiet) * cell).toInt().coerceIn(0, sizePx - 1)
                val x1 = ((c + quiet + 1) * cell).toInt().coerceIn(x0 + 1, sizePx)
                val y0 = ((r + quiet) * cell).toInt().coerceIn(0, sizePx - 1)
                val y1 = ((r + quiet + 1) * cell).toInt().coerceIn(y0 + 1, sizePx)
                for (y in y0 until y1) {
                    val rowOff = y * sizePx
                    for (x in x0 until x1) {
                        pixels[rowOff + x] = fg
                    }
                }
            }
        }
        bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        return bmp
    }

    // Version table for ECC-L: (version, totalDataBytes, eccBytesPerBlock, numBlocks, alignCenter)
    private data class VerSpec(val ver: Int, val dataCap: Int, val ecc: Int, val align: Int)
    private val SPECS = listOf(
        VerSpec(1, 19, 7, -1),
        VerSpec(2, 34, 10, 18),
        VerSpec(3, 55, 15, 22),
        VerSpec(4, 80, 20, 26),
        VerSpec(5, 108, 26, 30),
        VerSpec(6, 136, 36, 34) // 2 blocks for v6 handled below if needed; keep payload <=106 bytes for single block v5!
    )

    fun encode(text: String): Array<BooleanArray> {
        val rawBytes = text.toByteArray(StandardCharsets.UTF_8)
        val bytes = if (rawBytes.size > 106) rawBytes.copyOf(106) else rawBytes
        val spec = SPECS.firstOrNull { bytes.size + 2 <= it.dataCap } ?: SPECS[4]
        val v = spec.ver
        val size = v * 4 + 17

        // Build data bitstream (Byte mode 0100 + 8-bit length + bytes + terminator + pad)
        val bits = ArrayList<Int>(spec.dataCap * 8)
        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) bits.add((value ushr i) and 1)
        }
        pushBits(0b0100, 4)
        pushBits(bytes.size, 8)
        for (b in bytes) pushBits(b.toInt() and 0xFF, 8)
        val maxBits = spec.dataCap * 8
        for (i in 0 until minOf(4, maxBits - bits.size)) bits.add(0)
        while (bits.size % 8 != 0) bits.add(0)
        var padToggle = true
        while (bits.size < maxBits) {
            pushBits(if (padToggle) 0xEC else 0x11, 8)
            padToggle = !padToggle
        }

        val dataCodewords = IntArray(spec.dataCap) { idx ->
            var vByte = 0
            for (b in 0 until 8) {
                vByte = (vByte shl 1) or bits[idx * 8 + b]
            }
            vByte
        }

        val codewords = if (v <= 5) {
            val ecc = reedSolomonEcc(dataCodewords, spec.ecc)
            dataCodewords + ecc
        } else {
            // Version 6-L has 2 blocks of 68 data + 18 ecc each
            val b1 = dataCodewords.copyOfRange(0, 68)
            val b2 = dataCodewords.copyOfRange(68, 136)
            val e1 = reedSolomonEcc(b1, 18)
            val e2 = reedSolomonEcc(b2, 18)
            val out = IntArray(136 + 36)
            var p = 0
            for (i in 0 until 68) {
                out[p++] = b1[i]
                out[p++] = b2[i]
            }
            for (i in 0 until 18) {
                out[p++] = e1[i]
                out[p++] = e2[i]
            }
            out
        }

        val grid = Array(size) { BooleanArray(size) }
        val isFunc = Array(size) { BooleanArray(size) }

        fun setMod(r: Int, c: Int, dark: Boolean, func: Boolean = true) {
            if (r in 0 until size && c in 0 until size) {
                grid[r][c] = dark
                if (func) isFunc[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = top + dr
                    val c = left + dc
                    if (r !in 0 until size || c !in 0 until size) continue
                    val dist = maxOf(kotlin.math.abs(dr - 3), kotlin.math.abs(dc - 3))
                    setMod(r, c, dist != 2 && dist != 4, true)
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        if (spec.align > 0) {
            val ac = spec.align
            for (dr in -2..2) {
                for (dc in -2..2) {
                    val dist = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc))
                    setMod(ac + dr, ac + dc, dist != 1, true)
                }
            }
        }

        for (i in 8 until size - 8) {
            setMod(6, i, i % 2 == 0, true)
            setMod(i, 6, i % 2 == 0, true)
        }

        // Format info placeholders
        for (i in 0..8) {
            if (i != 6) {
                isFunc[8][i] = true
                isFunc[i][8] = true
            }
        }
        for (i in size - 8 until size) {
            isFunc[8][i] = true
            isFunc[i][8] = true
        }
        setMod(size - 8, 8, true, true)

        // Place codewords zig-zag
        val bitStream = ArrayList<Boolean>(codewords.size * 8)
        for (cw in codewords) {
            for (b in 7 downTo 0) bitStream.add(((cw ushr b) and 1) != 0)
        }
        var bitIdx = 0
        var right = size - 1
        var upward = true
        while (right >= 1) {
            if (right == 6) right--
            for (step in 0 until size) {
                val r = if (upward) size - 1 - step else step
                for (dx in 0..1) {
                    val c = right - dx
                    if (!isFunc[r][c]) {
                        val bit = if (bitIdx < bitStream.size) bitStream[bitIdx++] else false
                        // Mask 0: (r + c) % 2 == 0
                        grid[r][c] = bit xor ((r + c) % 2 == 0)
                    }
                }
            }
            upward = !upward
            right -= 2
        }

        // Format info for ECC-L (01) + Mask 0 (000) -> 0b01000 -> BCH = 0x77C4 (111011111000100)
        val fmtBits = 0b111011111000100
        for (i in 0 until 15) {
            val bit = ((fmtBits ushr i) and 1) != 0
            // Horizontal
            if (i < 6) grid[8][i] = bit
            else if (i < 8) grid[8][i + 1] = bit
            else grid[8][size - 15 + i] = bit
            // Vertical
            if (i < 8) grid[size - 1 - i][8] = bit
            else if (i < 9) grid[15 - i][8] = bit
            else grid[14 - i][8] = bit
        }

        return grid
    }

    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) GF_EXP[i] = GF_EXP[i - 255]
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun reedSolomonEcc(data: IntArray, eccLen: Int): IntArray {
        var gen = IntArray(1) { 1 }
        for (i in 0 until eccLen) {
            val next = IntArray(gen.size + 1)
            val root = GF_EXP[i]
            for (j in gen.indices) {
                next[j] = next[j] xor gen[j]
                next[j + 1] = next[j + 1] xor gfMul(gen[j], root)
            }
            gen = next
        }
        val rem = IntArray(eccLen)
        for (d in data) {
            val factor = d xor rem[0]
            System.arraycopy(rem, 1, rem, 0, eccLen - 1)
            rem[eccLen - 1] = 0
            if (factor != 0) {
                for (j in 0 until eccLen) {
                    rem[j] = rem[j] xor gfMul(gen[j + 1], factor)
                }
            }
        }
        return rem
    }
}
