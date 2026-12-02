package engine.collision;

import java.util.List;

import engine.entity.Entity;

public class CollisionManager {

    private float xMin;
    private float xMax;
    private float yMin;
    private float yMax;

    private final CollisionDetector detector;
    private final CollisionResolver resolver;

    public CollisionManager(CollisionDetector detector, CollisionResolver resolver) {
        if (detector == null || resolver == null) {
            throw new IllegalArgumentException("Detector and Resolver cannot be null");
        }
        this.detector = detector;
        this.resolver = resolver;
    }

    public void setBounds(float xMin, float xMax, float yMin, float yMax) {
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
    }

    public void checkCollisions(List<Entity> entities) {
        if (entities == null || entities.isEmpty()) return;

        resolver.beginFrame();

        List<CollisionPair> pairs = detector.checkAllCollisions(entities);
        for (CollisionPair p : pairs) {
            resolver.resolve(p);
        }

        for (Entity e : entities) {
            if (e == null || !e.isActive()) continue;

            if (e.getBoundaryPolicy() == BoundaryPolicy.IGNORE ||
                e.getBoundaryPolicy() == BoundaryPolicy.NONE) continue;

            if (detector.isOutOfBounds(e, xMin, xMax, yMin, yMax)) {
                resolver.resolveOutOfBounds(e, xMin, xMax, yMin, yMax, detector);
            }
        }

        resolver.endFrame();
    }

    public void preventOffScreen(Entity entity) {
        if (entity == null || !entity.isActive()) return;

        if (detector.isOutOfBounds(entity, xMin, xMax, yMin, yMax)) {
            resolver.resolveOutOfBounds(entity, xMin, xMax, yMin, yMax, detector);
        }
    }

    public void clearCollisions() {
        detector.clearCollisions();
        resolver.clearResolved();
    }

    public int getCollisionCount() {
        return resolver.getCollisionCount();
    }

    public void resetCollisionCount() {
        resolver.resetCollisionCount();
    }
}