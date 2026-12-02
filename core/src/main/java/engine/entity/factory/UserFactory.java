package engine.entity.factory;

import engine.collision.BoundaryPolicy;
import engine.collision.CollisionProfile;
import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.entity.EntityType; // ✅ ADD THIS
import engine.movement.MovementType;

public class UserFactory implements EntityFactory<Entity> {

    private final float x;
    private final float y;
    private final float entitySize;

    public UserFactory(float x, float y, float entitySize) {
        this.x = x;
        this.y = y;
        this.entitySize = entitySize;
    }

    @Override
    public Entity create() {
        Entity user = new Entity(x, y, entitySize, entitySize);

        user.setType(EntityType.USER);

        user.setKind(EntityKind.PLAYER);
        user.setCollisionProfile(CollisionProfile.PLAYER_BOX);
        user.setBoundaryPolicy(BoundaryPolicy.BOUNCE);
        user.setMovementBehavior(MovementType.KEYBOARD_CONTROLLED);
        user.setMaxSpeed(380f);
        user.setFriction(0.88f);
        user.setMaxHealth(100);
        user.setHealth(100);

        return user;
    }
}