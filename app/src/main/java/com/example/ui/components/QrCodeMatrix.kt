package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pure-Kotlin QR Code (Version 3-L, 29x29 modules, byte mode) generator & Compose Canvas renderer
 * so referral links render crisp, zero-dependency, scannable QR codes.
 */
@Composable
fun ReferralQrCode(
    data: String,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    darkColor: Color = Color(0xFF21101C)
) {
    val matrix = remember(data) { generateQrMatrix(data) }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val dim = matrix.size
            val cellSize = this.size.width / dim.toFloat()
            for (r in 0 until dim) {
                for (c in 0 until dim) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = darkColor,
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

private fun generateQrMatrix(text: String): Array<BooleanArray> {
    // Version 3-L (29x29) supports up to 53 bytes in Byte mode; Version 4-L (33x33) supports up to 78 bytes.
    val bytes = text.toByteArray(Charsets.UTF_8)
    val useV4 = bytes.size > 53
    val version = if (useV4) 4 else 3
    val size = if (useV4) 33 else 29
    val totalDataCodewords = if (useV4) 80 else 55
    val ecCodewords = if (useV4) 20 else 15

    val bits = ArrayList<Int>()
    fun appendBits(value: Int, count: Int) {
        for (i in count - 1 downTo 0) {
            bits.add((value ushr i) and 1)
        }
    }
    // Mode: Byte (0100), Length (8 bits)
    appendBits(0b0100, 4)
    val payload = bytes.take(totalDataCodewords - 2)
    appendBits(payload.size, 8)
    for (b in payload) appendBits(b.toInt() and 0xFF, 8)
    val maxBits = totalDataCodewords * 8
    val terminator = minOf(4, maxBits - bits.size)
    appendBits(0, terminator)
    while (bits.size % 8 != 0) bits.add(0)
    var padIdx = 0
    while (bits.size < maxBits) {
        appendBits(if (padIdx % 2 == 0) 0xEC else 0x11, 8)
        padIdx++
    }

    val dataCw = IntArray(totalDataCodewords) { i ->
        var v = 0
        for (b in 0 until 8) v = (v shl 1) or bits[i * 8 + b]
        v
    }
    val ecCw = computeRsEcc(dataCw, ecCodewords)
    val allCw = IntArray(dataCw.size + ecCw.size)
    dataCw.copyInto(allCw, 0)
    ecCw.copyInto(allCw, dataCw.size)

    val grid = Array(size) { BooleanArray(size) }
    val reserved = Array(size) { BooleanArray(size) }

    fun placeFinder(top: Int, left: Int) {
        for (r in -1..7) {
            for (c in -1..7) {
                val rr = top + r
                val cc = left + c
                if (rr in 0 until size && cc in 0 until size) {
                    reserved[rr][cc] = true
                    val isDark = (r in 0..6 && c in 0..6) &&
                        (r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4))
                    grid[rr][cc] = isDark
                }
            }
        }
    }
    placeFinder(0, 0)
    placeFinder(0, size - 7)
    placeFinder(size - 7, 0)

    // Alignment pattern for V3 (22,22) and V4 (26,26)
    val alignPos = if (useV4) 26 else 22
    for (r in -2..2) {
        for (c in -2..2) {
            val rr = alignPos + r
            val cc = alignPos + c
            reserved[rr][cc] = true
            grid[rr][cc] = (kotlin.math.abs(r) == 2 || kotlin.math.abs(c) == 2 || (r == 0 && c == 0))
        }
    }

    // Timing patterns
    for (i in 8 until size - 8) {
        if (!reserved[6][i]) {
            reserved[6][i] = true
            grid[6][i] = i % 2 == 0
        }
        if (!reserved[i][6]) {
            reserved[i][6] = true
            grid[i][6] = i % 2 == 0
        }
    }

    // Dark module & format info reservation
    reserved[4 * version + 9][8] = true
    grid[4 * version + 9][8] = true
    for (i in 0..8) {
        if (i != 6) {
            reserved[8][i] = true
            reserved[i][8] = true
        }
    }
    for (i in 0 until 8) {
        reserved[8][size - 1 - i] = true
        if (i < 7) reserved[size - 1 - i][8] = true
    }

    // Place data bits in zig-zag with mask 0 ((r + c) % 2 == 0)
    var bitIdx = 0
    val totalBits = allCw.size * 8
    var col = size - 1
    var upward = true
    while (col > 0) {
        if (col == 6) col--
        for (step in 0 until size) {
            val row = if (upward) size - 1 - step else step
            for (dx in 0..1) {
                val c = col - dx
                if (!reserved[row][c]) {
                    val bit = if (bitIdx < totalBits) {
                        ((allCw[bitIdx / 8] ushr (7 - (bitIdx % 8))) and 1) == 1
                    } else false
                    bitIdx++
                    val mask = (row + c) % 2 == 0
                    grid[row][c] = bit xor mask
                }
            }
        }
        upward = !upward
        col -= 2
    }

    // Format string for ECC L (01) + Mask 0 (000) -> 01000 -> BCH -> 111011111000100
    val formatBits = 0b111011111000100
    for (i in 0 until 15) {
        val bit = ((formatBits ushr (14 - i)) and 1) == 1
        // Horizontal
        val c1 = when {
            i < 6 -> i
            i == 6 -> 7
            i == 7 -> 8
            else -> size - 15 + i
        }
        grid[8][c1] = bit
        // Vertical
        val r2 = when {
            i < 7 -> size - 1 - i
            i == 7 -> 8
            i == 8 -> 7
            else -> 14 - i
        }
        grid[r2][8] = bit
    }
    return grid
}

private fun computeRsEcc(data: IntArray, ecCount: Int): IntArray {
    val gfExp = IntArray(512)
    val gfLog = IntArray(256)
    var x = 1
    for (i in 0 until 255) {
        gfExp[i] = x
        gfLog[x] = i
        x = x shl 1
        if (x and 0x100 != 0) x = x xor 0x11D
    }
    for (i in 255 until 512) gfExp[i] = gfExp[i - 255]

    fun gfMul(a: Int, b: Int): Int = if (a == 0 || b == 0) 0 else gfExp[gfLog[a] + gfLog[b]]

    var gen = intArrayOf(1)
    for (i in 0 until ecCount) {
        val next = IntArray(gen.size + 1)
        val factor = gfExp[i]
        for (j in gen.indices) {
            next[j] = next[j] xor gen[j]
            next[j + 1] = next[j + 1] xor gfMul(gen[j], factor)
        }
        gen = next
    }

    val rem = IntArray(ecCount)
    for (b in data) {
        val factor = b xor rem[0]
        for (i in 0 until ecCount - 1) rem[i] = rem[i + 1]
        rem[ecCount - 1] = 0
        for (i in 0 until ecCount) {
            rem[i] = rem[i] xor gfMul(gen[i + 1], factor)
        }
    }
    return rem
}
