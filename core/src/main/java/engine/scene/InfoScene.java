package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class InfoScene extends Scene {

    private final SceneManager sm;

    private SpriteBatch batch;
    private GlyphLayout layout;
    private BitmapFont  titleFont;
    private BitmapFont  textFont;
    private BitmapFont  smallFont;

    private float   displayTimer;
    private boolean switchingToMenu;

    public InfoScene(SceneManager sceneManager) {
        this.sm = sceneManager;
    }

    @Override
    public void show() {
        if (batch  == null) batch  = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();

        if (titleFont == null || textFont == null || smallFont == null) {
            FreeTypeFontGenerator gen =
                    new FreeTypeFontGenerator(Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();

            p.size = 52; p.color = Color.WHITE; p.borderWidth = 3f; p.borderColor = Color.BLACK;
            titleFont = gen.generateFont(p);

            p.size = 22; p.borderWidth = 1.5f;
            textFont  = gen.generateFont(p);

            p.size = 14; p.color = Color.LIGHT_GRAY; p.borderWidth = 1f;
            smallFont = gen.generateFont(p);

            gen.dispose();
        }

        displayTimer    = 15.0f;
        switchingToMenu = false;
    }

    @Override
    public void update(float dt) {
        if (switchingToMenu) return;

        displayTimer = Math.max(0f, displayTimer - dt);

        boolean skipPressed = Gdx.input.justTouched()
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);

        if (skipPressed || displayTimer <= 0f) switchToMenu();
    }

    private void switchToMenu() {
        if (switchingToMenu) return;
        switchingToMenu = true;
        Gdx.app.postRunnable(() -> sm.setScene("menu"));
    }

    @Override
    public void render(ShapeRenderer sr) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();

        batch.begin();
        drawCentered(titleFont, "HEALTH ADVISORY",                                          sh * 0.82f, Color.WHITE);
        drawCentered(smallFont, "(CLICK ANYWHERE TO SKIP)",                                 sh * 0.76f, Color.LIGHT_GRAY);
        drawCentered(textFont,  "VAPING: CAUSES 'POPCORN LUNG' AND SEVERE ADDICTION.",      sh * 0.60f, Color.YELLOW);
        drawCentered(textFont,  "SMOKING: DAMAGES EVERY ORGAN AND CAUSES CANCER.",          sh * 0.50f, Color.ORANGE);
        drawCentered(textFont,  "KPODS: HIGH NICOTINE LEADS TO SEIZURES AND HEART ISSUES.", sh * 0.40f, Color.RED);

        if (switchingToMenu) {
            drawCentered(textFont, "LOADING MENU...", sh * 0.15f, Color.WHITE);
        } else {
            int secondsLeft = Math.max(1, (int) Math.ceil(displayTimer));
            drawCentered(textFont, "LOADING MENU IN " + secondsLeft + "S...", sh * 0.15f, Color.WHITE);
        }
        batch.end();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    @Override
    public void dispose() {
        if (batch     != null) { batch.dispose();     batch     = null; }
        if (titleFont != null) { titleFont.dispose(); titleFont = null; }
        if (textFont  != null) { textFont.dispose();  textFont  = null; }
        if (smallFont != null) { smallFont.dispose(); smallFont = null; }
        layout = null;
    }
}
