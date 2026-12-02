package engine.scene;

import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

public class QuizScene extends Scene {
    private static final Color DIM_BG          = new Color(0f, 0f, 0f, 0.65f);
    private static final Color PANEL_BG        = new Color(0.02f, 0.03f, 0.08f, 0.92f);
    private static final Color PANEL_BORDER    = new Color(1f, 1f, 1f, 0.14f);
    private static final Color OPTION_BG       = new Color(0.12f, 0.12f, 0.18f, 0.90f);
    private static final Color OPTION_HOVER_BG = new Color(0.20f, 0.20f, 0.30f, 0.95f);
    private static final Color OPTION_BORDER   = new Color(1f, 1f, 1f, 0.12f);
    private static final Color HINT_COLOR      = new Color(1f, 1f, 1f, 0.85f);

    private static final class Question {
        final String prompt;
        final String[] options;
        final int correctIndex;
        Question(String prompt, String option1, String option2, String option3, int correctIndex) {
            this.prompt = prompt;
            this.options = new String[] { option1, option2, option3 };
            this.correctIndex = correctIndex;
        }
    }

    private static final Question[] QUESTIONS = {
        // Nicotine & addiction
        new Question("Which substance in vapes is highly addictive?",
            "1) Nicotine", "2) Vitamin C", "3) Caffeine", 0),
        new Question("How much nicotine can one vape pod contain compared to cigarettes?",
            "1) Same as 1 cigarette", "2) Same as a full pack", "3) No nicotine at all", 1),
        new Question("What part of the body does nicotine most affect in teenagers?",
            "1) The liver", "2) The developing brain", "3) The kidneys", 1),
        new Question("How quickly can someone become addicted to nicotine from vaping?",
            "1) After years of use", "2) Within days or weeks", "3) It is not addictive", 1),

        // Singapore laws
        new Question("Which of the following products is banned in Singapore?",
            "1) Vapes", "2) Cigarettes", "3) Nicotine Gum", 0),
        new Question("What is the fine for importing or selling vapes in Singapore?",
            "1) S$500", "2) S$2,000", "3) S$10,000", 1),
        new Question("What is the usual penalty for using a vape in Singapore?",
            "1) Fine", "2) No punishment", "3) Community Service", 0),
        new Question("What is the minimum legal age to buy tobacco or vapes in Singapore?",
        	    "1) 16", "2) 18", "3) 21", 2),
        new Question("Which Singapore government body enforces the vaping ban?",
            "1) SPF", "2) HSA", "3) MOE", 1),
        new Question("Is it legal to bring vapes into Singapore as a tourist?",
            "1) Yes, for personal use", "2) No, it is illegal", "3) Yes, up to 2 devices", 1),

        // Kpod
        new Question("If a vape contains illegal drugs like kpod, what can happen?",
            "1) Small Fine", "2) Community Service", "3) Severe penalties including imprisonment", 2),
        new Question("What makes kpod devices especially dangerous?",
            "1) They are very loud", "2) They may be laced with illegal drugs", "3) They are expensive", 1),
        new Question("Using a kpod laced with illegal drugs in Singapore can result in?",
            "1) A warning letter", "2) Jail time and a heavy fine", "3) Community service only", 1),

        // Health effects
        new Question("What lung disease is linked to vaping?",
            "1) Asthma", "2) Popcorn Lung", "3) Pneumonia", 1),
        new Question("Vape aerosols are made of what?",
            "1) Water vapour", "2) Oxygen", "3) Toxic chemicals and metal particles", 2),
        new Question("Which toxic metals have been found in vape aerosols?",
            "1) Gold and silver", "2) Nickel and lead", "3) Iron and copper", 1),
        new Question("What organ is most directly damaged by smoking cigarettes?",
            "1) The liver", "2) The lungs", "3) The stomach", 1),
        new Question("Smoking increases the risk of which serious disease?",
            "1) Diabetes only", "2) Cancer", "3) Common cold", 1),
        new Question("What happens to your heart attack risk after 24 hours of not smoking?",
            "1) It stays the same", "2) It increases", "3) It decreases", 2),
        new Question("Second-hand smoke raises heart disease risk in non-smokers by roughly how much?",
            "1) 5%", "2) 30%", "3) 100%", 1),
        new Question("How does nicotine affect teenagers differently from adults?",
            "1) It has no effect on teenagers", "2) It permanently harms brain development", "3) It makes them grow faster", 1),

        // Social / awareness
        new Question("Which of these is NOT a reason vaping is dangerous for young people?",
            "1) It is highly addictive", "2) It is calorie-free", "3) It damages the developing brain", 1),
        new Question("What should you do if a friend offers you a vape?",
            "1) Try it once to be polite", "2) Refuse and explain the risks", "3) Report them to police immediately", 1),
        new Question("Where can you report illegal vaping activity in Singapore?",
            "1) Your school counsellor or HSA", "2) Only the police", "3) You cannot report it", 0),
        new Question("How many deaths does smoking cause worldwide every year?",
            "1) About 1 million", "2) About 8 million", "3) About 100,000", 1),
    };

