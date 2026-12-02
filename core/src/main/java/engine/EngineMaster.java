package engine;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;
import java.util.List;

import engine.audio.AudioManager;
import engine.collision.CollisionDetector;
import engine.collision.CollisionManager;
import engine.collision.CollisionResolver;
import engine.entity.Entity;
import engine.entity.factory.UserFactory;
import engine.io.ConsoleOutput;
import engine.io.IOManager;
import engine.io.InputAction;
import engine.movement.MovementManager;
import engine.scene.*;

public class EngineMaster extends ApplicationAdapter {

    private CollisionManager  collisionManager;
    private CollisionDetector collisionDetector;
    private CollisionResolver collisionResolver;
    private MovementManager   movementManager;
    private SceneManager      sceneManager;
    private IOManager         ioManager;

    private List<Entity>  entities;
    private ShapeRenderer sr;

    private static final float ENTITY_SZ = 45f;

    @Override
    public void create() {
        ioManager = new IOManager(new ConsoleOutput());
        ioManager.bindKey(InputAction.MOVE_LEFT,  Input.Keys.LEFT);
        ioManager.bindKey(InputAction.MOVE_RIGHT, Input.Keys.RIGHT);
        ioManager.bindKey(InputAction.MOVE_UP,    Input.Keys.UP);
        ioManager.bindKey(InputAction.MOVE_DOWN,  Input.Keys.DOWN);
        ioManager.bindKey(InputAction.THRUST,     Input.Keys.SPACE);
        ioManager.bindMouse(InputAction.MOUSE_STEER, Input.Buttons.LEFT);

        collisionDetector = new CollisionDetector();
        collisionResolver = new CollisionResolver();
        collisionManager  = new CollisionManager(collisionDetector, collisionResolver);
        collisionManager.setBounds(0, Gdx.graphics.getWidth(), 0, Gdx.graphics.getHeight());

        sr       = new ShapeRenderer();
        entities = new ArrayList<>();

        movementManager = new MovementManager(entities);
        movementManager.setScreenBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        UserFactory userFactory = new UserFactory(100, 100, ENTITY_SZ);
        entities.add(userFactory.create());

        // Load persisted audio settings 
        AudioManager.getInstance().load();

        // Build scene graph
        sceneManager = new SceneManager();

        SimulationScene simScene = new SimulationScene(
            entities, movementManager, collisionManager, ioManager, sceneManager);

        // Wire game layer back into engine layer 
        collisionResolver.setCollisionListener(simScene);

        simScene.initialiseNPCs(ENTITY_SZ);

        sceneManager.registerScene("info",        new InfoScene(sceneManager));
        sceneManager.registerScene("intro",       new IntroScene(sceneManager));
        sceneManager.registerScene("menu",        new MenuScene(ioManager, sceneManager, simScene));
        sceneManager.registerScene("username",    new UsernameScene(sceneManager, simScene));
        sceneManager.registerScene("sim",         simScene);
        sceneManager.registerScene("quiz",        new QuizScene(sceneManager, simScene));
        sceneManager.registerScene("end",         new EndScene(sceneManager, simScene));
        sceneManager.registerScene("leaderboard", new LeaderboardScene(sceneManager));
        sceneManager.registerScene("settings",    new SettingsScene(ioManager, sceneManager));
        sceneManager.registerScene("keybind",     new KeybindScene(ioManager, sceneManager));
        sceneManager.registerScene("pause",       new PauseScene(sceneManager, simScene));

        sceneManager.setScene("info");
    }

    @Override
    public void render() {
        float dt   = Gdx.graphics.getDeltaTime();
        boolean dark = sceneManager.isDarkTheme();

        Gdx.gl.glClearColor(dark ? 0f : 0.12f, dark ? 0f : 0.12f, dark ? 0f : 0.14f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (sceneManager.isGridEnabled()) {
            drawGrid();
        }

        sceneManager.update(dt);

     // run collision checks every frame
     if (collisionManager != null) {
         collisionManager.checkCollisions(entities);
     }

     Scene active = sceneManager.getActiveScene();
     if (active != null) active.render(sr);
    }

    private void drawGrid() {
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.25f, 0.25f, 0.25f, 1f);
        for (int i = 0; i <= Gdx.graphics.getWidth();  i += 50)
            sr.line(i, 0, i, Gdx.graphics.getHeight());
        for (int i = 0; i <= Gdx.graphics.getHeight(); i += 50)
            sr.line(0, i, Gdx.graphics.getWidth(), i);
        sr.end();
    }

    @Override
    public void dispose() {
        if (collisionResolver != null) collisionResolver.dispose();
        if (sr                != null) sr.dispose();
    }
}
