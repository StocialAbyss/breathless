package engine.scene;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import engine.audio.AudioManager;
import engine.collision.CollisionListener;
import engine.collision.CollisionManager;
import engine.collision.CollisionProfile;
import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.game.DifficultyLevel;
import engine.game.GameProgressionManager;
import engine.io.IOManager;
import engine.movement.MovementManager;
import engine.renderer.CharacterRenderer;
import engine.renderer.HudRenderer;
import engine.renderer.ParticleSystemRenderer;
import game.factory.KpodFactory;
import game.factory.SmokerFactory;
import game.factory.VaperFactory;
import engine.entity.factory.EntityFactory;
import engine.entity.factory.EntityFactoryRegistry;
import engine.io.PlayerInputController;
import engine.entity.EntityType;
import engine.game.DifficultyConfig;

public class SimulationScene extends Scene implements CollisionListener {

	private float spawnTimer = 0f;
	private final float spawnInterval = 1.5f; 


	private static final int DAMAGE_SMOKER = 20;
	private static final int DAMAGE_VAPER = 35;
	private static final int DAMAGE_KPOD = 100;

	private final List<Entity> entities;
	private final MovementManager movementManager;
	private final CollisionManager collisionManager;
	private final IOManager ioManager;
	private final SceneManager sceneManager;
	private final Random rng = new Random();

	private final List<Vector2> startPositions = new ArrayList<>();
	private final List<Vector2> startVelocities = new ArrayList<>();

	private SpriteBatch hudBatch;
	private BitmapFont hudFont;
	private GlyphLayout hudLayout;
	private HudRenderer hudRenderer;
	private CharacterRenderer characterRenderer;
	private ParticleSystemRenderer particleRenderer;
	private PlayerInputController inputController;
	private GameProgressionManager progressionManager;
	private static final float HUD_MARGIN = 15f;
	private static final float HUD_SAFE_ZONE = 92f;
	private static final float HUD_BOTTOM_MARGIN = 10f;

	private float timeElapsed = 0f;
	private SpriteBatch backgroundBatch;
	private Texture backgroundTexture;
	private Music gameplayMusic;
	private String killerType = "SMOKER";
	private DifficultyLevel currentDifficulty = DifficultyLevel.EASY;
	private DifficultyLevel pendingDifficulty = null;
	private boolean pendingReviveQuiz = false;
	private boolean extraLifeUsed = false;
	private boolean scoreSaved = false;
	private String endMessage = "";

	private static final float HEAD_R = 28f;
	private static final float BODY_H = 36f;
	private static final float BODY_OFF_Y = 22f;

	private EntityFactoryRegistry factoryRegistry;

	private float entitySz = 45f; 

	// Constructor

	public SimulationScene(List<Entity> entities, MovementManager movementManager, CollisionManager collisionManager,
			IOManager ioManager, SceneManager sceneManager) {
		this.entities = entities;
		this.movementManager = movementManager;
		this.collisionManager = collisionManager;
		this.ioManager = ioManager;
		this.sceneManager = sceneManager;

		if (entities != null) {
			for (Entity e : entities) {
				startPositions.add(new Vector2(e.getX(), e.getY()));
				startVelocities.add(new Vector2(e.getVx(), e.getVy()));
			}
		}

		initHud();
		characterRenderer = new CharacterRenderer();
		particleRenderer = new ParticleSystemRenderer(HEAD_R, BODY_H, BODY_OFF_Y);
		inputController = new PlayerInputController();
		progressionManager = new GameProgressionManager();
		updateMovementPlayableBounds();
		resetSimulation();
	}

	// CollisionListener implementation
	@Override
	public void onPlayerCollision(Entity player, Entity other) {
	    if (player == null || other == null) return;

	    EntityType type = other.getType();

	    if (type == EntityType.SMOKER) {
	        player.damage(DAMAGE_SMOKER);
	        killerType = "SMOKER";
	        AudioManager.getInstance().playSfx("cough");

	    } else if (type == EntityType.VAPER) {
	        player.damage(DAMAGE_VAPER);
	        killerType = "VAPER";
	        AudioManager.getInstance().playSfx("cough");

	    } else if (type == EntityType.KPOD) {
	        player.damage(DAMAGE_KPOD);
	        killerType = "KPOD";
	        AudioManager.getInstance().playSfx("cough");
	    }
	}
	

	public void applyMusicVolume() {
		if (gameplayMusic != null)
			gameplayMusic.setVolume(AudioManager.getInstance().getMusicVolume());
	}

