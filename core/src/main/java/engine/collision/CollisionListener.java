package engine.collision;

import engine.entity.Entity;

public interface CollisionListener {
    void onPlayerCollision(Entity player, Entity other);
}