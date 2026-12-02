package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import engine.entity.EntityType;
import engine.renderer.CharacterRenderer;

public class IntroScene extends Scene {

    private static final float DISPLAY_DURATION = 10f;

    private final SceneManager      sm;
    private final CharacterRenderer characterRenderer = new CharacterRenderer();

    private SpriteBatch batch;
    private GlyphLayout layout;
    private BitmapFont  titleFont;
    private BitmapFont  nameFont;
    private BitmapFont  infoFont;

    private Texture background;

    private float timer = DISPLAY_DURATION;

    // Card data arrays
    private static final EntityType[] CARD_TYPES = {
    	    EntityType.USER,
    	    EntityType.SMOKER,
    	    EntityType.KPOD,
    	    EntityType.VAPER
    	};
    private static final String[] NAMES     = { "YOU",        "SMOKER",       "KPOD USER",    "VAPER"    };
    private static final String[] SUBTITLES = { "White shirt","Blue shirt",   "Green shirt",  "Purple shirt" };
    private static final String[] DAMAGES   = { "Survive 30s","-20 HP per hit","-35 HP per hit","-100 HP · INSTANT" };
    private static final Color[]  NAME_COLORS = {
        Color.WHITE,
        new Color(0.36f, 0.64f, 0.83f, 1f),
        new Color(0f,    0.8f,  0f,    1f),
        new Color(0.8f,  0.27f, 1f,    1f),
    };
    private static final Color[] DMG_COLORS = {
        new Color(0.30f, 1f,    0.30f, 1f),
        new Color(1f,    0.53f, 0.27f, 1f),
        new Color(1f,    0.53f, 0.27f, 1f),
        new Color(1f,    0.27f, 0.27f, 1f),
    };

    private static final float[] CARD_SCALES = { 0.80f, 1.0f, 1.0f, 1.0f };

    public IntroScene(SceneManager sceneManager) {
        this.sm = sceneManager;
    }

    @Override
    public void show() {
        timer = DISPLAY_DURATION;
        if (batch      == null) batch      = new SpriteBatch();
        if (layout     == null) layout     = new GlyphLayout();
        if (background == null) background = new Texture(Gdx.files.internal("menu_background.png"));

        if (titleFont == null || nameFont == null || infoFont == null) {
            FreeTypeFontGenerator gen =
                new FreeTypeFontGenerator(Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.borderColor = Color.BLACK; p.borderWidth = 2; p.color = Color.WHITE;
            p.size = 38; titleFont = gen.generateFont(p);
            p.size = 20; nameFont  = gen.generateFont(p);
            p.size = 15; infoFont  = gen.generateFont(p);
            gen.dispose();
        }
    }

    @Override
    public void update(float dt) {
        timer -= dt;
        if (timer <= 0f || Gdx.input.justTouched() || anyKeyJustPressed())
            sm.setScene("sim");
    }

    private boolean anyKeyJustPressed() {
        for (int k = 0; k < 256; k++) if (Gdx.input.isKeyJustPressed(k)) return true;
        return false;
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        batch.draw(background, 0, 0, sw, sh);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.55f); sr.rect(0, 0, sw, sh);
        sr.end();

        batch.begin();
        titleFont.setColor(Color.WHITE);
        drawCentered(titleFont, "KNOW YOUR ENEMIES", sh * 0.88f);
        infoFont.setColor(new Color(0.94f, 0.69f, 0.19f, 1f));
        drawCentered(infoFont, "Avoid them to survive!", sh * 0.80f);
        batch.end();

        float cardW   = sw * 0.185f;
        float cardH   = sh * 0.52f;
        float cardGap = sw * 0.028f;
        float totalW  = cardW * 4 + cardGap * 3;
        float startX  = (sw - totalW) / 2f;
        float cardY   = sh * 0.13f;

        for (int i = 0; i < 4; i++) {
            float cx = startX + i * (cardW + cardGap) + cardW / 2f;

            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(0.08f, 0.08f, 0.14f, 0.92f);
            sr.rect(cx - cardW / 2f, cardY, cardW, cardH);
            sr.end();
            sr.begin(ShapeRenderer.ShapeType.Line);
            sr.setColor(0.35f, 0.35f, 0.50f, 1f);
            sr.rect(cx - cardW / 2f, cardY, cardW, cardH);
            sr.end();

            float s      = CARD_SCALES[i];
            float headCy = cardY + cardH * 0.60f;
            characterRenderer.drawCharacterAt(CARD_TYPES[i], sr, cx, headCy, s);

            // Card text
            batch.begin();
            nameFont.setColor(NAME_COLORS[i]);
            drawCenteredAt(nameFont, NAMES[i], cx, cardY + cardH * 0.24f);
            infoFont.setColor(new Color(0.65f, 0.65f, 0.65f, 1f));
            drawCenteredAt(infoFont, SUBTITLES[i], cx, cardY + cardH * 0.17f);
            infoFont.setColor(DMG_COLORS[i]);
            drawCenteredAt(infoFont, DAMAGES[i], cx, cardY + cardH * 0.09f);
            batch.end();

            // Damage badge background
            sr.begin(ShapeRenderer.ShapeType.Filled);
            layout.setText(infoFont, DAMAGES[i]);
            float badgeW = layout.width + 16f, badgeH = 22f;
            float badgeX = cx - badgeW / 2f, badgeY = cardY + cardH * 0.04f;
            sr.setColor(DMG_COLORS[i].r * 0.25f, DMG_COLORS[i].g * 0.25f, DMG_COLORS[i].b * 0.25f, 0.85f);
            sr.rect(badgeX, badgeY, badgeW, badgeH);
            sr.end();

            batch.begin();
            infoFont.setColor(DMG_COLORS[i]);
            drawCenteredAt(infoFont, DAMAGES[i], cx, cardY + cardH * 0.09f);
            batch.end();
        }

        // Countdown bar
        float barW = sw * 0.5f, barH = 10f, barX = (sw - barW) / 2f, barY = sh * 0.065f;
        float pct  = Math.max(0f, timer / DISPLAY_DURATION);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.15f, 0.15f, 0.15f, 0.9f); sr.rect(barX, barY, barW, barH);
        if      (pct > 0.5f) sr.setColor(0.94f, 0.69f, 0.19f, 1f);
        else if (pct > 0.2f) sr.setColor(0.97f, 0.52f, 0.06f, 1f);
        else                 sr.setColor(0.88f, 0.16f, 0.10f, 1f);
        sr.rect(barX, barY, barW * pct, barH);
        sr.end();

        batch.begin();
        infoFont.setColor(new Color(0.94f, 0.69f, 0.19f, 1f));
        drawCentered(infoFont, "Starting in " + (int) Math.ceil(timer) + "s...", sh * 0.055f);
        infoFont.setColor(new Color(0.5f, 0.5f, 0.5f, 1f));
        drawCentered(infoFont, "Click or press any key to skip", sh * 0.022f);
        batch.end();
    }

    private void drawCentered(BitmapFont font, String text, float y) {
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    private void drawCenteredAt(BitmapFont font, String text, float cx, float y) {
        layout.setText(font, text);
        font.draw(batch, text, cx - layout.width / 2f, y);
    }

    @Override
    public void dispose() {
        if (batch      != null) { batch.dispose();      batch      = null; }
        if (titleFont  != null) { titleFont.dispose();  titleFont  = null; }
        if (nameFont   != null) { nameFont.dispose();   nameFont   = null; }
        if (infoFont   != null) { infoFont.dispose();   infoFont   = null; }
        if (background != null) { background.dispose(); background = null; }
    }
}
