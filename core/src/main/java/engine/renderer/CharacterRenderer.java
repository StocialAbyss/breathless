package engine.renderer;

import java.util.List;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import engine.entity.Entity;
import engine.entity.EntityKind;
import engine.entity.EntityType;

public class CharacterRenderer {

    // Shared proportions (single source of truth)
    public static final float HEAD_R     = 28f;
    public static final float BODY_W     = 46f;
    public static final float BODY_H     = 36f;
    public static final float BODY_OFF_Y = 22f;
    public static final float ARM_LEN    = 24f;
    public static final float ARM_W      = 10f;
    public static final float LEG_W      = 16f;
    public static final float LEG_H      = 20f;
    public static final float LEG_GAP    = 6f;
    public static final float SHOE_RX    = 13f;
    public static final float SHOE_RY    = 8f;

    private static final float PLAYER_SCALE = 0.80f;

    private static final float SKIN_R  = 0.93f, SKIN_G  = 0.76f, SKIN_B  = 0.55f;
    private static final float SKIN2_R = 0.80f, SKIN2_G = 0.60f, SKIN2_B = 0.40f;

    // Batch render (gameplay)

    /** Render all active entities in the list at their current positions. */
    public void renderAll(ShapeRenderer sr, List<Entity> entities) {
        if (entities == null) return;
        for (Entity e : entities) {
            if (e == null || !e.isActive() || !e.shouldRender()) continue;
            float s  = e.getKind() == EntityKind.PLAYER ? PLAYER_SCALE : 1.0f;
            float cx = e.getX() + e.getWidth() / 2f;
            float cy = e.getY() + e.getHeight() / 2f + BODY_OFF_Y * s + BODY_H * s + HEAD_R * s;
            drawCharacterAt(e.getType(), sr, cx, cy, s);
        }
    }

    public void drawCharacterAt(EntityType type, ShapeRenderer sr, float cx, float cy, float scale) {
        if (type == null) return;
        switch (type) {
        case USER:
            drawStudent(sr, cx, cy, scale);
            break;
        case SMOKER:
            drawSmoker(sr, cx, cy, scale);
            break;
        case KPOD:
            drawKpod(sr, cx, cy, scale);
            break;
        case VAPER:
            drawVaper(sr, cx, cy, scale);
            break;
        default:
            break;
    }
    }

    // Shared limb helpers

    private void legs(ShapeRenderer sr, float cx, float cy, float s, float r, float g, float b) {
        float lb = cy - BODY_OFF_Y * s - BODY_H * s - LEG_H * s;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(r, g, b, 1f);
        sr.rect(cx - LEG_GAP * s / 2f - LEG_W * s, lb, LEG_W * s, LEG_H * s);
        sr.rect(cx + LEG_GAP * s / 2f,              lb, LEG_W * s, LEG_H * s);
        sr.end();
    }

    private void shoes(ShapeRenderer sr, float cx, float cy, float s, float r, float g, float b) {
        float sy = cy - BODY_OFF_Y * s - BODY_H * s - LEG_H * s;
        float lx = cx - LEG_GAP * s / 2f - LEG_W * s / 2f;
        float rx = cx + LEG_GAP * s / 2f + LEG_W * s / 2f;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(r, g, b, 1f);
        sr.ellipse(lx - SHOE_RX * s, sy - SHOE_RY * s, SHOE_RX * s * 2f, SHOE_RY * s * 2f);
        sr.ellipse(rx - SHOE_RX * s, sy - SHOE_RY * s, SHOE_RX * s * 2f, SHOE_RY * s * 2f);
        sr.end();
    }

    // Per-type draw methods