    private final SceneManager sm;
    private final SimulationScene sim;
    private final Random rng = new Random(System.nanoTime());
    private int lastQuestionIndex = -1;

    private SpriteBatch batch;
    private GlyphLayout layout;
    private BitmapFont titleFont;
    private BitmapFont promptFont;
    private BitmapFont optionFont;
    private BitmapFont hintFont;
    private Texture quizBg;
    private SpriteBatch bgBatch;
    private Question current;
    private int hoveredIndex = -1;
    private Rectangle[] optionRects;
    private int lastSw = -1;
    private int lastSh = -1;
    private float panelX;
    private float panelY;
    private float panelW;
    private float panelH;
    private float contentPad;
    private boolean showingResult    = false;
    private boolean answerWasCorrect = false;
    private String  resultMessage    = "";
    private float   resultTimer      = 0f;

    public QuizScene(SceneManager sceneManager, SimulationScene simulationScene) {
        this.sm  = sceneManager;
        this.sim = simulationScene;
    }

    @Override
    public void show() {
        if (batch  == null) batch  = new SpriteBatch();
        if (layout == null) layout = new GlyphLayout();
        if (titleFont == null || promptFont == null || optionFont == null || hintFont == null) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/LuckiestGuy-Regular.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
            p.color = Color.WHITE;
            p.borderColor = Color.BLACK;
            p.borderWidth = 2f;
            p.size = 54; titleFont  = gen.generateFont(p);
            p.size = 26; p.borderWidth = 1.8f; promptFont = gen.generateFont(p);
            p.size = 24; p.borderWidth = 1.6f; optionFont = gen.generateFont(p);
            p.size = 16; p.borderWidth = 1.2f; hintFont   = gen.generateFont(p);
            gen.dispose();
        }
        if (bgBatch == null) bgBatch = new SpriteBatch();
        // Use menu_background.png; fall back to quizscene.png if it doesn't exist
        if (quizBg == null) {
            if (Gdx.files.internal("menu_background.png").exists())
                quizBg = new Texture(Gdx.files.internal("menu_background.png"));
            else if (Gdx.files.internal("quizscene.png").exists())
                quizBg = new Texture(Gdx.files.internal("quizscene.png"));
        }

