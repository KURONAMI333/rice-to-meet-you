package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * 生け簀の一体ガラス画像がシェーダーのアルファ破棄閾値（0.1 = 25.5 / 255）を下回らないことを保証する。
 */
class FishTankGlassTextureTest {

    private static final String GLASS_TEXTURE = "/assets/rice_to_meet_you/textures/block/fish_tank_glass.png";
    private static final int MIN_REQUIRED_ALPHA = 30;

    @Test
    void placedGlassTextureStaysAboveShaderAlphaDiscardThreshold() throws Exception {
        try (InputStream stream = FishTankGlassTextureTest.class.getResourceAsStream(GLASS_TEXTURE)) {
            assertNotNull(stream, "Missing resource: " + GLASS_TEXTURE);
            BufferedImage image = ImageIO.read(stream);
            assertNotNull(image, "Could not decode PNG: " + GLASS_TEXTURE);
            int minAlpha = 255;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int alpha = (image.getRGB(x, y) >>> 24) & 0xFF;
                    if (alpha < minAlpha) {
                        minAlpha = alpha;
                    }
                }
            }
            assertTrue(minAlpha >= MIN_REQUIRED_ALPHA,
                    "fish_tank_glass.png min alpha " + minAlpha + " is below shader-safe minimum "
                            + MIN_REQUIRED_ALPHA + " (shader discards < 26)");
        }
    }
}
