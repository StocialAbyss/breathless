package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import engine.audio.AudioManager;
import engine.io.IOManager;
import engine.io.InputAction;
import engine.io.InputBinding;

public class KeybindScene extends Scene {

    private final IOManager    io;
    private final SceneManager sm;

    private SpriteBatch batch;
    private GlyphLayout layout;
    private BitmapFont  titleFont;
    private BitmapFont  labelFont;
    private BitmapFont  smallFont;

    private Texture background;
    private Texture backTex;

    // Pill row colors: green, yellow, yellow, orange, red
    private static final float[][] ROW_RGB = {
        {0.18f, 0.78f, 0.18f},
        {0.95f, 0.80f, 0.08f},
        {0.95f, 0.80f, 0.08f},
        {0.97f, 0.52f, 0.06f},
        {0.88f, 0.16f, 0.10f},
    };
    private static final float[][] ROW_DARK = {
        {0.09f, 0.48f, 0.09f},
        {0.65f, 0.52f, 0.03f},
        {0.65f, 0.52f, 0.03f},
        {0.65f, 0.32f, 0.03f},
        {0.55f, 0.08f, 0.05f},
    };

    private static class Btn {
        float x, y, w, h;
        boolean hovered;
        Btn(float x, float y, float w, float h) { this.x=x; this.y=y; this.w=w; this.h=h; }
        void update(float mx, float my) { hovered = mx>=x && mx<=x+w && my>=y && my<=y+h; }
    }

    private Btn[] actionBtns;
    private static final InputAction[] ACTIONS = {
        InputAction.MOVE_UP, InputAction.MOVE_DOWN,
        InputAction.MOVE_LEFT, InputAction.MOVE_RIGHT,
        InputAction.THRUST
    };
    private Btn backBtn;
    private InputAction waitingFor = null;

    // Slider drag state
    private boolean draggingMusic = false;
    private boolean draggingSfx   = false;

    // Each slider is half the width, placed side by side
    private static final float SLIDER_W = 200f;
    private static final float SLIDER_H = 8f;

    public KeybindScene(IOManager ioManager, SceneManager sceneManager) {
        this.io = ioManager;
        this.sm = sceneManager;
    }

