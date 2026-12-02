package engine.entity;

public class PatrolComponent {

    private float targetX = 0f;
    private float targetY = 0f;
    private float altX    = 0f;
    private float altY    = 0f;
    private boolean goingToPrimary = true;

    public float getTargetX()            { return targetX; }
    public void  setTargetX(float v)     { this.targetX = v; }

    public float getTargetY()            { return targetY; }
    public void  setTargetY(float v)     { this.targetY = v; }

    public float getAltX()               { return altX; }
    public void  setAltX(float v)        { this.altX = v; }

    public float getAltY()               { return altY; }
    public void  setAltY(float v)        { this.altY = v; }

    public boolean isGoingToPrimary()             { return goingToPrimary; }
    public void    setGoingToPrimary(boolean v)   { this.goingToPrimary = v; }
}
