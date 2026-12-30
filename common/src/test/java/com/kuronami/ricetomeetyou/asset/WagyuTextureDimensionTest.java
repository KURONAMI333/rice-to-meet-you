package com.kuronami.ricetomeetyou.asset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

/** Verifies Kuroge Wagyu entity textures match each MC version's vanilla CowModel / BabyCowModel UV sheet size. */
class WagyuTextureDimensionTest {

    @Test
    void legacyWagyuTextureIs64x32() throws IOException {
        assertTextureSize("assets/rice_to_meet_you/textures/entity/wagyu.png", 64, 32);
    }

    @Test
    void modernAdultWagyuTextureIs64x64() throws IOException {
        assertTextureSize("assets/rice_to_meet_you/textures/entity/wagyu_26.png", 64, 64);
    }

    @Test
    void modernBabyWagyuTextureIs64x64() throws IOException {
        assertTextureSize("assets/rice_to_meet_you/textures/entity/wagyu_baby_26.png", 64, 64);
    }

    private static void assertTextureSize(String resourcePath, int expectedWidth, int expectedHeight) throws IOException {
        try (InputStream in = WagyuTextureDimensionTest.class.getClassLoader().getResourceAsStream(resourcePath)) {
            assertNotNull(in, "Missing texture resource: " + resourcePath);
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "Could not decode PNG: " + resourcePath);
            assertEquals(expectedWidth, image.getWidth(), resourcePath + " width");
            assertEquals(expectedHeight, image.getHeight(), resourcePath + " height");
        }
    }
}
