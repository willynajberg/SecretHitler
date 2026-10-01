package com.willynajberg.secrethitler.utils;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.TextureAtlasData;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;

class ArtworkTest {
    private final FileHandle textures = new FileHandle("../assets/textures");

    @ParameterizedTest
    @ValueSource(strings = {"es", "pl"})
    void boards(String language) throws Exception {
        for (String name : new String[] {"lib-board", "fas-board-1", "fas-board-2", "fas-board-3"}) {
            var original = ImageIO.read(textures.child(name + ".png").file());
            var translated = ImageIO.read(textures.child(language).child(name + ".png").file());
            assertNotNull(translated, name);
            assertEquals(original.getWidth(), translated.getWidth(), name);
            assertEquals(original.getHeight(), translated.getHeight(), name);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"es", "pl"})
    void cards(String language) throws Exception {
        var original = atlas(textures.child("textures.atlas"));
        var translated = atlas(textures.child(language).child("cards.atlas"));
        assertEquals(17, translated.getRegions().size);
        for (var region : translated.getRegions()) {
            var source = original.getRegions().first();
            for (var candidate : original.getRegions()) {
                if (candidate.name.equals(region.name)) source = candidate;
            }
            assertEquals(source.name, region.name);
            assertEquals(source.width, region.width, region.name);
            assertEquals(source.height, region.height, region.name);
            var page = ImageIO.read(region.page.textureFile.file());
            assertTrue(region.left >= 0 && region.top >= 0, region.name);
            assertTrue(region.left + region.width <= page.getWidth(), region.name);
            assertTrue(region.top + region.height <= page.getHeight(), region.name);
        }
    }

    private TextureAtlasData atlas(FileHandle file) {
        return new TextureAtlasData(file, file.parent(), false);
    }

    @ParameterizedTest
    @ValueSource(strings = {"es", "pl"})
    void background(String language) throws Exception {
        var image = ImageIO.read(textures.child(language).child("background.png").file());
        assertEquals(2553, image.getWidth());
        assertEquals(945, image.getHeight());
    }
}