    @Override
    public void show() {
        if (batch  == null) batch  = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();
        if (background == null) background = new Texture(Gdx.files.internal("menu_background.png"));
        if (backTex    == null) backTex    = new Texture(Gdx.files.internal("button_mainmenu.png"));

        if (titleFont == null || labelFont == null || smallFont == null) {
            FreeTypeFontGenerator gen =
                new FreeTypeFontGenerator(Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.color = Color.WHITE; p.borderColor = Color.BLACK; p.borderWidth = 2;
            p.size = 34; titleFont = gen.generateFont(p);
            p.size = 16; labelFont = gen.generateFont(p);
            p.size = 13; smallFont = gen.generateFont(p);
            gen.dispose();
        }

        layoutButtons();
    }

    private void layoutButtons() {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float cx = sw / 2f;

        float rowW = 320f, rowH = 34f, gap = 7f;
        float topRowY = sh * 0.58f;

        actionBtns = new Btn[ACTIONS.length];
        for (int i = 0; i < ACTIONS.length; i++)
            actionBtns[i] = new Btn(cx - rowW/2f, topRowY - i*(rowH+gap), rowW, rowH);

        float bw = 190f;
        float bh = bw * backTex.getHeight() / (float) backTex.getWidth();
        backBtn = new Btn(cx - bw/2f, sh * 0.03f, bw, bh);
    }

    // Slider geometry
    private static final float SLIDER_GAP = 30f;

    private float musicSliderX(float cx) { return cx - SLIDER_W - SLIDER_GAP / 2f; }
    private float sfxSliderX(float cx)   { return cx + SLIDER_GAP / 2f; }
    private float sliderY(float sh)      { return sh * 0.22f; }

    @Override
    public void update(float dt) {
        float sh = Gdx.graphics.getHeight();
        float cx = Gdx.graphics.getWidth() / 2f;
        float mx = Gdx.input.getX();
        float my = sh - Gdx.input.getY();

        float msX = musicSliderX(cx);
        float ssX = sfxSliderX(cx);
        float sY  = sliderY(sh);

        boolean touching = Gdx.input.isTouched();

        if (touching) {
            // Music slider
            if (!draggingSfx && (draggingMusic ||
                (my >= sY-14 && my <= sY+22 && mx >= msX-10 && mx <= msX+SLIDER_W+10))) {
                draggingMusic = true;
                AudioManager.getInstance().setMusicVolume(Math.max(0f, Math.min(1f, (mx - msX) / SLIDER_W)));
            }
            // SFX slider
            else if (!draggingMusic && (draggingSfx ||
                (my >= sY-14 && my <= sY+22 && mx >= ssX-10 && mx <= ssX+SLIDER_W+10))) {
                draggingSfx = true;
                AudioManager.getInstance().setSfxVolume(Math.max(0f, Math.min(1f, (mx - ssX) / SLIDER_W)));
            }
        } else {
            if (draggingMusic || draggingSfx) AudioManager.getInstance().save();
            draggingMusic = false;
            draggingSfx   = false;
        }

        for (Btn b : actionBtns) b.update(mx, my);
        backBtn.update(mx, my);

        if (waitingFor != null) {
            int pressed = getAnyKeyJustPressed();
            if (pressed != -1) {
                io.bindKey(waitingFor, pressed);
                waitingFor = null;
            }
            return;
        }

        if (!Gdx.input.justTouched()) return;
        for (int i = 0; i < actionBtns.length; i++)
            if (actionBtns[i].hovered) { waitingFor = ACTIONS[i]; return; }
        if (backBtn.hovered) sm.setScene("menu");
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float cx = sw / 2f;

        batch.begin();
        batch.draw(background, 0, 0, sw, sh);
        batch.end();

        // Keybind row pills
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < actionBtns.length; i++) {
            Btn b = actionBtns[i];
            boolean waiting = (ACTIONS[i] == waitingFor);
            float r = b.h / 2f;

            // Bevel
            float[] dk = waiting ? new float[]{0.50f,0.45f,0.02f} : ROW_DARK[i];
            sr.setColor(dk[0], dk[1], dk[2], 1f);
            drawPill(sr, b.x+2f, b.y-4f, b.w, b.h, r);

            // Face
            if (waiting) { sr.setColor(0.97f, 0.88f, 0.10f, 1f); }
            else {
                float[] c = ROW_RGB[i]; float boost = b.hovered ? 0.10f : 0f;
                sr.setColor(Math.min(c[0]+boost,1f), Math.min(c[1]+boost,1f), Math.min(c[2]+boost,1f), 1f);
            }
            drawPill(sr, b.x, b.y, b.w, b.h, r);
            // Shine
            sr.setColor(1f, 1f, 1f, 0.25f);
            sr.rect(b.x + r, b.y + b.h - 7f, b.w - r*2f, 5f);
        }

        // Sliders
        float msX = musicSliderX(cx);
        float ssX = sfxSliderX(cx);
        float sY  = sliderY(sh);

        // Music slider (blue)
        drawSlider(sr, msX, sY, SLIDER_W, AudioManager.getInstance().getMusicVolume(), 0.18f, 0.55f, 1.0f);
        // SFX slider (orange)
        drawSlider(sr, ssX, sY, SLIDER_W, AudioManager.getInstance().getSfxVolume(),   1.0f,  0.55f, 0.10f);

        sr.end();

        // Pill outlines
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0f, 0f, 0f, 1f);
        for (Btn b : actionBtns) drawPillOutline(sr, b.x, b.y, b.w, b.h, b.h/2f);
        sr.end();

        // Text
        batch.begin();

        // Title
        titleFont.setColor(Color.WHITE);
        drawCentered(titleFont, "SETTINGS", sh * 0.69f);

