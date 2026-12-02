package engine.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import engine.audio.AudioManager;
import engine.ui.MenuButton;

public class EndScene extends Scene {
    private final SceneManager   sm;
    private final SimulationScene sim;
    private SpriteBatch batch;
    private GlyphLayout layout;
    private BitmapFont headingFont;
    private BitmapFont timeFont;
    private BitmapFont infoFont;
    private BitmapFont rankFont;
    private BitmapFont messageFont;

    private Texture background;
    private Texture playAgainTex;
    private Texture leaderboardTex;
    private Texture mainMenuTex;
    private MenuButton playAgainBtn;
    private MenuButton leaderboardBtn;
    private MenuButton mainMenuBtn;
    private Music endMusic;
    private int latestRank = -1;

    public EndScene(SceneManager sceneManager, SimulationScene simulationScene) {
        this.sm  = sceneManager;
        this.sim = simulationScene;
    }

    // Public getter so MenuScene can find and stop this music
    public Music getMusic() { return endMusic; }

    @Override
    public void show() {
        if (batch  == null) batch  = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();
        if (background     == null) background     = new Texture(Gdx.files.internal("EndScene.png"));
        if (playAgainTex   == null) playAgainTex   = new Texture(Gdx.files.internal("button_playagain.png"));
        if (leaderboardTex == null) leaderboardTex = new Texture(Gdx.files.internal("button_leaderboard.png"));
        if (mainMenuTex    == null) mainMenuTex    = new Texture(Gdx.files.internal("button_mainmenu.png"));

        if (headingFont == null || timeFont == null || infoFont == null
                || rankFont == null || messageFont == null) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(
                    Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.color = Color.WHITE;
            p.borderColor = Color.BLACK;
            p.borderWidth = 2f;
            p.size = 28; headingFont  = gen.generateFont(p);
            p.size = 64; timeFont     = gen.generateFont(p);
            p.size = 17; infoFont     = gen.generateFont(p);
            p.size = 15; messageFont  = gen.generateFont(p);
            p.size = 32; rankFont     = gen.generateFont(p);
            gen.dispose();
        }

        layoutButtons();
        saveScore();
        playMusic();
    }

    private void layoutButtons() {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        float btnW    = 210f;
        float btnH    = btnW * playAgainTex.getHeight() / (float) playAgainTex.getWidth();
        float gap     = 20f;
        float totalW  = btnW * 3 + gap * 2;
        float startX  = (sw - totalW) / 2f;
        float rowY    = sh * 0.10f;

        playAgainBtn   = new MenuButton(startX,                    rowY, btnW, btnH);
        leaderboardBtn = new MenuButton(startX + btnW + gap,       rowY, btnW, btnH);
        mainMenuBtn    = new MenuButton(startX + (btnW + gap) * 2f, rowY, btnW, btnH);
    }

    private void saveScore() {
        if (!sim.isScoreSaved()) {
            int seconds = (int) Math.floor(sim.getTimeElapsed());
            sm.getLeaderboardManager().addEntry(
                    sm.getCurrentUsername(), seconds, sim.getCurrentDifficultyLabel());
            latestRank = sm.getLeaderboardManager().getRank(
                    sm.getCurrentUsername(), seconds, sim.getCurrentDifficultyLabel());
            sim.markScoreSaved();
        } else {
            latestRank = sm.getLeaderboardManager().getRank(
                    sm.getCurrentUsername(),
                    (int) Math.floor(sim.getTimeElapsed()),
                    sim.getCurrentDifficultyLabel());
        }
    }

    private void playMusic() {
        if (Gdx.files.internal("EndSceneSong.mp3").exists()) {
            if (endMusic == null) {
                endMusic = Gdx.audio.newMusic(Gdx.files.internal("EndSceneSong.mp3"));
                endMusic.setLooping(true);
            }
            endMusic.setVolume(AudioManager.getInstance().getMusicVolume());
            if (!endMusic.isPlaying()) endMusic.play();
        }
    }

    // Public so SceneManager or MenuScene can stop it
    public void stopEndMusic() {
        if (endMusic != null && endMusic.isPlaying()) endMusic.stop();
    }

    @Override
    public void update(float dt) {
        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();
        playAgainBtn.update(mx, my);
        leaderboardBtn.update(mx, my);
        mainMenuBtn.update(mx, my);

        if (!Gdx.input.justTouched()) return;

        if (playAgainBtn.hovered) {
            stopEndMusic();
            sim.resetSimulation();
            sm.setScene("sim");
        } else if (leaderboardBtn.hovered) {
            // ⭐ NO STOP HERE: music continues into leaderboard as requested
            sm.setScene("leaderboard");
        } else if (mainMenuBtn.hovered) {
            stopEndMusic();
            sim.resetSimulation();
            sm.setScene("menu");
        }
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        int survivedSeconds = (int) Math.floor(sim.getTimeElapsed());
        int mins = survivedSeconds / 60;
        int secs = survivedSeconds % 60;

        batch.begin();
        batch.draw(background, 0, 0, sw, sh);

        drawCentered(headingFont, "TIME SURVIVED", sh * 0.84f, new Color(1f, 1f, 1f, 0.90f));
        drawCentered(timeFont, String.format("%d:%02d", mins, secs), sh * 0.75f, new Color(1f, 0.85f, 0.20f, 1f));
        drawCentered(infoFont, "PLAYER: " + sm.getCurrentUsername() + "   |   FINAL MODE: " + sim.getCurrentDifficultyLabel().toUpperCase(), sh * 0.64f, new Color(0.90f, 0.90f, 0.90f, 1f));

        String endMessage = sim.getEndMessage();
        if (endMessage != null && !endMessage.trim().isEmpty()) {
            drawCenteredWrapped(messageFont, endMessage, sh * 0.575f, sw * 0.60f, new Color(1f, 0.45f, 0.45f, 1f));
        }

        if (latestRank > 0) {
            drawCenteredWrapped(rankFont, "YOU ARE " + ordinal(latestRank).toUpperCase() + " IN THE LEADERBOARD", sh * 0.46f, sw * 0.72f, new Color(0.35f, 0.90f, 1f, 1f));
        }

        drawButton(playAgainBtn,   playAgainTex);
        drawButton(leaderboardBtn, leaderboardTex);
        drawButton(mainMenuBtn,    mainMenuTex);
        batch.end();
    }

    private String ordinal(int n) {
        if (n % 100 >= 11 && n % 100 <= 13) return n + "th";
        switch (n % 10) {
            case 1:  return n + "st";
            case 2:  return n + "nd";
            case 3:  return n + "rd";
            default: return n + "th";
        }
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    private void drawCenteredWrapped(BitmapFont font, String text, float y, float wrapW, Color color) {
        font.setColor(color);
        layout.setText(font, text, color, wrapW, com.badlogic.gdx.utils.Align.center, true);
        font.draw(batch, layout, (Gdx.graphics.getWidth() - wrapW) / 2f, y);
    }

    private void drawButton(MenuButton b, Texture t) {
        float dw = b.w, dh = b.h, dx = b.x, dy = b.y;
        if (b.hovered) { dw *= 1.03f; dh *= 1.03f; dx -= (dw - b.w) / 2f; dy -= (dh - b.h) / 2f; }
        batch.draw(t, dx, dy, dw, dh);
    }
    public void hide() {
        stopEndMusic();
    }

    

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (background != null) background.dispose();
    }
}