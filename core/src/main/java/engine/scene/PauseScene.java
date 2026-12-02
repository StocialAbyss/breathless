package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.Random;

import engine.audio.AudioManager;
import engine.ui.MenuButton;

public class PauseScene extends Scene {

    private final SceneManager   sm;
    private final SimulationScene sim;

    private SpriteBatch batch;
    private GlyphLayout layout;

    private BitmapFont titleFont;
    private BitmapFont infoFont;
    private BitmapFont statFont;
    private BitmapFont factLabelFont;

    private Texture gameplayBgTex;
    private Texture continueTex;
    private Texture restartTex;
    private Texture mainMenuTex;

    private MenuButton continueBtn;
    private MenuButton restartBtn;
    private MenuButton mainMenuBtn;

    // Slider drag state
    private boolean draggingMusic = false;
    private boolean draggingSfx   = false;

    private final Random rng = new Random();
    private String currentFact = "";
    private final String[] facts = {
        "Vaping can cause 'Popcorn Lung' — irreversible lung scarring.",
        "One vape pod can contain as much nicotine as 20 cigarettes.",
        "Second-hand smoke contains over 7,000 toxic chemicals.",
        "Nicotine in vapes can permanently harm adolescent brain growth.",
        "Smoking is the leading cause of preventable death worldwide.",
        "E-cigarettes can contain heavy metals like nickel and lead.",
        "Vaping increases the risk of heart disease and lung failure.",
        "Non-smokers exposed to smoke have a 30% higher heart disease risk.",
        "Vape aerosols are NOT water vapor — they are toxic chemicals.",
        "Quitting smoking for just 24 hours lowers your heart attack risk."
    };

    // ── Slider geometry (side by side, matching KeybindScene style) ───────────
    private static final float SLIDER_W   = 180f;
    private static final float SLIDER_H   = 8f;
    private static final float SLIDER_GAP = 28f;

    private float musicSliderX(float cx) { return cx - SLIDER_W - SLIDER_GAP / 2f; }
    private float sfxSliderX  (float cx) { return cx + SLIDER_GAP / 2f; }
    private float sliderY     (float sh) { return sh * 0.200f; }

    public PauseScene(SceneManager sceneManager, SimulationScene simulationScene) {
        this.sm  = sceneManager;
        this.sim = simulationScene;
    }

    @Override
    public void show() {
        if (batch  == null) batch  = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();

        currentFact = facts[rng.nextInt(facts.length)];

        if (gameplayBgTex == null) gameplayBgTex = new Texture(Gdx.files.internal("gameplay_background.png"));
        if (continueTex   == null) continueTex   = new Texture(Gdx.files.internal("button_continue.png"));
        if (restartTex    == null) restartTex     = new Texture(Gdx.files.internal("button_restart.png"));
        if (mainMenuTex   == null) mainMenuTex    = new Texture(Gdx.files.internal("button_mainmenu.png"));

        if (titleFont == null || infoFont == null || statFont == null || factLabelFont == null) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(
                    Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.color = Color.WHITE; p.borderColor = Color.BLACK; p.borderWidth = 2f;
            p.size = 52; titleFont     = gen.generateFont(p);
            p.size = 20; statFont      = gen.generateFont(p);
            p.size = 15; infoFont      = gen.generateFont(p);
            p.size = 13; p.borderWidth = 1f; factLabelFont = gen.generateFont(p);
            gen.dispose();
        }

        setupButtons();
    }

    private void setupButtons() {
        float sw   = Gdx.graphics.getWidth();
        float sh   = Gdx.graphics.getHeight();
        float btnW = 240f;
        float btnH = btnW * continueTex.getHeight() / (float) continueTex.getWidth();
        float bx   = (sw - btnW) / 2f;

        continueBtn = new MenuButton(bx, sh * 0.565f, btnW, btnH);
        restartBtn  = new MenuButton(bx, sh * 0.435f, btnW, btnH);
        mainMenuBtn = new MenuButton(bx, sh * 0.305f, btnW, btnH);
    }

    @Override
    public void update(float dt) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float cx = sw / 2f;
        float mx = Gdx.input.getX();
        float my = sh - Gdx.input.getY();

        continueBtn.update(mx, my);
        restartBtn.update(mx, my);
        mainMenuBtn.update(mx, my);

        float msX = musicSliderX(cx);
        float ssX = sfxSliderX(cx);
        float sY  = sliderY(sh);

        boolean touching = Gdx.input.isTouched();

        if (touching) {
            // Music slider
            if (!draggingSfx && (draggingMusic ||
                    (my >= sY - 14f && my <= sY + 22f
                            && mx >= msX - 10f && mx <= msX + SLIDER_W + 10f))) {
                draggingMusic = true;
                AudioManager.getInstance().setMusicVolume(Math.max(0f, Math.min(1f, (mx - msX) / SLIDER_W)));
                sim.applyMusicVolume();
            }
            // SFX slider
            else if (!draggingMusic && (draggingSfx ||
                    (my >= sY - 14f && my <= sY + 22f
                            && mx >= ssX - 10f && mx <= ssX + SLIDER_W + 10f))) {
                draggingSfx = true;
                AudioManager.getInstance().setSfxVolume(Math.max(0f, Math.min(1f, (mx - ssX) / SLIDER_W)));
            }
        } else {
            if (draggingMusic || draggingSfx) AudioManager.getInstance().save();
            draggingMusic = false;
            draggingSfx   = false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) { sm.setScene("sim"); return; }
        if (!Gdx.input.justTouched()) return;
        if      (continueBtn.hovered) { sm.setScene("sim"); }
        else if (restartBtn.hovered)  { sim.resetSimulation(); sm.setScene("sim"); }
        else if (mainMenuBtn.hovered) { sim.resetSimulation(); sm.setScene("menu"); }
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float cx = sw / 2f;

