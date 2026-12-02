package engine.renderer;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import engine.entity.Entity;
import engine.game.DifficultyLevel;

public class HudRenderer {

    private final SpriteBatch hudBatch;
    private final BitmapFont hudFont;
    private final GlyphLayout hudLayout;
    private final SpriteBatch backgroundBatch;
    private final Texture backgroundTexture;

    private final float hudMargin;
    
    private static final float HUD_BAND_HEIGHT = 100f;

    public HudRenderer(SpriteBatch hudBatch,
                       BitmapFont hudFont,
                       GlyphLayout hudLayout,
                       SpriteBatch backgroundBatch,
                       Texture backgroundTexture,
                       float hudSafeZone,
                       float hudMargin) {
        this.hudBatch = hudBatch;
        this.hudFont = hudFont;
        this.hudLayout = hudLayout;
        this.backgroundBatch = backgroundBatch;
        this.backgroundTexture = backgroundTexture;
        this.hudMargin = hudMargin;
    }

    public void render(ShapeRenderer sr,
            List<Entity> entities,
            float timeElapsed,
            DifficultyLevel currentDifficulty) {
    	drawBlurredHudBand(sr);

		if (hudBatch != null) {
		 hudBatch.begin();
		 drawHud(timeElapsed, currentDifficulty);
		 drawHealthBarLabel(entities);
		 hudBatch.end();
		}
		
		drawHealthBar(sr, entities);
	}

    private void drawBlurredHudBand(ShapeRenderer sr) {
        if (backgroundTexture == null || backgroundBatch == null) return;

        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float bandHeight = HUD_BAND_HEIGHT;
        float bandY = sh - bandHeight;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        backgroundBatch.begin();
        for (int ox = -3; ox <= 3; ox += 3) {
            for (int oy = -2; oy <= 2; oy += 2) {
                backgroundBatch.setColor(1f, 1f, 1f, 0.06f);
                backgroundBatch.draw(backgroundTexture, ox, bandY + oy, sw, bandHeight);
            }
        }
        backgroundBatch.setColor(1f, 1f, 1f, 0.10f);
        backgroundBatch.draw(backgroundTexture, 0, bandY, sw, bandHeight);
        backgroundBatch.setColor(1f, 1f, 1f, 1f);
        backgroundBatch.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.05f, 0.08f, 0.13f, 0.50f);
        sr.rect(0f, bandY, sw, bandHeight);
        sr.setColor(1f, 1f, 1f, 0.06f);
        sr.rect(0f, bandY, sw, 1.25f);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawHud(float timeElapsed, DifficultyLevel currentDifficulty) {
        if (hudBatch == null || hudFont == null || hudLayout == null || currentDifficulty == null) return;

        int tS = (int) timeElapsed;
        float textX = hudMargin + 10f;
        float textY = Gdx.graphics.getHeight() - 22f;

        hudFont.setColor(Color.WHITE);
        hudFont.draw(hudBatch,
                String.format("TIME  %d:%02d", tS / 60, tS % 60),
                textX,
                textY);

        hudFont.draw(hudBatch,
                "MODE  " + currentDifficulty.getLabel().toUpperCase(),
                textX,
                textY - 24f);
    }

    private void drawHealthBar(ShapeRenderer sr, List<Entity> entities) {
        if (entities == null || entities.isEmpty()) return;

        Entity player = entities.get(0);
        float hp = player.getHealth();
        float maxHp = player.getMaxHealth();
        float pct = maxHp <= 0f ? 0f : Math.max(0f, Math.min(1f, hp / maxHp));

        float bW = 240f;
        float bH = 26f;
        float bX = Gdx.graphics.getWidth() - bW - 28f;
        float bY = Gdx.graphics.getHeight() - bH - 48f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(1f, 1f, 1f, 0.15f);
        sr.rect(bX - 4, bY - 4, bW + 8, bH + 8);

        sr.setColor(1f, 1f, 1f, 0.65f);
        sr.rect(bX, bY, bW, bH);

        if (pct > 0.6f) {
            sr.setColor(0.2f, 0.85f, 0.2f, 1f);
        } else if (pct > 0.3f) {
            sr.setColor(1f, 0.75f, 0.1f, 1f);
        } else {
            sr.setColor(0.95f, 0.2f, 0.2f, 1f);
        }

        float innerH = bH - 6f;
        float innerY = bY + 3f;
        sr.rect(bX + 3f, innerY, (bW - 6f) * pct, innerH);
        sr.end();
    }
    
    private void drawHealthBarLabel(List<Entity> entities) {
        if (entities == null || entities.isEmpty() || hudFont == null) return;

        float bW = 240f;
        float bH = 18f;
        float bX = Gdx.graphics.getWidth() - bW - 18f;
        float bY = Gdx.graphics.getHeight() - bH - 34f;

        hudFont.draw(hudBatch, "HEALTH", bX, bY + bH + 10f);
    }
}