package com.logandhillon.logangamelib.gfx;

import com.logandhillon.logangamelib.api.render.Color;
import com.logandhillon.logangamelib.api.render.Renderer;

/**
 * A tile in a {@link TextureAtlas}. Should be used to represent individual tiles in a {@link TextureAtlas}.
 *
 * @author Logan Dhillon
 */
public class AtlasTile {
    protected final TextureAtlas atlas;
    protected final int          row;
    protected final int          col;

    /**
     * Creates a new atlas tile
     *
     * @param atlas pointer to original texture atlas
     * @param row   row of tile in texture atlas
     * @param col   col of tile in texture atlas
     */
    public AtlasTile(TextureAtlas atlas, int row, int col) {
        this.atlas = atlas;
        this.row = row;
        this.col = col;
    }

    /**
     * Draws this image to the screen
     *
     * @param g javafx graphics context from the engine's canvas
     * @param x x-pos to draw at
     * @param y y-pos to draw at
     * @param w width of image that will be drawn
     * @param h height of image that will be drawn
     */
    public void draw(Renderer g, float x, float y, float w, float h) {
        atlas.draw(g, row, col, x, y, w, h);
    }

    /**
     * Recolours this image then draws it to the screen
     *
     * @param g     javafx graphics context from the engine's canvas
     * @param x     x-pos to draw at
     * @param y     y-pos to draw at
     * @param w     width of image that will be drawn
     * @param h     height of image that will be drawn
     * @param color colour to recolour the image with
     *
     */
    public void draw(Renderer g, float x, float y, float w, float h, Color color) {
        if (color == null) this.draw(g, x, y, w, h);
        else atlas.draw(g, row, col, x, y, w, h, color);
    }

}
