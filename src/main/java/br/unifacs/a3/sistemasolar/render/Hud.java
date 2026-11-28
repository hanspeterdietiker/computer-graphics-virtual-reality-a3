package br.unifacs.a3.sistemasolar.render;

import com.jogamp.opengl.util.awt.TextRenderer;
import java.awt.Font;
import java.util.List;

public final class Hud {

    static final int MARGIN = 14;
    static final int LINE_HEIGHT = 22;
    static final int SHADOW_OFFSET = 2;
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 16);

    private TextRenderer text;

    public void init() {
        text = new TextRenderer(FONT, true, true);
    }

    public void draw(int width, int height, List<String> topLines, List<String> bottomLines) {
        text.beginRendering(width, height);
        drawLines(topLines, height - MARGIN - LINE_HEIGHT);
        drawLines(bottomLines, MARGIN + (bottomLines.size() - 1) * LINE_HEIGHT);
        text.endRendering();
    }

    public void dispose() {
        if (text != null) {
            text.dispose();
            text = null;
        }
    }

    static int lineBaseline(int firstBaseline, int lineIndex) {
        return firstBaseline - lineIndex * LINE_HEIGHT;
    }

    private void drawLines(List<String> lines, int firstBaseline) {
        for (int i = 0; i < lines.size(); i++) {
            drawWithShadow(lines.get(i), MARGIN, lineBaseline(firstBaseline, i));
        }
    }

    private void drawWithShadow(String line, int x, int y) {
        text.setColor(0f, 0f, 0f, 0.85f);
        drawGlyphByGlyph(line, x + SHADOW_OFFSET, y - SHADOW_OFFSET);
        text.setColor(1f, 1f, 1f, 1f);
        drawGlyphByGlyph(line, x, y);
    }

    private void drawGlyphByGlyph(String line, int x, int y) {
        float penX = x;
        for (String glyph : glyphs(line)) {
            text.draw(glyph, Math.round(penX), y);
            penX += text.getCharWidth(glyph.charAt(0));
        }
    }

    static List<String> glyphs(String line) {
        return line.chars().mapToObj(Character::toString).toList();
    }
}
