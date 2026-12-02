package engine.movement;

import java.util.List;
import engine.collision.BoundaryPolicy;
import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.entity.MovementStateComponent;
import engine.entity.PatrolComponent;

/**
 * Handles ALL movement. Entities do not move themselves.
 *
 * Boundary bounce for BOUNCE-policy entities is handled here, atomically
 * with the position update, so there is no one-frame lag between movement
 * and collision response that causes corner-sticking.
 */
public class MovementManager implements IMovable {

    private List<Entity> entities;
    private int   inputType;
    private float moveSpeed = 220f;

    private int screenWidth  = 800;
    private int screenHeight = 600;

    private static final float PAUSE_A_MIN = 1.8f;
    private static final float PAUSE_A_MAX = 1.5f;
    private static final float PAUSE_B_MIN = 1.5f;
    private static final float PAUSE_B_MAX = 1.2f;

    private static final float PATROL_ARRIVE_DIST = 10f;
    private static final float EXIT_MARGIN        = 80f;

    private final java.util.Random random = new java.util.Random();

    public MovementManager(List<Entity> entities) {
        this.entities = entities;
    }

    public void setEntities(List<Entity> entities)  { this.entities = entities; }
    public void setInputType(int inputType)          { this.inputType = inputType; }
    public int  getInputType()                       { return inputType; }
    public void setMoveSpeed(float moveSpeed)        { this.moveSpeed = moveSpeed; }
    public float getMoveSpeed()                      { return moveSpeed; }

    public void setScreenBounds(int width, int height) {
        this.screenWidth  = width;
        this.screenHeight = height;
    }

    // ── IMovable ─────────────────────────────────────────────────────────────

    @Override
    public boolean isMoving(Entity e) {
        if (e == null) return false;
        return e.getVx() != 0f || e.getVy() != 0f;
    }

    @Override public void moveLeft (Entity e, float dt) { move(e, -moveSpeed * dt, 0); }
    @Override public void moveRight(Entity e, float dt) { move(e,  moveSpeed * dt, 0); }
    @Override public void moveUp   (Entity e, float dt) { move(e, 0,  moveSpeed * dt); }
    @Override public void moveDown (Entity e, float dt) { move(e, 0, -moveSpeed * dt); }

    private void move(Entity e, float dx, float dy) {
        if (e == null || !e.isActive()) return;
        e.setX(e.getX() + dx);
        e.setY(e.getY() + dy);
    }

    // ── Main update loop ─────────────────────────────────────────────────────

    public void updateVelocity(float dt) {
        if (entities == null) return;
        for (Entity e : entities) {
            if (e == null || !e.isActive()) continue;

            // Skip player — handled by PlayerInputController + SimulationScene clamping
            if (e.getKind() == EntityKind.PLAYER) continue;

            applyMovementByType(e, dt);
            e.setVx(e.getVx() * e.getFriction());
            e.setVy(e.getVy() * e.getFriction());
            e.setX(e.getX() + e.getVx() * dt);
            e.setY(e.getY() + e.getVy() * dt);

            // Bounce is handled here atomically with the position update.
            // Doing it in CollisionResolver (one frame later) causes corner sticking
            // because velocity is re-applied before the resolver fires.
            if (e.getBoundaryPolicy() == BoundaryPolicy.BOUNCE) {
                applyBounce(e);
            }
        }
    }

    /**
     * Clamps the entity back inside the screen and reflects the velocity component
     * that was pointing into the wall, always using Math.abs so the direction is
     * guaranteed correct even after multiple frames of overlap.
     */
    private void applyBounce(Entity e) {
        float left   = 0f;
        float right  = screenWidth  - e.getWidth();
        float bottom = 0f;
        float top    = screenHeight - e.getHeight();

        if (e.getX() < left) {
            e.setX(left);
            e.setVx(Math.abs(e.getVx()));   // always push right
        } else if (e.getX() > right) {
            e.setX(right);
            e.setVx(-Math.abs(e.getVx()));  // always push left
        }

        if (e.getY() < bottom) {
            e.setY(bottom);
            e.setVy(Math.abs(e.getVy()));   // always push up
        } else if (e.getY() > top) {
            e.setY(top);
            e.setVy(-Math.abs(e.getVy()));  // always push down
        }
    }

    // ── Per-type dispatch ────────────────────────────────────────────────────

