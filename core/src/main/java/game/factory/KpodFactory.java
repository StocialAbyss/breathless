package game.factory;

import engine.collision.BoundaryPolicy;
import engine.collision.CollisionProfile;
import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.entity.EntityType;
import engine.entity.factory.EntityFactory;
import engine.movement.MovementManager;
import engine.movement.MovementType;

public class KpodFactory implements EntityFactory<Entity> {

    private final MovementManager movementManager;
    private final float entitySize;
    private final float startX;
    private final float startY;

    public KpodFactory(MovementManager movementManager, float entitySize, float startX, float startY) {
        this.movementManager = movementManager;
        this.entitySize = entitySize;
        this.startX = startX;
        this.startY = startY;
    }

    @Override
    public Entity create() {
        Entity kpod = new Entity(startX, startY, entitySize, entitySize);

        kpod.setType(EntityType.KPOD);
        kpod.setKind(EntityKind.HAZARD);
        kpod.setCollisionProfile(CollisionProfile.TALL_BOX);
        kpod.setBoundaryPolicy(BoundaryPolicy.WRAP);
        kpod.setMovementBehavior(MovementType.PATROL);
        kpod.setFriction(1.0f);
        kpod.setMaxSpeed(155f);

        movementManager.randomisePatrolPoints(kpod);

        // Spawn at the first patrol waypoint (now stored in PatrolComponent)
        kpod.setX(kpod.getPatrol().getTargetX());
        kpod.setY(kpod.getPatrol().getTargetY());

        return kpod;
    }
}