        // Background
        batch.begin();
        if (gameplayBgTex != null) batch.draw(gameplayBgTex, 0, 0, sw, sh);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Dim overlay
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.50f);
        sr.rect(0, 0, sw, sh);
        sr.end();

        // Panel
        float pW = sw * 0.55f;
        float pH = sh * 0.88f;
        float pX = (sw - pW) / 2f;
        float pY = (sh - pH) / 2f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.30f);
        sr.rect(pX + 6f, pY - 6f, pW, pH);          // shadow
        sr.setColor(0.04f, 0.04f, 0.12f, 0.94f);
        sr.rect(pX, pY, pW, pH);                      // body
        sr.setColor(0.18f, 0.45f, 1.0f, 0.90f);
        sr.rect(pX, pY + pH - 6f, pW, 6f);           // top accent
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.25f, 0.45f, 0.85f, 0.55f);
        sr.rect(pX, pY, pW, pH);
        sr.end();

        // Divider
        float divY = sh * 0.285f;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(1f, 1f, 1f, 0.08f);
        sr.rect(pX + 24f, divY, pW - 48f, 1.5f);
        sr.end();

        // Sliders
        float msX = musicSliderX(cx);
        float ssX = sfxSliderX(cx);
        float sY  = sliderY(sh);

        // Music slider (blue)
        drawSlider(sr, msX, sY, AudioManager.getInstance().getMusicVolume(), 0.18f, 0.55f, 1.0f);
        // SFX slider (orange)
        drawSlider(sr, ssX, sY, AudioManager.getInstance().getSfxVolume(),   1.0f,  0.55f, 0.10f);

        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Text & buttons
        batch.begin();

        // Title
        drawCentered(titleFont, "PAUSED", pY + pH - 68f, Color.WHITE);

        // Buttons
        drawButton(continueBtn, continueTex);
        drawButton(restartBtn,  restartTex);
        drawButton(mainMenuBtn, mainMenuTex);

        // Stats row
        float statsY = sh * 0.310f;
        float leftX  = pX + pW * 0.10f;
        float rightX = pX + pW * 0.90f;
        drawLeft (statFont, "TIME:  " + (int) sim.getTimeElapsed() + "s",
                leftX, statsY, new Color(1f, 0.85f, 0.25f, 1f));
        drawRight(statFont, "HP:  " + sim.getPlayerHealth() + " / 100",
                rightX, statsY, new Color(0.35f, 1f, 0.45f, 1f));

        // Slider labels
        String musicLabel = "MUSIC  " + (int)(AudioManager.getInstance().getMusicVolume() * 100) + "%";
        layout.setText(infoFont, musicLabel);
        infoFont.setColor(new Color(0.40f, 0.72f, 1f, 1f));
        infoFont.draw(batch, musicLabel, msX + (SLIDER_W - layout.width) / 2f, sY + 24f);

        String sfxLabel = "SOUND FX  " + (int)(AudioManager.getInstance().getSfxVolume() * 100) + "%";
        layout.setText(infoFont, sfxLabel);
        infoFont.setColor(new Color(1f, 0.65f, 0.20f, 1f));
        infoFont.draw(batch, sfxLabel, ssX + (SLIDER_W - layout.width) / 2f, sY + 24f);

        // Did You Know
        drawCentered(factLabelFont, "DID YOU KNOW?",
                sh * 0.185f, new Color(1f, 0.85f, 0.25f, 1f));
        drawCenteredWrapped(infoFont, currentFact,
                sh * 0.155f, pW * 0.82f, new Color(0.88f, 0.88f, 0.88f, 1f));

        batch.end();
    }

    // Drawing helpers
    private void drawSlider(ShapeRenderer sr, float x, float y,
                            float val, float r, float g, float b) {
        // Start a fresh Filled block for this slider
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.18f, 0.18f, 0.22f, 0.90f);
        sr.rect(x, y, SLIDER_W, SLIDER_H);
        sr.setColor(r, g, b, 1f);
        sr.rect(x, y, SLIDER_W * val, SLIDER_H);
        sr.setColor(1f, 1f, 1f, 1f);
        sr.circle(x + SLIDER_W * val, y + SLIDER_H / 2f, 8f, 16);
        sr.end();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    private void drawCenteredWrapped(BitmapFont font, String text,
                                     float y, float wrapW, Color color) {
        font.setColor(color);
        layout.setText(font, text, color, wrapW, com.badlogic.gdx.utils.Align.center, true);
        font.draw(batch, layout, (Gdx.graphics.getWidth() - wrapW) / 2f, y);
    }

    private void drawLeft(BitmapFont font, String text, float x, float y, Color color) {
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    private void drawRight(BitmapFont font, String text, float x, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, x - layout.width, y);
    }

    private void drawButton(MenuButton b, Texture t) {
        float dw = b.w, dh = b.h, dx = b.x, dy = b.y;
        if (b.hovered) {
            dw *= 1.04f; dh *= 1.04f;
            dx -= (dw - b.w) / 2f; dy -= (dh - b.h) / 2f;
        }
        batch.draw(t, dx, dy, dw, dh);
    }

    @Override
    public void dispose() {
        if (batch         != null) batch.dispose();
        if (titleFont     != null) titleFont.dispose();
        if (infoFont      != null) infoFont.dispose();
        if (statFont      != null) statFont.dispose();
        if (factLabelFont != null) factLabelFont.dispose();
        if (gameplayBgTex != null) gameplayBgTex.dispose();
        if (continueTex   != null) continueTex.dispose();
        if (restartTex    != null) restartTex.dispose();
        if (mainMenuTex   != null) mainMenuTex.dispose();
    }
}