	private Entity spawn(EntityType type) {

		if (type == EntityType.KPOD) {
			return null; // handled separately
		}

		EntityFactory<? extends Entity> factory = factoryRegistry.getFactory(type.name());

		if (factory == null)
			return null;

		return factory.create();
	}
	// NPC initialisation
	public void initialiseNPCs(float entitySize) {
		factoryRegistry = new EntityFactoryRegistry();
		boolean hasNonPlayerEntities = false;
		for (Entity e : entities) {
			if (e != null && e.getKind() != EntityKind.PLAYER) {
				hasNonPlayerEntities = true;
				break;
			}
		}

		if (hasNonPlayerEntities) {
			System.out.println("NPCs already initialised — skipping.");
			return;
		}

		this.entitySz = entitySize;

		// Register factories
		factoryRegistry.registerFactory("SMOKER", new SmokerFactory(movementManager, entitySz));
		factoryRegistry.registerFactory("VAPER", new VaperFactory(movementManager, entitySz));

		// KPOD factories / creation
		// If you want 3 total KPODs, add a third fixed-position factory
		factoryRegistry.registerFactory("KPOD0", new KpodFactory(movementManager, entitySz, 300, 250));
		factoryRegistry.registerFactory("KPOD1", new KpodFactory(movementManager, entitySz, 450, 250));
		factoryRegistry.registerFactory("KPOD2", new KpodFactory(movementManager, entitySz, 600, 250));

		Entity kpod0 = factoryRegistry.getFactory("KPOD0").create();
		Entity kpod1 = factoryRegistry.getFactory("KPOD1").create();
		Entity kpod2 = factoryRegistry.getFactory("KPOD2").create();

		entities.add(kpod0);
		startPositions.add(new Vector2(kpod0.getX(), kpod0.getY()));
		startVelocities.add(new Vector2(0, 0));

		entities.add(kpod1);
		startPositions.add(new Vector2(kpod1.getX(), kpod1.getY()));
		startVelocities.add(new Vector2(0, 0));

		entities.add(kpod2);
		startPositions.add(new Vector2(kpod2.getX(), kpod2.getY()));
		startVelocities.add(new Vector2(0, 0));

		applyDifficulty(currentDifficulty);
	}

	// Scene lifecycle

	private void initHud() {
		hudBatch = new SpriteBatch();
		hudFont = new BitmapFont();
		hudLayout = new GlyphLayout();
		backgroundBatch = new SpriteBatch();
	}

	public void resetSimulation() {
		timeElapsed = 0f;
		killerType = "SMOKER"; 
		pendingDifficulty = null;
		pendingReviveQuiz = false;
		extraLifeUsed = false;
		currentDifficulty = DifficultyLevel.EASY;
		scoreSaved = false;
		endMessage = "";

		if (collisionManager != null) {
			collisionManager.resetCollisionCount();
			collisionManager.clearCollisions();
		}

		if (entities == null || entities.isEmpty())
			return;

		Entity player = entities.get(0);
		if (player != null && player.getKind() == EntityKind.PLAYER) {
			player.setMaxHealth(100);
			player.setHealth(100);
			player.setActive(true);
			player.activateImmunity(2.0f);
		}

		float playableMaxY = getPlayableMaxY();
		for (int i = 0; i < entities.size(); i++) {
			Entity e = entities.get(i);
			if (e == null)
				continue;

			if (i == 0) {
				Vector2 sp = startPositions.get(i);
				Vector2 sv = startVelocities.get(i);
				e.setX(sp.x);
				e.setY(Math.min(sp.y, playableMaxY));
				e.setVx(sv.x);
				e.setVy(sv.y);
			} else {
				float rx = rng.nextFloat() * Math.max(1f, Gdx.graphics.getWidth() - e.getWidth());
				float ry = rng.nextFloat() * Math.max(1f, playableMaxY - e.getHeight());
				e.setX(rx);
				e.setY(ry);
			}

			if (e.getKind() == EntityKind.PLAYER) {
				clampEntityToPlayableArea(e);
			}
		}

		System.out.println("RESET: total entities = " + entities.size());

		int smokers = 0, vapers = 0, kpods = 0, users = 0;

		for (Entity e : entities) {
			if (e == null)
				continue;

			EntityType type = e.getType();

			if (type == EntityType.SMOKER) {
				smokers++;
			} else if (type == EntityType.VAPER) {
				vapers++;
			} else if (type == EntityType.KPOD) {
				kpods++;
			} else if (type == EntityType.USER) {
				users++;
			}
		}
		System.out.println(
				"RESET COUNTS -> USER=" + users + ", SMOKER=" + smokers + ", VAPER=" + vapers + ", KPOD=" + kpods);

		applyDifficulty(currentDifficulty);
	}

