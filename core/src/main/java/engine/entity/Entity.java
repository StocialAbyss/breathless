package engine.entity;

import java.util.concurrent.atomic.AtomicInteger;

import engine.collision.BoundaryPolicy;
import engine.collision.CollisionProfile;
import engine.movement.MovementType;

public class Entity {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    private final int id;

    // Components
    private final Transform              transform;
    private final CollisionComponent     collisionComponent;
    private final PatrolComponent        patrolComponent        = new PatrolComponent();
    private final MovementStateComponent movementStateComponent = new MovementStateComponent();

    private boolean active = true;

    // Classification
    private EntityType       type             = EntityType.UNKNOWN;
    private EntityKind       kind             = EntityKind.UNKNOWN;
    private CollisionProfile collisionProfile = CollisionProfile.DEFAULT_BOX;
    private BoundaryPolicy   boundaryPolicy   = BoundaryPolicy.IGNORE;

    // Physics settings
    private float        maxSpeed         = 200f;
    private float        friction         = 0.98f;
    private float        rotation         = 0f;
    private MovementType movementBehavior = MovementType.LINEAR;

    // Immunity
    private boolean immune        = false;
    private float   immunityTimer = 0f;

    // Health
    private int maxHealth = 100;
    private int health    = 100;

    // Constructor

    public Entity(float x, float y, float width, float height) {
        this.id                 = NEXT_ID.getAndIncrement();
        this.transform          = new Transform(x, y);
        this.collisionComponent = new CollisionComponent(width, height);
    }

    // Identity

    public int     getId()               { return id; }
    public boolean isActive()            { return active; }
    public void    setActive(boolean v)  { this.active = v; }

    // Transform (position + velocity)

    public float getX()        { return transform.getX(); }
    public float getY()        { return transform.getY(); }
    public void  setX(float x) { transform.setX(x); }
    public void  setY(float y) { transform.setY(y); }

    public float getVx()         { return transform.getVelocityX(); }
    public float getVy()         { return transform.getVelocityY(); }
    public void  setVx(float vx) { transform.setVelocityX(vx); }
    public void  setVy(float vy) { transform.setVelocityY(vy); }

    public void updatePosition() { transform.update(); }

    // Collision geometry

    public float getWidth()        { return collisionComponent.getWidth(); }
    public float getHeight()       { return collisionComponent.getHeight(); }
    public void  setWidth(float w) { collisionComponent.setWidth(w); }
    public void  setHeight(float h){ collisionComponent.setHeight(h); }

    public com.badlogic.gdx.math.Rectangle getBounds() {
        return collisionComponent.getBounds(getX(), getY());
    }

    // Classification

    public EntityType getType() { return type; }
    public void setType(EntityType type) {
        this.type = (type == null) ? EntityType.UNKNOWN : type;
    }

    public EntityKind getKind() { return kind; }
    public void setKind(EntityKind kind) {
        this.kind = (kind == null) ? EntityKind.UNKNOWN : kind;
    }

    // Physics settings

    public MovementType getMovementBehavior()       { return movementBehavior; }
    public void setMovementBehavior(MovementType m) { this.movementBehavior = m; }

    public float getMaxSpeed()       { return maxSpeed; }
    public void  setMaxSpeed(float v){ this.maxSpeed = v; }

    public float getFriction()       { return friction; }
    public void  setFriction(float v){ this.friction = v; }

    public float getRotation()       { return rotation; }
    public void  setRotation(float v){ this.rotation = v; }

    public float getSpeed() {
        float vx = getVx(), vy = getVy();
        return (float) Math.sqrt(vx * vx + vy * vy);
    }

    public float getAngle() {
        return (float) Math.atan2(getVy(), getVx());
    }

    public void setVelocityFromAngle(float angleRadians, float speed) {
        setVx((float) Math.cos(angleRadians) * speed);
        setVy((float) Math.sin(angleRadians) * speed);
    }

    public void stop() { setVx(0f); setVy(0f); }

    // Collision profile / boundary

    public CollisionProfile getCollisionProfile() { return collisionProfile; }
    public void setCollisionProfile(CollisionProfile p) {
        this.collisionProfile = (p == null) ? CollisionProfile.DEFAULT_BOX : p;
    }

    public BoundaryPolicy getBoundaryPolicy() { return boundaryPolicy; }
    public void setBoundaryPolicy(BoundaryPolicy p) {
        this.boundaryPolicy = (p == null) ? BoundaryPolicy.IGNORE : p;
    }

    // Immunity

    public void activateImmunity(float duration) {
        this.immune        = true;
        this.immunityTimer = duration;
    }

    public boolean isImmune() { return immune; }

    public void updateImmunity(float deltaTime) {
        if (!immune) return;
        immunityTimer -= deltaTime;
        if (immunityTimer <= 0f) {
            immunityTimer = 0f;
            immune        = false;
        }
    }

    /** Returns false during every other 100 ms tick while immune — drives blink effect. */
    public boolean shouldRender() {
        if (!immune) return true;
        return ((int) (immunityTimer * 10f)) % 2 == 0;
    }

    // Health

    public int getHealth()    { return health; }
    public int getMaxHealth() { return maxHealth; }

    public void setMaxHealth(int v) {
        this.maxHealth = Math.max(0, v);
        if (health > this.maxHealth) health = this.maxHealth;
    }

    public void setHealth(int v) {
        if (maxHealth <= 0) { this.health = 0; return; }
        this.health = Math.max(0, Math.min(v, maxHealth));
    }

    public boolean damage(int amount) {
        if (amount <= 0 || immune) return false;
        setHealth(this.health - amount);
        return true;
    }

    public void heal(int amount) {
        if (amount <= 0) return;
        setHealth(this.health + amount);
    }

    // Component accessors

    public PatrolComponent getPatrol() { return patrolComponent; }

    public MovementStateComponent getMovementState() { return movementStateComponent; }

    // Debugging

    @Override
    public String toString() {
        return String.format(
            "Entity[id=%d, type=%s, behavior=%s, pos=(%.1f,%.1f), vel=(%.1f,%.1f)]",
            id, type, movementBehavior, getX(), getY(), getVx(), getVy()
        );
    }
}