        int idx = rng.nextInt(QUESTIONS.length);
        if (QUESTIONS.length > 1 && idx == lastQuestionIndex) idx = (idx + 1) % QUESTIONS.length;
        lastQuestionIndex = idx;
        current           = QUESTIONS[idx];
        hoveredIndex      = -1;
        showingResult     = false;
        answerWasCorrect  = false;
        resultMessage     = "";
        resultTimer       = 0f;
        recomputeLayout();
    }

    private void recomputeLayout() {
        lastSw = Gdx.graphics.getWidth();
        lastSh = Gdx.graphics.getHeight();
        panelW = lastSw * 0.78f;
        panelH = lastSh * 0.68f;
        panelX = (lastSw - panelW) / 2f;
        panelY = (lastSh - panelH) / 2f;
        contentPad = Math.max(18f, panelW * 0.04f);
        float optionW    = panelW - contentPad * 2f;
        float optionH    = 62f;
        float optionX    = panelX + contentPad;
        float optionGap  = 14f;
        float optionTopY = panelY + panelH * 0.42f;
        optionRects = new Rectangle[] {
            new Rectangle(optionX, optionTopY,                           optionW, optionH),
            new Rectangle(optionX, optionTopY - (optionH + optionGap),   optionW, optionH),
            new Rectangle(optionX, optionTopY - 2f*(optionH + optionGap), optionW, optionH)
        };
    }

    @Override
    public void update(float dt) {
        if (Gdx.graphics.getWidth() != lastSw || Gdx.graphics.getHeight() != lastSh) recomputeLayout();

        if (showingResult) {
            resultTimer -= dt;
            if (resultTimer <= 0f) {
                if (answerWasCorrect) {
                    if (sim.isReviveQuizPending()) sim.revivePlayerToFullHealthOnce();
                    else sim.completePendingDifficultyQuiz();
                    sm.setScene("sim");
                } else {
                    sim.failPendingQuiz(resultMessage);
                    sm.setScene("end");
                }
            }
            return;
        }

        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();
        hoveredIndex = -1;
        for (int i = 0; i < optionRects.length; i++) {
            if (optionRects[i].contains(mx, my)) { hoveredIndex = i; break; }
        }

        int choice = readChoiceFromKeyboard();
        if (choice != -1) { onAnswerSelected(choice); return; }
        if (Gdx.input.justTouched() && hoveredIndex != -1) onAnswerSelected(hoveredIndex);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            String answer = current.options[current.correctIndex];
            sim.failPendingQuiz("Quiz skipped. Correct answer: " + answer);
            sm.setScene("end");
        }
    }

    private int readChoiceFromKeyboard() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_1)) return 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_2)) return 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_3)) return 2;
        return -1;
    }

    private void onAnswerSelected(int index) {
        answerWasCorrect = current != null && index == current.correctIndex;
        showingResult = true;
        if (answerWasCorrect) {
            resultMessage = sim.isReviveQuizPending()
                ? "Correct! Second life awarded."
                : "Correct! " + sim.getPendingDifficultyLabel().toUpperCase() + " mode unlocked.";
            resultTimer = 1.4f;
        } else {
            resultMessage = "Wrong answer. Correct answer: " + current.options[current.correctIndex];
            resultTimer = 2.8f;
        }
    }

    @Override
    public void render(ShapeRenderer sr) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();
        if (sw != lastSw || sh != lastSh) recomputeLayout();

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (quizBg != null && bgBatch != null) {
            bgBatch.begin();
            bgBatch.draw(quizBg, 0, 0, sw, sh);
            bgBatch.end();
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(DIM_BG);   sr.rect(0, 0, sw, sh);
        sr.setColor(PANEL_BG); sr.rect(panelX, panelY, panelW, panelH);
        if (!showingResult) {
            for (int i = 0; i < optionRects.length; i++) {
                Rectangle r = optionRects[i];
                sr.setColor(i == hoveredIndex ? OPTION_HOVER_BG : OPTION_BG);
                sr.rect(r.x, r.y, r.width, r.height);
                if (i == hoveredIndex) {
                    sr.setColor(1f, 0.85f, 0.25f, 0.80f);
                    sr.rect(r.x, r.y, 6f, r.height);
                }
            }
        }
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(PANEL_BORDER); sr.rect(panelX, panelY, panelW, panelH);
        if (!showingResult) {
            sr.setColor(OPTION_BORDER);
            for (Rectangle r : optionRects) sr.rect(r.x, r.y, r.width, r.height);
        }
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        String title    = sim.isReviveQuizPending() ? "QUIZ" : "CHECKPOINT QUIZ";
        String subtitle = sim.isReviveQuizPending()
            ? "Answer correctly and receive an extra life!"
            : "Answer correctly to unlock " + sim.getPendingDifficultyLabel().toUpperCase() + " mode!";
        layout.setText(titleFont, title);
        float titleHeight = layout.height;
        layout.setText(hintFont, subtitle);
        float subtitleHeight = layout.height;
        float topInset  = Math.max(28f, contentPad * 0.8f);
        float titleY    = panelY + panelH - topInset;
        float subtitleY = titleY - titleHeight - 14f;
        drawCentered(titleFont, title, titleY, Color.WHITE);
        drawCentered(hintFont, subtitle, subtitleY, HINT_COLOR);

        if (showingResult) {
            drawCentered(promptFont, resultMessage, panelY + panelH * 0.50f,
                answerWasCorrect ? new Color(0.35f, 1f, 0.35f, 1f) : new Color(1f, 0.35f, 0.35f, 1f));
        } else if (current != null) {
            float wrapW   = panelW - contentPad * 2f;
            float wrapX   = panelX + contentPad;
            float promptY = Math.min(panelY + panelH * 0.62f, subtitleY - subtitleHeight - 18f);
            drawWrappedCentered(promptFont, current.prompt, wrapX, promptY, wrapW, Color.WHITE);
            for (int i = 0; i < optionRects.length; i++) {
                Rectangle r = optionRects[i];
                optionFont.setColor(i == hoveredIndex ? Color.YELLOW : Color.WHITE);
                layout.setText(optionFont, current.options[i]);
                float textX = r.x + 24f;
                float textY = r.y + (r.height + layout.height) / 2f;
                optionFont.draw(batch, current.options[i], textX, textY);
            }
            drawCentered(hintFont, "Answer with keys 1, 2, 3 or click an option", panelY + 52f, HINT_COLOR);
            drawCentered(hintFont, "Wrong answer ends the run", panelY + 28f, HINT_COLOR);
        }
        batch.end();
    }

    private void drawCentered(BitmapFont font, String text, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    private void drawWrappedCentered(BitmapFont font, String text, float x, float y, float wrapWidth, Color color) {
        font.setColor(color);
        layout.setText(font, text, color, wrapWidth, Align.center, true);
        font.draw(batch, layout, x, y);
    }

    @Override
    public void dispose() {
        if (bgBatch    != null) bgBatch.dispose();
        if (quizBg     != null) quizBg.dispose();
        if (batch      != null) batch.dispose();
        if (titleFont  != null) titleFont.dispose();
        if (promptFont != null) promptFont.dispose();
        if (optionFont != null) optionFont.dispose();
        if (hintFont   != null) hintFont.dispose();
    }
}