        // Row labels
        for (int i = 0; i < ACTIONS.length; i++) {
            Btn b = actionBtns[i];
            boolean waiting = (ACTIONS[i] == waitingFor);
            String keyText = "(unbound)";
            if (io != null) {
                InputBinding bind = io.getBinding(ACTIONS[i]);
                if (bind != null)
                    keyText = bind.isMouse() ? "MOUSE("+bind.getCode()+")" : Input.Keys.toString(bind.getCode());
            }
            String label = waiting ? "> PRESS A KEY..." :
                ACTIONS[i].name().replace("_"," ") + "   :   " + keyText;
            labelFont.setColor(waiting ? Color.BLACK : Color.WHITE);
            layout.setText(labelFont, label);
            labelFont.draw(batch, label, b.x+(b.w-layout.width)/2f, b.y+(b.h+layout.height)/2f);
        }

        // Music label 
        smallFont.setColor(new Color(0.40f, 0.72f, 1f, 1f));
        String musicLabel = "MUSIC  " + (int)(AudioManager.getInstance().getMusicVolume()*100) + "%";
        layout.setText(smallFont, musicLabel);
        smallFont.draw(batch, musicLabel, msX + (SLIDER_W - layout.width)/2f, sY + 26f);

        // SFX label 
        smallFont.setColor(new Color(1f, 0.65f, 0.20f, 1f));
        String sfxLabel = "SOUND FX  " + (int)(AudioManager.getInstance().getSfxVolume()*100) + "%";
        layout.setText(smallFont, sfxLabel);
        smallFont.draw(batch, sfxLabel, ssX + (SLIDER_W - layout.width)/2f, sY + 26f);

        // Prompt between sliders and back button
        String prompt = waitingFor != null ? "Press any key to rebind: "+waitingFor
                                           : "Click a row, then press a key to rebind";
        smallFont.setColor(Color.WHITE);
        layout.setText(smallFont, prompt);
        smallFont.draw(batch, prompt, cx - layout.width/2f, sh * 0.17f);

        // Back button
        float bx = backBtn.x, by = backBtn.y, bw = backBtn.w, bh = backBtn.h;
        if (backBtn.hovered) { bw*=1.02f; bh*=1.02f; bx-=(bw-backBtn.w)/2f; by-=(bh-backBtn.h)/2f; }
        batch.draw(backTex, bx, by, bw, bh);

        batch.end();
    }

    private void drawSlider(ShapeRenderer sr, float x, float y, float w, float val,
                            float r, float g, float b) {
        sr.setColor(0.15f, 0.15f, 0.15f, 0.85f); sr.rect(x, y, w, SLIDER_H);
        sr.setColor(r, g, b, 1f); sr.rect(x, y, w*val, SLIDER_H);
        float kx = x + w*val;
        sr.setColor(1f, 1f, 1f, 1f); sr.rect(kx-6f, y-6f, 12f, 20f);
    }

    private void drawPill(ShapeRenderer sr, float x, float y, float w, float h, float r) {
        sr.rect(x+r, y, w-r*2f, h);
        sr.circle(x+r, y+h/2f, r, 18);
        sr.circle(x+w-r, y+h/2f, r, 18);
    }

    private void drawPillOutline(ShapeRenderer sr, float x, float y, float w, float h, float r) {
        sr.line(x+r, y+h, x+w-r, y+h); sr.line(x+r, y, x+w-r, y);
        sr.line(x, y+r, x, y+h-r); sr.line(x+w, y+r, x+w, y+h-r);
    }

    private void drawCentered(BitmapFont font, String text, float y) {
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth()-layout.width)/2f, y);
    }

    private int getAnyKeyJustPressed() {
        for (int k = 0; k < 256; k++) if (Gdx.input.isKeyJustPressed(k)) return k;
        return -1;
    }

    @Override
    public void dispose() {
        if (batch      != null) batch.dispose();
        if (titleFont  != null) titleFont.dispose();
        if (labelFont  != null) labelFont.dispose();
        if (smallFont  != null) smallFont.dispose();
        if (background != null) background.dispose();
        if (backTex    != null) backTex.dispose();
    }
}