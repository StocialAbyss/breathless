package engine.renderer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.Random;
import engine.entity.EntityType;
import engine.entity.Entity;

public class ParticleSystemRenderer {

    private final float headRadius;
    private final float bodyHeight;
    private final float bodyOffsetY;

    
    private static final int P_STRIDE      = 7;
    private static final int MAX_PARTICLES = 800;
    private final float[]    particles     = new float[MAX_PARTICLES * P_STRIDE];
    private int              particleCount = 0;
    private final Map<Integer, Float> emitTimers = new HashMap<>();
    private final Random rng = new Random();

    public ParticleSystemRenderer(float headRadius, float bodyHeight, float bodyOffsetY) {
        this.headRadius = headRadius;
        this.bodyHeight = bodyHeight;
        this.bodyOffsetY = bodyOffsetY;
    }

    public void update(float dt) {
        updateParticles(dt);
    }

    public void emit(float dt, List<Entity> entities) {
        emitParticles(dt, entities);
    }

    public void render(ShapeRenderer sr) {
        drawParticles(sr);
    }

    private void updateParticles(float dt) {
    	int i = 0;
        while (i < particleCount) {
            int b = i * P_STRIDE;
            particles[b]   += particles[b+2] * dt;
            particles[b+1] += particles[b+3] * dt;
            particles[b+4] -= dt * 0.5f;
            particles[b+5] += dt * (particles[b+6] > 0 ? 5f : 3f);
            if (particles[b+4] <= 0f) {
                System.arraycopy(particles, (particleCount-1)*P_STRIDE, particles, b, P_STRIDE);
                particleCount--;
            } else {
                i++;
            }
        }
    }

    private void emitParticles(float dt, List<Entity> entities) {
        for (Entity e : entities) {
            if (e == null || !e.isActive()) continue;
            if (!e.shouldRender()) continue;

            boolean sm = e.getType() == EntityType.SMOKER;
            boolean va = e.getType() == EntityType.VAPER;
            boolean kp = e.getType() == EntityType.KPOD;

            if (!sm && !va && !kp) continue;

            float t = emitTimers.getOrDefault(e.getId(), 0f) - dt;

            if (t <= 0f) {
                float s = 1.0f;
                float hcy = e.getY() + e.getHeight()/2f + bodyOffsetY*s + bodyHeight*s + headRadius*s;

                addPuff(
                    e.getX() + e.getWidth()/2f,
                    hcy + headRadius*s + 4f,
                    va
                );

                t = va ? 0.13f : 0.09f;
            }

            emitTimers.put(e.getId(), t);
        }
    }
    private void addPuff(float x, float y, boolean vape) {
    	if (particleCount >= MAX_PARTICLES) return;
        int b = particleCount * P_STRIDE;
        particles[b]   = x + (rng.nextFloat() - 0.5f) * 20f;
        particles[b+1] = y;
        particles[b+2] = (rng.nextFloat() - 0.5f) * 14f;
        particles[b+3] = 22f + rng.nextFloat() * 12f;
        particles[b+4] = 1.0f;
        particles[b+5] = vape ? 8f + rng.nextFloat()*6f : 5f + rng.nextFloat()*4f;
        particles[b+6] = vape ? 1f : 0f;
        particleCount++;
    }

    private void drawParticles(ShapeRenderer sr) {
    	if (particleCount == 0) return;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < particleCount; i++) {
            int b = i * P_STRIDE;
            float life = particles[b+4], alpha = Math.max(0f, life * 0.45f);
            if (particles[b+6] > 0f) sr.setColor(0.8f, 0.53f, 1.0f, alpha);
            else                     sr.setColor(0.73f, 0.73f, 0.73f, alpha);
            sr.circle(particles[b], particles[b+1], particles[b+5]);
        }
        sr.end();
    }
}