    private void applyMovementByType(Entity e, float dt) {
        switch (e.getMovementBehavior()) {
            case STRAIGHT_LINE: applyStraightLine(e, dt); break;
            case SINUSOIDAL:    applySinusoidal(e, dt);   break;
            case PATROL:        applyPatrol(e, dt);       break;
            case RANDOM_WALK:   applyRandomWalk(e, dt);   break;
            case LINEAR:
            default: break;
        }
    }

    // ── STRAIGHT_LINE ────────────────────────────────────────────────────────

    private void applyStraightLine(Entity e, float dt) {
        MovementStateComponent ms = e.getMovementState();

        if (ms.isPaused()) {
            ms.setPauseTimer(ms.getPauseTimer() - dt);
            e.setVx(0f); e.setVy(0f);
            if (ms.getPauseTimer() <= 0f) {
                ms.setPaused(false);
                e.setVx(ms.getSavedVx());
                e.setVy(ms.getSavedVy());
            }
            return;
        }

        boolean onScreen = e.getX() > 80 && e.getX() < screenWidth  - 80
                        && e.getY() > 80 && e.getY() < screenHeight - 80;
        if (onScreen && !ms.isHasPaused() && random.nextFloat() < 0.008f) {
            ms.setHasPaused(true);
            ms.setPaused(true);
            ms.setPauseTimer(PAUSE_A_MIN + random.nextFloat() * PAUSE_A_MAX);
            ms.setSavedVx(e.getVx()); ms.setSavedVy(e.getVy());
            e.setVx(0f); e.setVy(0f);
        }

        // Only respawn off-screen for entities explicitly set to IGNORE boundaries
        if (isOffScreen(e) && e.getBoundaryPolicy() == BoundaryPolicy.IGNORE) {
            spawnFromRandomEdge(e, 100f + random.nextFloat() * 60f);
            ms.setHasPaused(false); ms.setPaused(false); ms.setPauseTimer(0f);
        }
    }

    // ── SINUSOIDAL ───────────────────────────────────────────────────────────

    private void applySinusoidal(Entity e, float dt) {
        MovementStateComponent ms = e.getMovementState();

        if (ms.isPaused()) {
            ms.setPauseTimer(ms.getPauseTimer() - dt);
            e.setVx(0f); e.setVy(0f);
            if (ms.getPauseTimer() <= 0f) {
                ms.setPaused(false);
                e.setVx(ms.getSavedVx());
                e.setVy(ms.getSavedVy());
            }
            return;
        }

        float time  = System.currentTimeMillis() / 900f + ms.getPhase();
        float amp   = 55f;
        float refVx = ms.getSavedVx() != 0 || ms.getSavedVy() != 0 ? ms.getSavedVx() : e.getVx();
        float refVy = ms.getSavedVx() != 0 || ms.getSavedVy() != 0 ? ms.getSavedVy() : e.getVy();
        float angle = (float) Math.atan2(refVy, refVx);

        e.setX(e.getX() + (float) Math.sin(time) * amp * (float) Math.cos(angle + Math.PI / 2) * dt);
        e.setY(e.getY() + (float) Math.sin(time) * amp * (float) Math.sin(angle + Math.PI / 2) * dt);

        boolean onScreen = e.getX() > 80 && e.getX() < screenWidth  - 80
                        && e.getY() > 80 && e.getY() < screenHeight - 80;
        if (onScreen && !ms.isHasPaused() && random.nextFloat() < 0.008f) {
            ms.setHasPaused(true);
            ms.setPaused(true);
            ms.setPauseTimer(PAUSE_B_MIN + random.nextFloat() * PAUSE_B_MAX);
            ms.setSavedVx(e.getVx()); ms.setSavedVy(e.getVy());
            e.setVx(0f); e.setVy(0f);
        }

        if (isOffScreen(e) && e.getBoundaryPolicy() == BoundaryPolicy.IGNORE) {
            float speed = 65f + random.nextFloat() * 30f;
            spawnFromRandomEdge(e, speed);
            ms.setSavedVx(e.getVx()); ms.setSavedVy(e.getVy());
            ms.setHasPaused(false); ms.setPaused(false); ms.setPauseTimer(0f);
        }
    }

    // ── PATROL ───────────────────────────────────────────────────────────────