    private void drawStudent(ShapeRenderer sr, float cx, float cy, float s) {
        legs(sr, cx, cy, s, 0.13f, 0.13f, 0.28f);
        shoes(sr, cx, cy, s, 0.20f, 0.20f, 0.20f);
        float bx = cx - BODY_W * s / 2f, by = cy - BODY_OFF_Y * s - BODY_H * s;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.96f, 0.96f, 0.96f, 1f); sr.rect(bx, by, BODY_W * s, BODY_H * s);
        sr.rectLine(bx - ARM_W * s / 2f, by + BODY_H * s * 0.85f, bx - ARM_W * s / 2f, by + BODY_H * s * 0.85f - ARM_LEN * s, ARM_W * s);
        sr.rectLine(bx + BODY_W * s + ARM_W * s / 2f, by + BODY_H * s * 0.85f, bx + BODY_W * s + ARM_W * s / 2f, by + BODY_H * s * 0.85f - ARM_LEN * s, ARM_W * s);
        float ny = by + BODY_H * s;
        sr.setColor(0.10f, 0.12f, 0.55f, 1f); sr.triangle(cx - 3 * s, ny - s, cx + 3 * s, ny - s, cx, ny - 14 * s);
        sr.setColor(0.85f, 0.12f, 0.12f, 1f); sr.rectLine(cx - 2.5f * s, ny - 6 * s, cx + 2.5f * s, ny - 6 * s, 2 * s);
        sr.setColor(0.20f, 0.22f, 0.65f, 1f); sr.rect(bx + BODY_W * s * 0.58f, by + BODY_H * s * 0.55f, 6 * s, 6 * s);
        sr.setColor(0.12f, 0.07f, 0.01f, 1f);
        sr.ellipse(cx - HEAD_R * s * 1.05f, cy + HEAD_R * s * 0.05f, HEAD_R * s * 2.1f, HEAD_R * s * 1.15f);
        sr.triangle(cx - HEAD_R * s * 0.5f, cy + HEAD_R * s * 0.6f, cx - HEAD_R * s * 0.1f, cy + HEAD_R * s * 0.6f, cx - HEAD_R * s * 0.3f, cy + HEAD_R * s + 9 * s);
        sr.triangle(cx - HEAD_R * s * 0.1f, cy + HEAD_R * s * 0.7f, cx + HEAD_R * s * 0.1f, cy + HEAD_R * s * 0.7f, cx, cy + HEAD_R * s + 11 * s);
        sr.triangle(cx + HEAD_R * s * 0.1f, cy + HEAD_R * s * 0.6f, cx + HEAD_R * s * 0.5f, cy + HEAD_R * s * 0.6f, cx + HEAD_R * s * 0.3f, cy + HEAD_R * s + 9 * s);
        sr.setColor(SKIN_R, SKIN_G, SKIN_B, 1f); sr.circle(cx, cy, HEAD_R * s);
        sr.setColor(SKIN_R - 0.05f, SKIN_G - 0.07f, SKIN_B - 0.07f, 1f);
        sr.ellipse(cx - HEAD_R * s - 5 * s, cy - 4 * s, 9 * s, 12 * s); sr.ellipse(cx + HEAD_R * s - 4 * s, cy - 4 * s, 9 * s, 12 * s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(cx - 8 * s, cy + 3 * s, 8 * s); sr.circle(cx + 8 * s, cy + 3 * s, 8 * s);
        sr.setColor(0.12f, 0.07f, 0.01f, 1f); sr.circle(cx - 7 * s, cy + 2.5f * s, 5.5f * s); sr.circle(cx + 8 * s, cy + 2.5f * s, 5.5f * s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(cx - 5.5f * s, cy + 4.5f * s, 2f * s); sr.circle(cx + 9.5f * s, cy + 4.5f * s, 2f * s);
        sr.setColor(0.70f, 0.25f, 0.15f, 1f); sr.ellipse(cx - 5 * s, cy - 9 * s, 10 * s, 7 * s);
        sr.setColor(0.90f, 0.50f, 0.40f, 1f); sr.ellipse(cx - 3.5f * s, cy - 8 * s, 7 * s, 4 * s);
        sr.setColor(0.40f, 0.65f, 1f, 0.85f); sr.ellipse(cx + HEAD_R * s - s, cy + HEAD_R * s * 0.4f, 5 * s, 9 * s);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.12f, 0.07f, 0.01f, 1f);
        sr.rectLine(cx - 14 * s, cy + 14 * s, cx - 5 * s, cy + 12 * s, 2.5f * s);
        sr.rectLine(cx + 5 * s, cy + 12 * s, cx + 14 * s, cy + 14 * s, 2.5f * s);
        sr.end();
    }

