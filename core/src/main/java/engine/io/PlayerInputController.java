package engine.io;


import engine.entity.Entity;
import engine.movement.MovementManager;

public class PlayerInputController {

    public void handleInput(Entity player, float dt, IOManager ioManager, MovementManager movementManager) {
        if (player == null || ioManager == null || movementManager == null) return;

        boolean left  = ioManager.isPressed(InputAction.MOVE_LEFT);
        boolean right = ioManager.isPressed(InputAction.MOVE_RIGHT);
        boolean up    = ioManager.isPressed(InputAction.MOVE_UP);
        boolean down  = ioManager.isPressed(InputAction.MOVE_DOWN);

        if (left)  movementManager.moveLeft(player, dt);
        if (right) movementManager.moveRight(player, dt);
        if (up)    movementManager.moveUp(player, dt);
        if (down)  movementManager.moveDown(player, dt);

        if (ioManager.isPressed(InputAction.THRUST)) {
            float angle;

            if      ( up && !down && !left && !right) angle = (float)  Math.PI / 2f;
            else if (!up &&  down && !left && !right) angle = (float) -Math.PI / 2f;
            else if (!up && !down &&  left && !right) angle = (float)  Math.PI;
            else if (!up && !down && !left &&  right) angle = 0f;
            else if ( up && !down &&  left && !right) angle = (float)  (3 * Math.PI / 4);
            else if ( up && !down && !left &&  right) angle = (float)  (Math.PI / 4);
            else if (!up &&  down &&  left && !right) angle = (float) -(3 * Math.PI / 4);
            else if (!up &&  down && !left &&  right) angle = (float) -(Math.PI / 4);
            else if (player.getSpeed() > 1f) angle = (float) Math.atan2(player.getVy(), player.getVx());
            else angle = (float) Math.PI / 2f;

            movementManager.applyThrust(player, angle, 1000f, dt);
        }

        if (ioManager.isPressed(InputAction.MOUSE_STEER)) {
            float cx = player.getX() + player.getWidth() / 2f;
            float cy = player.getY() + player.getHeight() / 2f;

            float angleToMouse = (float) Math.atan2(
                ioManager.getMouse().getY() - cy,
                ioManager.getMouse().getX() - cx
            );

            movementManager.applyThrust(player, angleToMouse, 1200f, dt);
        }
    }
}