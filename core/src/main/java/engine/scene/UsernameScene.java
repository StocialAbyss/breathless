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

public class UsernameScene extends Scene {
    private final SceneManager sm;
    private final SimulationScene sim;
    private SpriteBatch batch;
    private GlyphLayout layout;
    private Texture background;
    private BitmapFont titleFont, textFont;
    private StringBuilder nameBuffer = new StringBuilder();
    private float blinkTimer = 0f;
    private boolean showCursor = true;

    public UsernameScene(SceneManager sceneManager, SimulationScene simulationScene) {
        this.sm = sceneManager;
        this.sim = simulationScene;
    }

    @Override
    public void show() {
        if (batch == null) batch = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();
        if (background == null) background = new Texture(Gdx.files.internal("breathless_background.png"));
        
        if (titleFont == null || textFont == null) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.color = Color.WHITE; p.borderColor = Color.BLACK; p.borderWidth = 2f;
            p.size = 48; titleFont = gen.generateFont(p);
            p.size = 22; textFont = gen.generateFont(p);
            gen.dispose();
        }
        
        nameBuffer.setLength(0);
        String current = sm.getCurrentUsername();
        if (current != null && !"Guest".equalsIgnoreCase(current)) nameBuffer.append(current);
    }

    @Override
    public void update(float dt) {
        blinkTimer += dt;
        if (blinkTimer >= 0.45f) { blinkTimer = 0f; showCursor = !showCursor; }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            String name = nameBuffer.toString().trim();
            sm.setCurrentUsername(name.isEmpty() ? "Guest" : name);
            if (sim != null) sim.resetSimulation();
            sm.setScene("intro");
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            sm.setScene("menu");
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) && nameBuffer.length() > 0) {
            nameBuffer.deleteCharAt(nameBuffer.length() - 1);
        } else {
            appendInput();
        }
    }

    private void appendInput() {
        if (nameBuffer.length() >= 12) return;
        for (int i = Input.Keys.A; i <= Input.Keys.Z; i++) {
            if (Gdx.input.isKeyJustPressed(i)) {
                char c = (char) ('A' + (i - Input.Keys.A));
                nameBuffer.append(Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ? c : Character.toLowerCase(c));
            }
        }
        for (int i = Input.Keys.NUM_0; i <= Input.Keys.NUM_9; i++) {
            if (Gdx.input.isKeyJustPressed(i)) nameBuffer.append((char) ('0' + (i - Input.Keys.NUM_0)));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) nameBuffer.append(' ');
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        batch.begin();
        batch.draw(background, 0, 0, sw, sh);
        drawCentered(titleFont, "ENTER USERNAME", sh * 0.74f, Color.WHITE);
        String shown = nameBuffer.toString() + (showCursor ? "_" : "");
        drawCentered(titleFont, shown, sh * 0.50f, Color.WHITE);
        drawCentered(textFont, "Press ENTER to start", sh * 0.36f, Color.YELLOW);
        batch.end();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    @Override public void dispose() { batch.dispose(); background.dispose(); }
}