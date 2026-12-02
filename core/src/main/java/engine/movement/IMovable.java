package engine.movement;

import engine.entity.Entity;

public interface IMovable {
    boolean isMoving(Entity e);

    void moveLeft(Entity e, float dt);
    void moveRight(Entity e, float dt);
    void moveUp(Entity e, float dt);
    void moveDown(Entity e, float dt);
}
