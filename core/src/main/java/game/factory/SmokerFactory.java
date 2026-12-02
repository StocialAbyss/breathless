package game.factory;

import java.util.Random;

import engine.collision.BoundaryPolicy;
import engine.collision.CollisionProfile;
import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.entity.EntityType; // ✅ NEW
import engine.entity.factory.EntityFactory;
import engine.movement.MovementManager;
import engine.movement.MovementType;

public class SmokerFactory implements EntityFactory<Entity> {

    private final MovementManager movementManager;
    private final float entitySize;
    private final Random rng = new Random();

    public SmokerFactory(MovementManager movementManager, float entitySize) {
        this.movementManager = movementManager;
        this.entitySize = entitySize;
    }

    @Override
    public Entity create() {
        Entity s = new Entity(-100, -100, entitySize, entitySize);

        s.setType(EntityType.SMOKER);

        s.setKind(EntityKind.ENEMY);
        s.setCollisionProfile(CollisionProfile.TALL_BOX);
        s.setBoundaryPolicy(BoundaryPolicy.WRAP);
        s.setMovementBehavior(MovementType.STRAIGHT_LINE);
        s.setFriction(1.0f);
        s.setMaxSpeed(160f);

        movementManager.spawnFromRandomEdge(s, 100f + rng.nextFloat() * 60f);

        return s;
    }
}