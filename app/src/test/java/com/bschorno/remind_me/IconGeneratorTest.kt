package com.bschorno.remind_me

import org.junit.Test
import java.awt.BasicStroke
import java.awt.Color
import java.awt.GradientPaint
import java.awt.Graphics2D
import java.awt.MultipleGradientPaint
import java.awt.RadialGradientPaint
import java.awt.RenderingHints
import java.awt.geom.Area
import java.awt.geom.Ellipse2D
import java.awt.geom.Path2D
import java.awt.geom.Point2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class IconGeneratorTest {

    @Test
    fun generateMipmapIcons() {
        val baseDir = File("src/main/res")

        val sizes = mapOf(
            "mipmap-mdpi" to 48,
            "mipmap-hdpi" to 72,
            "mipmap-xhdpi" to 96,
            "mipmap-xxhdpi" to 144,
            "mipmap-xxxhdpi" to 192
        )

        for ((folder, size) in sizes) {
            val dir = File(baseDir, folder)
            if (!dir.exists()) dir.mkdirs()

            // Square icon (squircle clip for legacy launcher preview)
            val squareImg = renderIcon(size, isRound = false)
            ImageIO.write(squareImg, "png", File(dir, "ic_launcher.png"))

            // Round icon for legacy round launchers
            val roundImg = renderIcon(size, isRound = true)
            ImageIO.write(roundImg, "png", File(dir, "ic_launcher_round.png"))
        }

        println("Successfully generated raster icons for legacy launcher densities.")
    }

    private fun renderIcon(size: Int, isRound: Boolean): BufferedImage {
        val image = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val g2 = image.createGraphics()

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)

        val s = size / 108.0 // scale factor from 108dp viewport

        // Clip shape for legacy icon raster
        if (isRound) {
            val clipShape = Ellipse2D.Double(0.0, 0.0, size.toDouble(), size.toDouble())
            g2.clip(clipShape)
        } else {
            val arc = size * 0.38
            val clipShape = RoundRectangle2D.Double(0.0, 0.0, size.toDouble(), size.toDouble(), arc, arc)
            g2.clip(clipShape)
        }

        // 1. BACKGROUND GRADIENT
        val bgGradient = GradientPaint(
            0f, 0f, Color(0x1A, 0x1B, 0x4B),
            size.toFloat(), size.toFloat(), Color(0x4A, 0x0E, 0x4E)
        )
        g2.paint = bgGradient
        g2.fillRect(0, 0, size, size)

        // Radial Top-Right Glow
        val radialGlow1 = RadialGradientPaint(
            Point2D.Float((90 * s).toFloat(), (18 * s).toFloat()),
            (60 * s).toFloat(),
            floatArrayOf(0.0f, 1.0f),
            arrayOf(Color(0x7C, 0x3A, 0xED, 0x80), Color(0x7C, 0x3A, 0xED, 0x00))
        )
        g2.paint = radialGlow1
        g2.fillRect(0, 0, size, size)

        // Radial Bottom-Left Glow
        val radialGlow2 = RadialGradientPaint(
            Point2D.Float((18 * s).toFloat(), (90 * s).toFloat()),
            (50 * s).toFloat(),
            floatArrayOf(0.0f, 1.0f),
            arrayOf(Color(0x00, 0xE5, 0xFF, 0x55), Color(0x00, 0xE5, 0xFF, 0x00))
        )
        g2.paint = radialGlow2
        g2.fillRect(0, 0, size, size)

        // Concentric circles in background
        g2.color = Color(255, 255, 255, 25)
        g2.stroke = BasicStroke((0.8 * s).toFloat())
        g2.draw(Ellipse2D.Double(16 * s, 16 * s, 76 * s, 76 * s))
        g2.color = Color(255, 255, 255, 18)
        g2.stroke = BasicStroke((0.6 * s).toFloat())
        g2.draw(Ellipse2D.Double(8 * s, 8 * s, 92 * s, 92 * s))

        // 2. CLOCK RING
        val clockRing = Ellipse2D.Double(29 * s, 2 * s + 25 * s, 50 * s, 50 * s)
        val clockGradient = GradientPaint(
            (29 * s).toFloat(), (27 * s).toFloat(), Color(0x00, 0xE5, 0xFF),
            (79 * s).toFloat(), (77 * s).toFloat(), Color(0x00, 0xB0, 0xFF)
        )
        g2.paint = clockGradient
        g2.stroke = BasicStroke((3.2 * s).toFloat())
        g2.draw(clockRing)

        // Clock Ticks
        g2.color = Color(0x00, 0xE5, 0xFF)
        g2.stroke = BasicStroke((2.2 * s).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g2.drawLine((54 * s).toInt(), (28 * s).toInt(), (54 * s).toInt(), (31 * s).toInt())
        g2.drawLine((78 * s).toInt(), (52 * s).toInt(), (75 * s).toInt(), (52 * s).toInt())
        g2.drawLine((54 * s).toInt(), (76 * s).toInt(), (54 * s).toInt(), (73 * s).toInt())
        g2.drawLine((30 * s).toInt(), (52 * s).toInt(), (33 * s).toInt(), (52 * s).toInt())

        // 3. BELL MOTIF
        // Bell Handle Loop
        g2.color = Color(0xFF, 0xD5, 0x4F)
        g2.stroke = BasicStroke((2.0 * s).toFloat())
        g2.draw(Ellipse2D.Double(51 * s, 22.5 * s, 6 * s, 6 * s))

        // Bell Clapper
        g2.color = Color(0xFF, 0x8F, 0x00)
        g2.fill(Ellipse2D.Double(50.5 * s, 62 * s, 7 * s, 7 * s))

        // Bell Body
        val bellPath = Path2D.Double()
        bellPath.moveTo(54 * s, 30.5 * s)
        bellPath.curveTo(49 * s, 30.5 * s, 45 * s, 34.5 * s, 44 * s, 40 * s)
        bellPath.curveTo(43 * s, 45.5 * s, 41 * s, 51.5 * s, 36 * s, 56 * s)
        bellPath.lineTo(36 * s, 58.5 * s)
        bellPath.curveTo(36 * s, 59.5 * s, 37 * s, 60 * s, 38 * s, 60 * s)
        bellPath.lineTo(70 * s, 60 * s)
        bellPath.curveTo(71 * s, 60 * s, 72 * s, 59.5 * s, 72 * s, 58.5 * s)
        bellPath.lineTo(72 * s, 56 * s)
        bellPath.curveTo(67 * s, 51.5 * s, 65 * s, 45.5 * s, 64 * s, 40 * s)
        bellPath.curveTo(63 * s, 34.5 * s, 59 * s, 30.5 * s, 54 * s, 30.5 * s)
        bellPath.closePath()

        val bellGrad = GradientPaint(
            (54 * s).toFloat(), (30.5 * s).toFloat(), Color(0xFF, 0xE0, 0x82),
            (54 * s).toFloat(), (60 * s).toFloat(), Color(0xF5, 0x7C, 0x00)
        )
        g2.paint = bellGrad
        g2.fill(bellPath)

        // Bell Lip
        val bellLip = RoundRectangle2D.Double(35 * s, 57 * s, 38 * s, 3.5 * s, 1.5 * s, 1.5 * s)
        g2.color = Color(0xE6, 0x51, 0x00)
        g2.fill(bellLip)

        // 4. CLOCK HANDS ON BELL FACE
        // Hour hand
        g2.color = Color.WHITE
        g2.stroke = BasicStroke((3.2 * s).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g2.drawLine((54 * s).toInt(), (48 * s).toInt(), (43 * s).toInt(), (39 * s).toInt())

        // Minute hand
        g2.color = Color(0x00, 0xE5, 0xFF)
        g2.stroke = BasicStroke((3.2 * s).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g2.drawLine((54 * s).toInt(), (48 * s).toInt(), (66 * s).toInt(), (37 * s).toInt())

        // Center Pivot
        g2.color = Color(0x00, 0xE5, 0xFF)
        g2.fill(Ellipse2D.Double(51.5 * s, 45.5 * s, 5 * s, 5 * s))
        g2.color = Color.WHITE
        g2.fill(Ellipse2D.Double(52.8 * s, 46.8 * s, 2.4 * s, 2.4 * s))

        // 5. CHECKMARK MOTIF
        val checkPath = Path2D.Double()
        checkPath.moveTo(30 * s, 49 * s)
        checkPath.lineTo(45 * s, 63 * s)
        checkPath.lineTo(77 * s, 31 * s)

        // Drop shadow for checkmark
        g2.color = Color(0, 0, 0, 80)
        g2.stroke = BasicStroke((10.5 * s).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        val shadowCheck = Path2D.Double()
        shadowCheck.moveTo(31.5 * s, 51 * s)
        shadowCheck.lineTo(46.5 * s, 65 * s)
        shadowCheck.lineTo(78.5 * s, 33 * s)
        g2.draw(shadowCheck)

        // Outer Emerald Glow
        g2.color = Color(0x00, 0xE6, 0x76)
        g2.stroke = BasicStroke((9.5 * s).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g2.draw(checkPath)

        // Inner White Core
        g2.color = Color.WHITE
        g2.stroke = BasicStroke((5.8 * s).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g2.draw(checkPath)

        g2.dispose()
        return image
    }
}