	@Override
	public void show() {
		if (backgroundTexture == null)
			backgroundTexture = new Texture(Gdx.files.internal("gameplay_background.png"));
		if (hudRenderer == null) {
			hudRenderer = new HudRenderer(hudBatch, hudFont, hudLayout, backgroundBatch, backgroundTexture, HUD_MARGIN,
					HUD_SAFE_ZONE);
		}
		updateMovementPlayableBounds();
		if (Gdx.files.internal("SimulationSceneSong.mp3").exists()) {
			if (gameplayMusic == null) {
				gameplayMusic = Gdx.audio.newMusic(Gdx.files.internal("SimulationSceneSong.mp3"));
				gameplayMusic.setLooping(true);
				gameplayMusic.setVolume(AudioManager.getInstance().getMusicVolume());
			}
			if (!gameplayMusic.isPlaying())
				gameplayMusic.play();
		}
	}

	private void stopMusic() {
		if (gameplayMusic != null && gameplayMusic.isPlaying())
			gameplayMusic.stop();
	}

	@Override
	public void update(float dt) {
		if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
			if (gameplayMusic != null)
				gameplayMusic.pause();
			sceneManager.setScene("pause");
			return;
		}

		if (entities == null || entities.isEmpty())
			return;
		Entity player = entities.get(0);
		if (player == null || !player.isActive())
			return;

		for (Entity e : entities) {
			if (e != null) {
				e.updateImmunity(dt);
			}
		}

		timeElapsed += dt;

		if (progressionManager != null) {
			DifficultyLevel nextDifficulty = progressionManager.checkDifficultyProgression(currentDifficulty,
					timeElapsed, pendingReviveQuiz, pendingDifficulty);

			if (nextDifficulty != null) {
				pendingDifficulty = nextDifficulty;
				if (gameplayMusic != null)
					gameplayMusic.pause();
				sceneManager.setScene("quiz");
				return;
			}
		}

		if (inputController != null) {
			inputController.handleInput(player, dt, ioManager, movementManager);
		}

		if (movementManager != null)
			movementManager.updateVelocity(dt);

		spawnTimer += dt;
		if (spawnTimer >= spawnInterval) {
			enforceMinimumCounts();
			spawnTimer = 0f;
		}