    private void drawSmoker(ShapeRenderer sr, float cx, float cy, float s) {
        legs(sr, cx, cy, s, 0.18f, 0.35f, 0.55f);
        shoes(sr, cx, cy, s, 0.10f, 0.10f, 0.10f);
        float bx = cx - BODY_W * s / 2f, by = cy - BODY_OFF_Y * s - BODY_H * s;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.36f, 0.64f, 0.83f, 1f); sr.rect(bx, by, BODY_W * s, BODY_H * s);
        sr.rectLine(bx - ARM_W * s / 2f, by + BODY_H * s * 0.85f, bx - ARM_W * s / 2f, by + BODY_H * s * 0.85f - ARM_LEN * s, ARM_W * s);
        sr.rectLine(bx + BODY_W * s + ARM_W * s / 2f, by + BODY_H * s * 0.85f, bx + BODY_W * s + ARM_W * s / 2f, by + BODY_H * s * 0.85f - ARM_LEN * s, ARM_W * s);
        sr.setColor(0.18f, 0.10f, 0.04f, 1f); sr.ellipse(cx - HEAD_R * s * 1.05f, cy + HEAD_R * s * 0.15f, HEAD_R * s * 2.1f, HEAD_R * s * 1.0f);
        sr.setColor(SKIN2_R, SKIN2_G, SKIN2_B, 1f); sr.circle(cx, cy, HEAD_R * s);
        sr.setColor(SKIN2_R - 0.05f, SKIN2_G - 0.07f, SKIN2_B - 0.07f, 1f);
        sr.ellipse(cx - HEAD_R * s - 5 * s, cy - 4 * s, 9 * s, 12 * s); sr.ellipse(cx + HEAD_R * s - 4 * s, cy - 4 * s, 9 * s, 12 * s);
        sr.setColor(0.42f, 0.25f, 0.12f, 0.8f);
        float[] sdx = {cx-9*s,cx-5*s,cx,cx+5*s,cx+9*s,cx-7*s,cx+7*s,cx-3*s,cx+3*s};
        float[] sdy = {cy-9*s,cy-11*s,cy-10*s,cy-11*s,cy-9*s,cy-6*s,cy-6*s,cy-8*s,cy-8*s};
        for (int i = 0; i < sdx.length; i++) sr.circle(sdx[i], sdy[i], 1.8f * s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(cx - 8 * s, cy + 3 * s, 7.5f * s); sr.circle(cx + 8 * s, cy + 3 * s, 7.5f * s);
        sr.setColor(0.18f, 0.10f, 0.04f, 1f); sr.circle(cx - 8 * s, cy + 2.5f * s, 5f * s); sr.circle(cx + 8 * s, cy + 2.5f * s, 5f * s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(cx - 6 * s, cy + 4 * s, 2f * s); sr.circle(cx + 10 * s, cy + 4 * s, 2f * s);
        sr.setColor(SKIN2_R, SKIN2_G, SKIN2_B, 0.88f); sr.ellipse(cx - 15 * s, cy + 5.5f * s, 14 * s, 6 * s); sr.ellipse(cx + s, cy + 5.5f * s, 14 * s, 6 * s);
        float hx = cx + BODY_W * s / 2f + ARM_W * s / 2f + 2 * s, hy = cy - BODY_OFF_Y * s - BODY_H * s * 0.15f - ARM_LEN * s + 2 * s;
        float a = (float) Math.toRadians(35), len = 26f * s;
        float tx2 = hx + (float) Math.cos(a) * len, ty2 = hy + (float) Math.sin(a) * len;
        sr.setColor(0.94f, 0.94f, 0.94f, 1f); sr.rectLine(hx, hy, tx2, ty2, 5f * s);
        sr.setColor(0.83f, 0.66f, 0.42f, 1f); sr.rectLine(hx, hy, hx + (float) Math.cos(a) * len / 3f, hy + (float) Math.sin(a) * len / 3f, 5f * s);
        sr.setColor(1f, 0.4f, 0f, 1f); sr.circle(tx2, ty2, 5f * s);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.18f, 0.10f, 0.04f, 1f);
        sr.rectLine(cx - 14 * s, cy + 14 * s, cx - 4 * s, cy + 11 * s, 2.5f * s);
        sr.rectLine(cx + 4 * s, cy + 11 * s, cx + 14 * s, cy + 14 * s, 2.5f * s);
        sr.rectLine(cx - 6 * s, cy - 8 * s, cx + 8 * s, cy - 6 * s, 2f * s);
        sr.end();
    }

