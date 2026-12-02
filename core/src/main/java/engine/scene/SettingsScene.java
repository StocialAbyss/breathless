package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import engine.io.IOManager;

public class SettingsScene extends Scene {
    private final SceneManager sm;
    private SpriteBatch batch;
    private Texture background; // ⭐ static keeps it in memory forever

    public SettingsScene(IOManager ioManager, SceneManager sceneManager) {
        this.sm = sceneManager;
    }

    @Override 
    public void show() {
        if (batch == null) batch = new SpriteBatch();
        // ⭐ Only load from disk if it's literally not in RAM yet
        if (background == null) {
            background = new Texture(Gdx.files.internal("breathless_background.png"));
        }
    }

    @Override
    public void update(float dt) {
        if (Gdx.input.justTouched()) {
            float mouseX = Gdx.input.getX();
            float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
            float cx = Gdx.graphics.getWidth() / 2f;
            float cy = Gdx.graphics.getHeight() / 2f;

            if (mouseX >= cx + 60 && mouseX <= cx + 160 && mouseY >= cy - 25 && mouseY <= cy + 25) {
                sm.toggleGrid();
            } else if (mouseX >= cx + 60 && mouseX <= cx + 160 && mouseY >= cy - 95 && mouseY <= cy - 45) {
                sm.toggleTheme();
            } else if (mouseX >= cx - 30 && mouseX <= cx + 30 && mouseY >= cy - 190 && mouseY <= cy - 130) {
                sm.setScene("menu"); // Instant because background stays in RAM
            }
        }
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float cx = sw / 2f;
        float cy = sh / 2f;

        batch.begin();
        if (background != null) batch.draw(background, 0, 0, sw, sh);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0, 0, 0, 0.75f);
        sr.rect(cx - 210, cy - 200, 420, 300);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(1, 1, 1, 1);
        sr.rect(cx + 60, cy - 25, 100, 50); 
        sr.rect(cx + 60, cy - 95, 100, 50); 
        sr.line(cx - 15, cy - 160, cx, cy - 145);
        sr.line(cx - 15, cy - 160, cx, cy - 175);
        sr.line(cx - 15, cy - 160, cx + 15, cy - 160);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        if (sm.isGridEnabled()) {
            sr.setColor(0, 1, 0, 1);
            sr.rect(cx + 112, cy - 23, 46, 46);
        } else {
            sr.setColor(1, 0, 0, 1);
            sr.rect(cx + 62, cy - 23, 46, 46);
        }

        if (sm.isDarkTheme()) {
            sr.setColor(0.1f, 0.1f, 0.1f, 1);
            sr.rect(cx + 62, cy - 93, 46, 46);
        } else {
            sr.setColor(0.8f, 0.8f, 0.8f, 1);
            sr.rect(cx + 112, cy - 93, 46, 46);
        }
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override public void dispose() {
        if (batch != null) batch.dispose();
        // ⭐ NEVER dispose background here, or it causes lag next time!
    }
}