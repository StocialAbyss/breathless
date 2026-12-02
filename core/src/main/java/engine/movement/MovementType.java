package engine.movement;

/**
 * Defines different types of movement behaviors
 */
public enum MovementType {
    KEYBOARD_CONTROLLED,  // Player entity
    LINEAR,               // Basic straight-line movement
    RANDOM_WALK,          // Random direction changes (kept for compatibility)
    SINUSOIDAL,           // Vaper: slow dreamy weave across screen, pauses to puff
    STATIONARY,           // Doesn't move
    STRAIGHT_LINE,        // Smoker: walks in fixed diagonal from one edge to another, pauses mid-screen
    PATROL                // Kpod user: paces back and forth between two points
}