    private void drawKpod(ShapeRenderer sr, float cx, float cy, float s) {
        legs(sr, cx, cy, s, 0.05f, 0.38f, 0.05f);
        shoes(sr, cx, cy, s, 0.08f, 0.08f, 0.08f);
        float bx = cx - BODY_W * s / 2f, by = cy - BODY_OFF_Y * s - BODY_H * s;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.10f, 0.78f, 0.10f, 1f); sr.rect(bx, by, BODY_W * s, BODY_H * s);
        sr.setColor(0.05f, 0.58f, 0.05f, 1f);
        sr.triangle(cx - 4 * s, by + BODY_H * s, cx, by + BODY_H * s - 5 * s, cx - 2 * s, by + BODY_H * s - 11 * s);
        sr.triangle(cx + 4 * s, by + BODY_H * s, cx, by + BODY_H * s - 5 * s, cx + 2 * s, by + BODY_H * s - 11 * s);
        sr.setColor(0.10f, 0.78f, 0.10f, 1f);
        sr.rectLine(bx - ARM_W * s / 2f, by + BODY_H * s * 0.85f, bx - ARM_W * s / 2f - 4 * s, by + BODY_H * s * 0.85f - ARM_LEN * s, ARM_W * s);
        sr.rectLine(bx + BODY_W * s + ARM_W * s / 2f, by + BODY_H * s * 0.85f, bx + BODY_W * s + ARM_W * s / 2f + 4 * s, by + BODY_H * s * 0.85f - ARM_LEN * s, ARM_W * s);
        float hcx = cx + 5 * s, hcy = cy - 3 * s;
        sr.setColor(0.15f, 0.09f, 0.02f, 1f); sr.ellipse(hcx - HEAD_R * s * 1.05f, hcy + HEAD_R * s * 0.1f, HEAD_R * s * 2.1f, HEAD_R * s * 1.05f);
        sr.setColor(SKIN2_R, SKIN2_G, SKIN2_B, 1f); sr.circle(hcx, hcy, HEAD_R * s);
        sr.setColor(SKIN2_R - 0.05f, SKIN2_G - 0.07f, SKIN2_B - 0.07f, 1f);
        sr.ellipse(hcx - HEAD_R * s - 5 * s, hcy - 4 * s, 9 * s, 12 * s); sr.ellipse(hcx + HEAD_R * s - 4 * s, hcy - 4 * s, 9 * s, 12 * s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(hcx - 8 * s, hcy + 3 * s, 7.5f * s); sr.circle(hcx + 8 * s, hcy + 3 * s, 7.5f * s);
        sr.setColor(0.15f, 0.09f, 0.02f, 1f); sr.circle(hcx - 10 * s, hcy + 2 * s, 5f * s); sr.circle(hcx + 10 * s, hcy + 2 * s, 5f * s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(hcx - 10 * s, hcy + 4 * s, 2f * s); sr.circle(hcx + 10 * s, hcy + 4 * s, 2f * s);
        sr.setColor(0.38f, 0.15f, 0.06f, 1f); sr.ellipse(hcx - 8 * s, hcy - 13 * s, 16 * s, 11 * s);
        sr.setColor(0.70f, 0.30f, 0.20f, 1f); sr.ellipse(hcx - 6 * s, hcy - 12 * s, 12 * s, 7 * s);
        sr.setColor(0.88f, 0.35f, 0.30f, 1f); sr.ellipse(hcx - 4 * s, hcy - 15 * s, 8 * s, 6 * s);
        sr.setColor(0.60f, 0.82f, 1f, 0.75f); sr.ellipse(hcx + 3 * s, hcy - 18 * s, 5 * s, 8 * s);
        float hx = cx + BODY_W * s / 2f + ARM_W * s / 2f + s, hy = cy - BODY_OFF_Y * s - BODY_H * s * 0.15f - ARM_LEN * s;
        sr.setColor(0.68f, 1f, 0.68f, 1f); sr.rect(hx, hy, 7 * s, 16 * s);
        sr.setColor(0.28f, 0.78f, 0.28f, 1f); sr.rect(hx, hy + 11 * s, 7 * s, 5 * s);
        sr.setColor(0.20f, 0.60f, 0.20f, 1f); sr.circle(hx + 3.5f * s, hy + 3 * s, 2.5f * s);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.15f, 0.09f, 0.02f, 1f);
        sr.rectLine(hcx-14*s,hcy+11*s,hcx-8*s,hcy+16*s,2.5f*s); sr.rectLine(hcx-8*s,hcy+16*s,hcx-2*s,hcy+11*s,2.5f*s);
        sr.rectLine(hcx+2*s,hcy+11*s,hcx+8*s,hcy+16*s,2.5f*s);  sr.rectLine(hcx+8*s,hcy+16*s,hcx+14*s,hcy+11*s,2.5f*s);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(1f, 0.88f, 0.05f, 1f);
        float[][] stars = {{hcx-HEAD_R*s-5*s,hcy+HEAD_R*s*0.5f},{hcx+HEAD_R*s+3*s,hcy+HEAD_R*s*0.4f}};
        for (float[] st : stars) { float sx = st[0], sy2 = st[1], r = 6f*s;
            sr.rectLine(sx-r,sy2,sx+r,sy2,1.5f); sr.rectLine(sx,sy2-r,sx,sy2+r,1.5f);
            sr.rectLine(sx-r*.7f,sy2-r*.7f,sx+r*.7f,sy2+r*.7f,1.5f); sr.rectLine(sx+r*.7f,sy2-r*.7f,sx-r*.7f,sy2+r*.7f,1.5f); }
        sr.end();
    }

