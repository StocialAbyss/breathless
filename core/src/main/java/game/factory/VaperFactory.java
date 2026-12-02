package game.factory;

import java.util.Random;

import engine.collision.BoundaryPolicy;
import engine.collision.CollisionProfile;
import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.entity.EntityType;
import engine.entity.factory.EntityFactory;
import engine.movement.MovementManager;
import engine.movement.MovementType;

public class VaperFactory implements EntityFactory<Entity> {

    private final MovementManager movementManager;
    private final float entitySize;
    private final Random rng = new Random();

    public VaperFactory(MovementManager movementManager, float entitySize) {
        this.movementManager = movementManager;
        this.entitySize = entitySize;
    }

    @Override
    public Entity create() {
        Entity v = new Entity(-100, -100, entitySize, entitySize);

        v.setType(EntityType.VAPER);
        v.setKind(EntityKind.ENEMY);
        v.setCollisionProfile(CollisionProfile.TALL_BOX);
        v.setBoundaryPolicy(BoundaryPolicy.WRAP);
        v.setMovementBehavior(MovementType.SINUSOIDAL);
        v.setFriction(1.0f);
        v.setMaxSpeed(100f);

        // Sinusoidal phase stored in MovementStateComponent
        v.getMovementState().setPhase(rng.nextFloat() * (float) Math.PI * 2f);

        movementManager.spawnFromRandomEdge(v, 65f + rng.nextFloat() * 30f);

        // Seed saved velocity so the wobble reference direction is correct from frame 1
        v.getMovementState().setSavedVx(v.getVx());
        v.getMovementState().setSavedVy(v.getVy());

        return v;
    }
}
