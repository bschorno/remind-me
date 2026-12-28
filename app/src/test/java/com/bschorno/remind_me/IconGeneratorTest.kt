package com.bschorno.remind_me

import org.junit.Test
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.Shape
import java.awt.geom.Arc2D
import java.awt.geom.Area
import java.awt.geom.Ellipse2D
import java.awt.geom.Rectangle2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/**
 * Renders the raster launcher icons (API 24-25 launchers, which can't use the adaptive icon) and
 * the Play Store image from the same geometry as art/app-icon.svg and ic_launcher_foreground.xml.
 * Run it after changing the icon: ./gradlew :app:testDebugUnitTest --tests "*IconGeneratorTest*"
 */
class IconGeneratorTest {

    private val gneiss = Color(0x1D, 0x1B, 0x17)
    private val firn = Color(0xF1, 0xEC, 0xE6)
    private val alpenglow = Color(0xC4, 0x7D, 0x3E)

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
            ImageIO.write(renderIcon(size, Mask.ROUNDED_SQUARE), "png", File(dir, "ic_launcher.png"))
            ImageIO.write(renderIcon(size, Mask.CIRCLE), "png", File(dir, "ic_launcher_round.png"))
        }

        // Play Console upload: a full square; Google Play applies its own mask.
        ImageIO.write(renderIcon(512, Mask.NONE), "png", File("src/main/ic_launcher-playstore.png"))
    }

    private enum class Mask { NONE, ROUNDED_SQUARE, CIRCLE }

    private fun renderIcon(size: Int, mask: Mask): BufferedImage {
        val image = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val g = image.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)

        // Everything below is in the 1024-unit coordinates of art/app-icon.svg.
        val s = size / 1024.0
        g.scale(s, s)

        val ground: Shape = when (mask) {
            Mask.NONE -> Rectangle2D.Double(0.0, 0.0, 1024.0, 1024.0)
            // The kit's 224-unit corner radius (Java2D takes the arc diameter).
            Mask.ROUNDED_SQUARE -> RoundRectangle2D.Double(0.0, 0.0, 1024.0, 1024.0, 448.0, 448.0)
            Mask.CIRCLE -> Ellipse2D.Double(0.0, 0.0, 1024.0, 1024.0)
        }
        g.color = gneiss
        g.fill(ground)

        drawGlyph(g)
        g.dispose()
        return image
    }

    private fun drawGlyph(g: Graphics2D) {
        val bell = Area(Rectangle2D.Double(480.0, 256.0, 64.0, 64.0)).apply {             // crown
            add(Area(Arc2D.Double(320.0, 320.0, 384.0, 384.0, 0.0, 180.0, Arc2D.PIE)))      // dome
            add(Area(Rectangle2D.Double(320.0, 512.0, 384.0, 128.0)))                       // body
            add(Area(Rectangle2D.Double(256.0, 640.0, 512.0, 64.0)))                        // lip
        }
        g.color = firn
        g.fill(bell)

        // Clapper: the one copper signal.
        g.color = alpenglow
        g.fill(Arc2D.Double(448.0, 672.0, 128.0, 128.0, 180.0, 180.0, Arc2D.PIE))
    }
}