    private void drawVaper(ShapeRenderer sr, float cx, float cy, float s) {
        legs(sr, cx, cy, s, 0.42f, 0.08f, 0.58f);
        shoes(sr, cx, cy, s, 0.10f, 0.10f, 0.10f);
        float bx = cx - BODY_W * s / 2f, by = cy - BODY_OFF_Y * s - BODY_H * s;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.72f, 0.20f, 0.92f, 1f); sr.rect(bx, by, BODY_W * s, BODY_H * s);
        sr.setColor(0.58f, 0.12f, 0.78f, 1f); sr.rect(bx + BODY_W * s * 0.2f, by + 4 * s, BODY_W * s * 0.6f, BODY_H * s * 0.32f);
        sr.rectLine(cx - 4*s, by + BODY_H*s, cx - 6*s, by + BODY_H*s - 11*s, 2f*s);
        sr.rectLine(cx + 4*s, by + BODY_H*s, cx + 6*s, by + BODY_H*s - 11*s, 2f*s);
        sr.setColor(0.72f, 0.20f, 0.92f, 1f);
        sr.rectLine(bx - ARM_W*s/2f, by + BODY_H*s*0.85f, bx - ARM_W*s/2f, by + BODY_H*s*0.85f - ARM_LEN*s, ARM_W*s);
        sr.rectLine(bx + BODY_W*s + ARM_W*s/2f, by + BODY_H*s*0.85f, bx + BODY_W*s + ARM_W*s/2f, by + BODY_H*s*0.85f - ARM_LEN*s, ARM_W*s);
        sr.setColor(0.52f, 0.05f, 0.92f, 1f); sr.ellipse(cx - HEAD_R*s*1.05f, cy + HEAD_R*s*0.15f, HEAD_R*s*2.1f, HEAD_R*s*1.05f);
        sr.setColor(0.82f, 0.62f, 0.46f, 1f);
        sr.ellipse(cx - HEAD_R*s - 3*s, cy - HEAD_R*s*0.55f, 15*s, HEAD_R*s*1.1f);
        sr.ellipse(cx + HEAD_R*s - 12*s, cy - HEAD_R*s*0.55f, 15*s, HEAD_R*s*1.1f);
        sr.setColor(0.84f, 0.64f, 0.48f, 1f); sr.circle(cx, cy, HEAD_R * s);
        sr.setColor(0.78f, 0.58f, 0.42f, 1f);
        sr.ellipse(cx - HEAD_R*s - 5*s, cy - 4*s, 9*s, 12*s); sr.ellipse(cx + HEAD_R*s - 4*s, cy - 4*s, 9*s, 12*s);
        sr.setColor(1f, 0.82f, 0.05f, 1f); sr.circle(cx - HEAD_R*s - 4*s, cy - 9*s, 4f*s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(cx-8*s, cy+3*s, 7.5f*s); sr.circle(cx+8*s, cy+3*s, 7.5f*s);
        sr.setColor(0.28f, 0.05f, 0.48f, 1f); sr.circle(cx-8*s, cy+2*s, 5f*s); sr.circle(cx+8*s, cy+2*s, 5f*s);
        sr.setColor(1f, 1f, 1f, 1f); sr.circle(cx-6*s, cy+4*s, 2f*s); sr.circle(cx+10*s, cy+4*s, 2f*s);
        sr.setColor(0.55f, 0.12f, 0.78f, 0.90f); sr.ellipse(cx-15*s, cy+5.5f*s, 15*s, 7*s); sr.ellipse(cx, cy+5.5f*s, 15*s, 7*s);
        float hx = cx + BODY_W*s/2f + ARM_W*s/2f + s, hy = cy - BODY_OFF_Y*s - BODY_H*s*0.15f - ARM_LEN*s;
        sr.setColor(0.88f, 0.68f, 1f, 1f); sr.rect(hx, hy, 8*s, 22*s);
        sr.setColor(0.62f, 0.28f, 0.88f, 1f); sr.rect(hx, hy+15*s, 8*s, 7*s);
        sr.setColor(0.30f, 1f, 0.60f, 1f); sr.circle(hx+4*s, hy+4*s, 3f*s);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.28f, 0.05f, 0.48f, 1f);
        sr.rectLine(cx-14*s,cy+14*s,cx-4*s,cy+16*s,2.5f*s); sr.rectLine(cx+4*s,cy+16*s,cx+14*s,cy+14*s,2.5f*s);
        sr.setColor(0.40f, 0.15f, 0.10f, 1f);
        sr.rectLine(cx-7*s,cy-8*s,cx+2*s,cy-8*s,2f*s); sr.rectLine(cx+2*s,cy-8*s,cx+9*s,cy-5*s,2f*s);
        sr.end();
    }
}
