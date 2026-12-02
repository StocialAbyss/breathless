package engine.scene;

import java.util.List;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import engine.game.LeaderboardEntry;
import engine.ui.MenuButton;

public class LeaderboardScene extends Scene {
    private final SceneManager sm;
    private SpriteBatch batch;
    private GlyphLayout layout;
    private Texture background; 
    private Texture backTex;
    private BitmapFont titleFont, subFont, rowFont;
    private MenuButton backBtn;

    public LeaderboardScene(SceneManager sceneManager) {
        this.sm = sceneManager;
    }

    @Override
    public void show() {
        if (batch == null) batch = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();
        
        if (background == null) background = new Texture(Gdx.files.internal("breathless_background.png"));
        if (backTex == null) backTex = new Texture(Gdx.files.internal("button_back.png"));
        
        if (titleFont == null) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.color = Color.WHITE; p.borderColor = Color.BLACK; p.borderWidth = 2f;
            p.size = 54; titleFont = gen.generateFont(p);
            p.size = 18; subFont = gen.generateFont(p);
            p.size = 22; rowFont = gen.generateFont(p);
            gen.dispose();
        }
        float bw = 220f;
        float bh = bw * backTex.getHeight() / (float) backTex.getWidth();
        backBtn = new MenuButton((Gdx.graphics.getWidth() - bw) / 2f, Gdx.graphics.getHeight() * 0.08f, bw, bh);
    }

    @Override
    public void update(float dt) {
        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();
        backBtn.update(mx, my);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || (Gdx.input.justTouched() && backBtn.hovered)) {
            // ⭐ Returning to menu triggers the Menu's show() method, which stops the overlap
            sm.setScene("menu");
        }
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        //float panelW = sw * 0.62f;
        float panelH = sh * 0.20f;
        //float panelX = (sw - panelW) / 2f;
        float panelY = sh * 0.33f;

        batch.begin();
        if (background != null) batch.draw(background, 0, 0, sw, sh);
        drawCentered(titleFont, "LEADERBOARD", sh * 0.66f, Color.WHITE);
        drawCentered(subFont, "TOP SURVIVAL TIMES", sh * 0.60f, Color.YELLOW);
        batch.end();

        List<LeaderboardEntry> top = sm.getLeaderboardManager().getTopEntries(5);
        batch.begin();
        if (top.isEmpty()) {
            drawCentered(rowFont, "NO SCORES YET.", panelY + panelH * 0.45f, Color.WHITE);
        } else {
            float rowY = panelY + panelH - 40f;
            for (int i = 0; i < top.size(); i++) {
                LeaderboardEntry e = top.get(i);
                String line = String.format("%d. %s  %02d:%02d  %s", i+1, e.getUsername(), e.getSurvivalSeconds()/60, e.getSurvivalSeconds()%60, e.getDifficulty().toUpperCase());
                drawCentered(rowFont, line, rowY - i * 30f, i == 0 ? Color.GOLD : Color.WHITE);
            }
        }
        drawButton(backBtn, backTex);
        batch.end();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    private void drawButton(MenuButton b, Texture tex) {
        float scale = b.hovered ? 1.05f : 1.0f;
        batch.draw(tex, b.x - (b.w*(scale-1)/2), b.y - (b.h*(scale-1)/2), b.w*scale, b.h*scale);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
    }
}