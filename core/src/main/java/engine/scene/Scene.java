package engine.scene;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public abstract class Scene {
    public abstract void show();
    public abstract void update(float dt);
    public abstract void render(ShapeRenderer sr);
    public abstract void dispose();
    public void hide() {}
}
