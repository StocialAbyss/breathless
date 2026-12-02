package engine.entity;

public class MovementStateComponent {

    // Pause
    private boolean paused    = false;
    private float   pauseTimer = 0f;
    private boolean hasPaused = false;

    public boolean isPaused()              { return paused; }
    public void    setPaused(boolean v)    { this.paused = v; }

    public float getPauseTimer()           { return pauseTimer; }
    public void  setPauseTimer(float v)    { this.pauseTimer = v; }

    public boolean isHasPaused()           { return hasPaused; }
    public void    setHasPaused(boolean v) { this.hasPaused = v; }

    // Sinusoidal
    private float phase = 0f;

    public float getPhase()          { return phase; }
    public void  setPhase(float v)   { this.phase = v; }

    // Saved velocity
    private float savedVx = 0f;
    private float savedVy = 0f;

    public float getSavedVx()        { return savedVx; }
    public void  setSavedVx(float v) { this.savedVx = v; }

    public float getSavedVy()        { return savedVy; }
    public void  setSavedVy(float v) { this.savedVy = v; }
}
