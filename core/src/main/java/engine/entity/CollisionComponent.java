package engine.entity;

import com.badlogic.gdx.math.Rectangle;

public class CollisionComponent {
    private float width;
    private float height;

    public CollisionComponent(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public Rectangle getBounds(float x, float y) {
        return new Rectangle(x, y, width, height);
    }
}