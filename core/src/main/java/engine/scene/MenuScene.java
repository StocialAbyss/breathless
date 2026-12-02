package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import engine.audio.AudioManager;
import engine.io.IOManager;
import engine.ui.MenuButton;

public class MenuScene extends Scene {

    private final SceneManager sm;
    private final SimulationScene sim;
    
    private SpriteBatch batch;
    private Animation<TextureRegion> backgroundAnimation;
    private Array<Texture> frameTextures; 
    private Texture startTex, settingsTex, leaderboardTex, exitTex;
    private boolean fullyLoaded = false;

    private float stateTime;
    private MenuButton startBtn, settingsBtn, leaderboardBtn, exitBtn;
    private Music menuMusic;

    public MenuScene(IOManager ioManager, SceneManager sceneManager, SimulationScene simulationScene) {
        this.sm = sceneManager;
        this.sim = simulationScene;
    }

    @Override
    public void show() {
        if (batch == null) batch = new SpriteBatch();

        if (!fullyLoaded) {
            frameTextures = new Array<>();
            Array<TextureRegion> frames = new Array<>();
            for (int i = 1; i <= 192; i++) {
                String fileName = "MenuScene (" + i + ").png";
                if (Gdx.files.internal(fileName).exists()) {
                    Texture tex = new Texture(Gdx.files.internal(fileName));
                    frameTextures.add(tex);
                    frames.add(new TextureRegion(tex));
                }
            }
            if (frames.size > 0) backgroundAnimation = new Animation<>(0.05f, frames, Animation.PlayMode.LOOP);
            startTex       = new Texture(Gdx.files.internal("button_start.png"));
            settingsTex    = new Texture(Gdx.files.internal("button_setting.png"));
            leaderboardTex = new Texture(Gdx.files.internal("button_leaderboard.png"));
            exitTex        = new Texture(Gdx.files.internal("button_exit.png"));
            fullyLoaded = true;
        }        // Start Menu Music
        if (Gdx.files.internal("MenuSceneSong.mp3").exists()) {
            if (menuMusic == null) {
                menuMusic = Gdx.audio.newMusic(Gdx.files.internal("MenuSceneSong.mp3"));
                menuMusic.setLooping(true);
            }
            menuMusic.setVolume(AudioManager.getInstance().getMusicVolume());
            if (!menuMusic.isPlaying()) menuMusic.play();
        }
        
        stateTime = 0f;
        setupLayout();
    }

    private void stopMenuMusic() { if (menuMusic != null && menuMusic.isPlaying()) menuMusic.stop(); }

    @Override
    public void hide() {
        stopMenuMusic();
    }

    private void setupLayout() {
        float sw = Gdx.graphics.getWidth(), sh = Gdx.graphics.getHeight();
        float tw = 280f, x = (sw - tw) / 2f;
        float h1 = tw * startTex.getHeight() / (float) startTex.getWidth();
        float h2 = tw * settingsTex.getHeight() / (float) settingsTex.getWidth();
        float h3 = tw * leaderboardTex.getHeight() / (float) leaderboardTex.getWidth();
        float h4 = tw * exitTex.getHeight() / (float) exitTex.getWidth();

        float boxBottom = sh * 0.05f, boxTop = sh * 0.62f;
        float totalH = h1 + h2 + h3 + h4;
        float gap = (boxTop - boxBottom - totalH) / 3f;

        exitBtn        = new MenuButton(x, boxBottom, tw, h4);
        leaderboardBtn = new MenuButton(x, boxBottom + h4 + gap, tw, h3);
        settingsBtn    = new MenuButton(x, boxBottom + h4 + h3 + 2*gap, tw, h2);
        startBtn       = new MenuButton(x, boxBottom + h4 + h3 + h2 + 3*gap, tw, h1);
    }

    @Override
    public void update(float dt) {
        stateTime += dt;
        float mx = Gdx.input.getX(), my = Gdx.graphics.getHeight() - Gdx.input.getY();
        if (startBtn != null) startBtn.update(mx, my);
        if (settingsBtn != null) settingsBtn.update(mx, my);
        if (leaderboardBtn != null) leaderboardBtn.update(mx, my);
        if (exitBtn != null) exitBtn.update(mx, my);

        if (Gdx.input.justTouched()) {
            if (startBtn.hovered) {
                stopMenuMusic();
                if (sim != null) sim.resetSimulation();
                sm.setScene("username");
            } else if (settingsBtn.hovered) {
                sm.setScene("keybind");
            } else if (leaderboardBtn.hovered) {
                sm.setScene("leaderboard");
            } else if (exitBtn.hovered) {
                Gdx.app.exit();
            }
        }
    }

    @Override
    public void render(ShapeRenderer sr) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        if (backgroundAnimation != null) {
            batch.draw(backgroundAnimation.getKeyFrame(stateTime), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        drawButton(startBtn, startTex);
        drawButton(settingsBtn, settingsTex);
        drawButton(leaderboardBtn, leaderboardTex);
        drawButton(exitBtn, exitTex);
        batch.end();
    }

    private void drawButton(MenuButton b, Texture tex) {
        float s = b.hovered ? 1.03f : 1.0f;
        batch.draw(tex, b.x - (b.w*(s-1)/2), b.y - (b.h*(s-1)/2), b.w*s, b.h*s);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (menuMusic != null) menuMusic.dispose();
    }
}