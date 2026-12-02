package engine.collision;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

import engine.audio.AudioManager;
import engine.entity.Entity;
import engine.entity.EntityKind;

public class CollisionResolver {

    private int collisionCount = 0;

    private final Set<Long> previousFramePairs = new HashSet<>();
    private final Set<Long> currentFramePairs  = new HashSet<>();

    private CollisionListener collisionListener = null;

    private Sound hitSound;

    public CollisionResolver() {
        try {
            hitSound = Gdx.audio.newSound(Gdx.files.internal("hit_sound.mp3"));
        } catch (Exception e) {
            System.err.println("Failed to load hit_sound.mp3: " + e.getMessage());
            hitSound = null;
        }
    }

    public void setCollisionListener(CollisionListener listener) {
        this.collisionListener = listener;
    }

    // Frame lifecycle

    public void beginFrame() {
        currentFramePairs.clear();
    }

    public void endFrame() {
        previousFramePairs.clear();
        previousFramePairs.addAll(currentFramePairs);
    }

    // Collision resolution

    public void resolve(CollisionPair pair) {
        if (pair == null || pair.getA() == null || pair.getB() == null) return;

        long    key   = pairKey(pair.getA(), pair.getB());
        boolean isNew = !previousFramePairs.contains(key);
        currentFramePairs.add(key);

        if (isNew && isPlayerCollision(pair.getA(), pair.getB())) {
            collisionCount++;

            Entity player = getPlayerIfInvolved(pair.getA(), pair.getB());
            Entity other  = getOtherIfPlayerInvolved(pair.getA(), pair.getB());

            if (player != null && player.isActive() && other != null) {
                if (collisionListener != null) {
                    collisionListener.onPlayerCollision(player, other);
                }
                playHitSound(player);
                respawnEntityRandom(other);

                System.out.println("Collision detected with: " +
                    (other.getType() == null ? "UNKNOWN" : other.getType()));
            }
        }
    }

    public void resolveOutOfBounds(Entity entity,
                                   float xMin, float xMax,
                                   float yMin, float yMax,
                                   CollisionDetector detector) {
        if (entity == null) return;

        BoundaryPolicy policy = entity.getBoundaryPolicy();
        
        if (policy == BoundaryPolicy.WRAP) {

            if (entity.getX() < xMin) {
                entity.setX(xMax - entity.getWidth());
            } else if ((entity.getX() + entity.getWidth()) > xMax) {
                entity.setX(xMin);
            }

            if (entity.getY() < yMin) {
                entity.setY(yMax - entity.getHeight());
            } else if ((entity.getY() + entity.getHeight()) > yMax) {
                entity.setY(yMin);
            }

            return;
        }

        if (policy == BoundaryPolicy.CLAMP) {
            detector.clampToBounds(entity, xMin, xMax, yMin, yMax);
            return;
        }
        
        if (policy == BoundaryPolicy.WRAP) {

            if (entity.getX() < xMin) {
                entity.setX(xMax - entity.getWidth());
            } else if ((entity.getX() + entity.getWidth()) > xMax) {
                entity.setX(xMin);
            }

            if (entity.getY() < yMin) {
                entity.setY(yMax - entity.getHeight());
            } else if ((entity.getY() + entity.getHeight()) > yMax) {
                entity.setY(yMin);
            }

            return;
        }

        if (policy == BoundaryPolicy.BOUNCE) {
            boolean hitLeft   = entity.getX() < xMin;
            boolean hitRight  = (entity.getX() + entity.getWidth()) > xMax;
            boolean hitBottom = entity.getY() < yMin;
            boolean hitTop    = (entity.getY() + entity.getHeight()) > yMax;

            detector.clampToBounds(entity, xMin, xMax, yMin, yMax);

            if (hitLeft)   entity.setVx( Math.abs(entity.getVx()));
            if (hitRight)  entity.setVx(-Math.abs(entity.getVx()));
            if (hitBottom) entity.setVy( Math.abs(entity.getVy()));
            if (hitTop)    entity.setVy(-Math.abs(entity.getVy()));
            return;
        }

        if (policy == BoundaryPolicy.DESTROY) {
            entity.setActive(false);
        }

    }

    // Accessors

    public int  getCollisionCount() { return collisionCount; }

    public void resetCollisionCount() {
        collisionCount = 0;
        previousFramePairs.clear();
        currentFramePairs.clear();
    }

    public void clearResolved() {
    }

    public void dispose() {
        if (hitSound != null) { hitSound.dispose(); hitSound = null; }
    }

    // Private helpers

    private boolean isPlayerCollision(Entity a, Entity b) {
        return isPlayer(a) || isPlayer(b);
    }

    private Entity getPlayerIfInvolved(Entity a, Entity b) {
        if (isPlayer(a)) return a;
        if (isPlayer(b)) return b;
        return null;
    }

    private Entity getOtherIfPlayerInvolved(Entity a, Entity b) {
        if (isPlayer(a) && !isPlayer(b)) return b;
        if (isPlayer(b) && !isPlayer(a)) return a;
        return null;
    }

    private boolean isPlayer(Entity e) {
        return e != null && e.getKind() == EntityKind.PLAYER;
    }

    private long pairKey(Entity a, Entity b) {
        int ha = System.identityHashCode(a);
        int hb = System.identityHashCode(b);
        int min = Math.min(ha, hb), max = Math.max(ha, hb);
        return (((long) min) << 32) ^ (long) max;
    }

    private void respawnEntityRandom(Entity entity) {
        if (entity == null) return;
        float x     = (float) (Math.random() * (Gdx.graphics.getWidth()  - entity.getWidth()));
        float y     = (float) (Math.random() * (Gdx.graphics.getHeight() - entity.getHeight()));
        float angle = (float) (Math.random() * Math.PI * 2);
        float speed = 50f + (float) (Math.random() * 100f);
        entity.setX(x);
        entity.setY(y);
        entity.setVx((float) Math.cos(angle) * speed);
        entity.setVy((float) Math.sin(angle) * speed);
        entity.setActive(true);
    }

    private void playHitSound(Entity player) {
        if (player != null && player.isImmune()) return;
        if (hitSound != null) {
            hitSound.play(AudioManager.getInstance().getSfxVolume());
        }
    }
}
