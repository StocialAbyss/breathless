package engine.collision;

import engine.entity.Entity;

public final class CollisionPair {
    private final Entity a;
    private final Entity b;

    public CollisionPair(Entity a, Entity b) {
        this.a = a;
        this.b = b;
    }

    public Entity getA() { return a; }
    public Entity getB() { return b; }
}
