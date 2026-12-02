package com.logandhillon.logangamelib.javafx;

import com.logandhillon.logangamelib.resource.FontResource;
import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.function.Function;

/**
 * @author Logan Dhillon
 */
public class FXFontResource implements FontResource {
    // root path of all font resources
    private static final String ROOT = "/font/";

    private final String fontFamily;

    /**
     * Creates a font loader that returns the family name when calling {@link FXFontResource#load()}
     *
     * @param resourceLoader function that takes the path to a resource and returns an input stream for that resource.
     *                       (e.g. {@link Class#getResourceAsStream(String)})
     * @param parent         the name of the parent folder containing all the font files
     * @param files          the file names of the fonts to load. these fonts should be of the same family.
     */
    public FXFontResource(Function<String, InputStream> resourceLoader, String parent, String... files) {
        // LOAD FONT
        String folder = ROOT + parent + "/";
        String family = null;

        for (String file: files) {
            String path = folder + file;

            try (InputStream font = resourceLoader.apply(path)) {
                if (font == null) throw new FontNotFoundException(path); // font didn't load? throw error
                if (family == null) family = Font.loadFont(font, 0).getFamily(); // no family yet? define it
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        if (family == null) throw new FontNotFoundException(files);
        fontFamily = family;
    }

    /**
     * Loads a font into the runtime and returns the name of the font family.
     *
     * @return the name of the <b>FIRST-LOADED</b> font family.
     *
     * @throws FontNotFoundException if the font cannot be found
     *                               <p><b>Note:</b> while this function will load ALL font files passed in, only the
     *                               first one to load will return its font
     *                               family name.
     */
    public String load() throws FontNotFoundException {
        return fontFamily;
    }

    public static class FontNotFoundException extends RuntimeException {
        /**
         * Exception if an individual font resource could not be found
         *
         * @param path the tried path of the font
         */
        public FontNotFoundException(String path) {
            super("Font resource at '" + path + "' does not exist or could not be found");
        }

        /**
         * Exception if a font could not be found within an array of multiple resources.
         *
         * @param files array of all tried file names
         */
        public FontNotFoundException(String... files) {
            super("No fonts could be found, tried: '" + Arrays.toString(files));
        }
    }
}