    private void applyPatrol(Entity e, float dt) {
        PatrolComponent p = e.getPatrol();
        float tx = p.isGoingToPrimary() ? p.getTargetX() : p.getAltX();
        float ty = p.isGoingToPrimary() ? p.getTargetY() : p.getAltY();
        float dx = tx - e.getX(), dy = ty - e.getY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist < PATROL_ARRIVE_DIST) {
            p.setGoingToPrimary(!p.isGoingToPrimary());
            if (random.nextFloat() < 0.3f) randomisePatrolPoints(e);
        } else {
            float speed = e.getMaxSpeed();
            e.setVx((dx / dist) * speed);
            e.setVy((dy / dist) * speed);
        }
    }

    public void randomisePatrolPoints(Entity e) {
        float margin = 60f;
        PatrolComponent p = e.getPatrol();
        p.setTargetX(margin + random.nextFloat() * (screenWidth  - margin * 2));
        p.setTargetY(margin + random.nextFloat() * (screenHeight - margin * 2));
        p.setAltX(margin    + random.nextFloat() * (screenWidth  - margin * 2));
        p.setAltY(margin    + random.nextFloat() * (screenHeight - margin * 2));
    }

    // ── RANDOM_WALK ──────────────────────────────────────────────────────────

    private void applyRandomWalk(Entity e, float dt) {
        if (random.nextFloat() < 0.01f) {
            float angle = random.nextFloat() * (float) Math.PI * 2;
            float speed = 50 + random.nextFloat() * 100;
            e.setVx((float) Math.cos(angle) * speed);
            e.setVy((float) Math.sin(angle) * speed);
        }
    }

    // ── Shared utilities ──────────────────────────────────────────────────────

    public void spawnFromRandomEdge(Entity e, float speed) {
        float angle, x, y;
        switch (random.nextInt(4)) {
            case 0: x = random.nextFloat() * screenWidth;  y = -EXIT_MARGIN / 2f;
                    angle = (float)(Math.PI * 0.25 + random.nextFloat() * Math.PI * 0.5); break;
            case 1: x = random.nextFloat() * screenWidth;  y = screenHeight + EXIT_MARGIN / 2f;
                    angle = (float)(-Math.PI * 0.75 + random.nextFloat() * Math.PI * 0.5); break;
            case 2: x = -EXIT_MARGIN / 2f; y = random.nextFloat() * screenHeight;
                    angle = (float)(-Math.PI * 0.25 + random.nextFloat() * Math.PI * 0.5); break;
            default: x = screenWidth + EXIT_MARGIN / 2f; y = random.nextFloat() * screenHeight;
                    angle = (float)(Math.PI * 0.75 + random.nextFloat() * Math.PI * 0.5); break;
        }
        e.setX(x); e.setY(y);
        e.setVx((float) Math.cos(angle) * speed);
        e.setVy((float) Math.sin(angle) * speed);
    }

    private boolean isOffScreen(Entity e) {
        float cx = e.getX() + e.getWidth()  / 2f;
        float cy = e.getY() + e.getHeight() / 2f;
        return cx < -EXIT_MARGIN || cx > screenWidth  + EXIT_MARGIN
            || cy < -EXIT_MARGIN || cy > screenHeight + EXIT_MARGIN;
    }

    public void applyThrust(Entity e, float angle, float force, float dt) {
        if (e == null || !e.isActive()) return;
        float acceleration = force * dt;
        e.setVx(e.getVx() + (float) Math.cos(angle) * acceleration);
        e.setVy(e.getVy() + (float) Math.sin(angle) * acceleration);
        float currentSpeed = e.getSpeed();
        if (currentSpeed > e.getMaxSpeed()) {
            e.setVx(e.getVx() / currentSpeed * e.getMaxSpeed());
            e.setVy(e.getVy() / currentSpeed * e.getMaxSpeed());
        }
    }

    public void wrapEntities() {
        if (entities == null) return;
        for (Entity e : entities) {
            if (e == null || !e.isActive()) continue;
            if (e.getX() < 0)                 e.setX(screenWidth);
            else if (e.getX() > screenWidth)  e.setX(0);
            if (e.getY() < 0)                 e.setY(screenHeight);
            else if (e.getY() > screenHeight) e.setY(0);
        }
    }

    public void stopAllMovement() {
        if (entities == null) return;
        for (Entity e : entities) {
            if (e == null) continue;
            e.setVx(0); e.setVy(0);
        }
    }
}