		clampEntityToPlayableArea(player);
		if (progressionManager != null) {
			GameProgressionManager.ProgressionOutcome outcome = progressionManager.checkPlayerDeath(player,
					extraLifeUsed, pendingReviveQuiz);

			if (outcome != GameProgressionManager.ProgressionOutcome.NONE) {
				stopMusic();

				if (outcome == GameProgressionManager.ProgressionOutcome.REVIVE_QUIZ) {
					pendingReviveQuiz = true;
					sceneManager.setScene("quiz");
				} else if (outcome == GameProgressionManager.ProgressionOutcome.END_SCENE) {
					sceneManager.setScene("end");
				}
			}
		}
	}

	// Rendering

	@Override
	public void render(ShapeRenderer sr) {
		renderWorld(sr);
		renderEntities(sr, Gdx.graphics.getDeltaTime());
		renderHudOverlay(sr);
	}

	private void renderWorld(ShapeRenderer sr) {
		Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		if (backgroundTexture != null) {
			backgroundBatch.begin();
			backgroundBatch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
			backgroundBatch.end();
		}
	}

	/** Renders all chibi characters and particle effects. */
	private void renderEntities(ShapeRenderer sr, float dt) {
		if (particleRenderer != null) {
			particleRenderer.update(dt);
			particleRenderer.emit(dt, entities);
			particleRenderer.render(sr);
		}

		if (characterRenderer != null) {
			characterRenderer.renderAll(sr, entities);
		}
	}

	private void renderHudOverlay(ShapeRenderer sr) {
		if (hudRenderer == null)
			return;
		hudRenderer.render(sr, entities, timeElapsed, currentDifficulty);
	}

	// Difficulty

	private void applyDifficulty(DifficultyLevel d) {
	    if (d == null || movementManager == null) return;
	    DifficultyConfig cfg = DifficultyConfig.forLevel(d);
	    setActiveCountForType(EntityType.SMOKER, cfg.smokers);
	    setActiveCountForType(EntityType.VAPER,  cfg.vapers);
	    setActiveCountForType(EntityType.KPOD,   cfg.kpods);
	}

	private void setActiveCountForType(EntityType type, int targetCount) {
	    int count = 0;

	    for (Entity e : entities) {
	        if (e == null) continue;

	        if (e.getType() != type) continue;

	        if (count < targetCount) {
	            e.setActive(true);
	            count++;
	        } else {
	            e.setActive(false);
	        }
	    }
	}

	// Spawn Control

	private int countActive(EntityType type) {
		int count = 0;

		for (Entity e : entities) {
			if (e != null && e.isActive() && e.getType() == type) {
				count++;
			}
		}

		return count;
	}

	private void ensureCount(EntityType type, int target) {
		int current = countActive(type);

		while (current < target) {
			Entity e = spawn(type);
			if (e == null)
				break;

			entities.add(e);
			current++; // IMPORTANT

		}
	}

	private void enforceMinimumCounts() {
		if (currentDifficulty == null) return;
		DifficultyConfig cfg = DifficultyConfig.forLevel(currentDifficulty);
		ensureCount(EntityType.SMOKER, cfg.smokers);
		ensureCount(EntityType.VAPER,  cfg.vapers);
	}

	// Clamping

	private void clampEntityToPlayableArea(Entity e) {
		if (e == null || e.getKind() != EntityKind.PLAYER)
			return;
		float maxX = Math.max(0f, Gdx.graphics.getWidth() - e.getWidth());
		float maxY = getPlayableMaxY(e);
		if (e.getX() < 0f) {
			e.setX(0f);
			if (e.getVx() < 0f)
				e.setVx(Math.abs(e.getVx()));
		} else if (e.getX() > maxX) {
			e.setX(maxX);
			if (e.getVx() > 0f)
				e.setVx(-Math.abs(e.getVx()));
		}
		if (e.getY() < 0f) {
			e.setY(0f);
			if (e.getVy() < 0f)
				e.setVy(Math.abs(e.getVy()));
		} else if (e.getY() > maxY) {
			e.setY(maxY);
			if (e.getVy() > 0f)
				e.setVy(-Math.abs(e.getVy()));
		}
	}

	private float getPlayableMaxY(Entity e) {
		return Math.max(0f, Gdx.graphics.getHeight() - HUD_SAFE_ZONE - getVisualTopPadding(e) - HUD_BOTTOM_MARGIN);
	}

	private float getPlayableMaxY() {
		return Math.max(0f, Gdx.graphics.getHeight() - HUD_SAFE_ZONE - getVisualTopPadding(null) - HUD_BOTTOM_MARGIN);
	}

	private float getVisualTopPadding(Entity e) {
		return (e != null && e.getCollisionProfile() == CollisionProfile.PLAYER_BOX) ? 120f : 145f;
	}

	private void updateMovementPlayableBounds() {
		if (movementManager != null) {
			int h = Math.max(100,
					(int) (Gdx.graphics.getHeight() - HUD_SAFE_ZONE - getVisualTopPadding(null) - HUD_BOTTOM_MARGIN));
			movementManager.setScreenBounds(Gdx.graphics.getWidth(), h);
		}
	}

	// Public accessors

	public boolean isReviveQuizPending() {
		return pendingReviveQuiz;
	}

	public boolean revivePlayerToFullHealthOnce() {
		if (extraLifeUsed || entities == null || entities.isEmpty())
			return false;
		Entity p = entities.get(0);
		if (p == null)
			return false;
		p.setHealth((int) p.getMaxHealth());
		p.setActive(true);
		p.activateImmunity(2.0f);
		clampEntityToPlayableArea(p);
		pendingReviveQuiz = false;
		extraLifeUsed = true;
		endMessage = "Second chance used.";
		if (gameplayMusic != null && !gameplayMusic.isPlaying())
			gameplayMusic.play();
		return true;
	}

	public void failPendingQuiz(String message) {
		pendingReviveQuiz = false;
		pendingDifficulty = null;
		endMessage = message == null ? "Wrong answer. Run ended." : message;
	}

	public void completePendingDifficultyQuiz() {
		if (pendingDifficulty == null)
			return;
		currentDifficulty = pendingDifficulty;
		pendingDifficulty = null;
		applyDifficulty(currentDifficulty);
		if (gameplayMusic != null && !gameplayMusic.isPlaying())
			gameplayMusic.play();
	}

	public String getPendingDifficultyLabel() {
		return pendingDifficulty == null ? "" : pendingDifficulty.getLabel();
	}

	public DifficultyLevel getCurrentDifficulty() {
		return currentDifficulty;
	}

	public String getCurrentDifficultyLabel() {
		return currentDifficulty.getLabel();
	}

	public String getKillerType() {
		return killerType;
	}

	public void setKillerType(String killerType) {
		this.killerType = killerType == null ? "UNKNOWN" : killerType;
	}

	public float getTimeElapsed() {
		return timeElapsed;
	}

	public int getPlayerHealth() {
		return (entities == null || entities.isEmpty()) ? 0 : (int) entities.get(0).getHealth();
	}

	public boolean isScoreSaved() {
		return scoreSaved;
	}

	public void markScoreSaved() {
		scoreSaved = true;
	}

	public String getEndMessage() {
		return endMessage;
	}

	public void setEndMessage(String m) {
		endMessage = m == null ? "" : m;
	}

	public void hide() {
		stopMusic();
	}

	@Override
	public void dispose() {
		if (hudBatch != null)
			hudBatch.dispose();
		if (backgroundBatch != null)
			backgroundBatch.dispose();
		if (hudFont != null)
			hudFont.dispose();
		if (backgroundTexture != null)
			backgroundTexture.dispose();
		if (gameplayMusic != null)
			gameplayMusic.dispose();
	}
}