package engine.collision;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import engine.entity.Entity;

public class CollisionDetector {

    private final List<CollisionPair> activeCollisions = new ArrayList<>();
    private float detectionThreshold = 0f;

    private final Set<Long> previousPairs = new HashSet<>();
    private final Set<Long> currentPairs  = new HashSet<>();

    private long pairKey(Entity a, Entity b) {
        int ha = System.identityHashCode(a);
        int hb = System.identityHashCode(b);
        int min = Math.min(ha, hb);
        int max = Math.max(ha, hb);
        return (((long) min) << 32) ^ (long) max;
    }

    public boolean isNewCollision(Entity a, Entity b) {
        return !previousPairs.contains(pairKey(a, b));
    }

    public List<CollisionPair> checkAllCollisions(List<Entity> entities) {
        activeCollisions.clear();
        currentPairs.clear();

        if (entities == null) return new ArrayList<>(activeCollisions);

        for (int i = 0; i < entities.size(); i++) {
            Entity a = entities.get(i);
            if (a == null || !a.isActive()) continue;

            for (int j = i + 1; j < entities.size(); j++) {
                Entity b = entities.get(j);
                if (b == null || !b.isActive()) continue;

                if (detectCollision(a, b)) {
                    activeCollisions.add(new CollisionPair(a, b));
                    currentPairs.add(pairKey(a, b));
                }
            }
        }

        previousPairs.clear();
        previousPairs.addAll(currentPairs);

        return new ArrayList<>(activeCollisions);
    }

    public boolean detectCollision(Entity a, Entity b) {
        if (a == null || b == null || !a.isActive() || !b.isActive()) return false;
        return visualAabb(a, b);
    }

    // Visual AABB

    private boolean visualAabb(Entity a, Entity b) {
        return visualLeft(a)   < (visualRight(b)  - detectionThreshold)
            && visualRight(a)  > (visualLeft(b)   + detectionThreshold)
            && visualBottom(a) < (visualTop(b)    - detectionThreshold)
            && visualTop(a)    > (visualBottom(b) + detectionThreshold);
    }

    private float visualLeft(Entity e)   { return e.getX()  - visualSidePad(e); }
    private float visualRight(Entity e)  { return e.getX()  + e.getWidth() + visualSidePad(e); }
    private float visualBottom(Entity e) { return e.getY(); }
    private float visualTop(Entity e)    { return e.getY()  + visualHeightFromOrigin(e); }

    private float visualSidePad(Entity e) {
        if (e == null) return 10f;
        switch (e.getCollisionProfile()) {
            case PLAYER_BOX: return 8f;
            case TALL_BOX:   return 10f;
            default:         return 10f;
        }
    }

    private float visualHeightFromOrigin(Entity e) {
        if (e == null) return 145f;
        switch (e.getCollisionProfile()) {
            case PLAYER_BOX: return 120f;
            case TALL_BOX:   return 145f;
            default:         return e.getHeight();
        }
    }

    // Bounds helpers

    public boolean isOutOfBounds(Entity e, float xMin, float xMax, float yMin, float yMax) {
        return visualLeft(e) < xMin || visualRight(e) > xMax
            || visualBottom(e) < yMin || visualTop(e) > yMax;
    }

    public void clampToBounds(Entity e, float xMin, float xMax, float yMin, float yMax) {
        float leftPad  = visualSidePad(e);
        float rightPad = e.getWidth() + visualSidePad(e);
        float topPad   = visualHeightFromOrigin(e);

        e.setX(Math.max(xMin + leftPad, Math.min(e.getX(), xMax - rightPad)));
        e.setY(Math.max(yMin,           Math.min(e.getY(), yMax - topPad)));
    }

    public void clearCollisions() {
        activeCollisions.clear();
        previousPairs.clear();
        currentPairs.clear();
    }

    public void setDetectionThreshold(float t) {
        this.detectionThreshold = Math.max(0f, t);
    }
}
