package engine.io;

import java.util.Objects;

public final class InputBinding {
    private final InputAction action;
    private final int code;
    private final boolean mouse;

    private InputBinding(InputAction action, int code, boolean mouse) {
        this.action = Objects.requireNonNull(action);
        this.code = code;
        this.mouse = mouse;
    }

    public static InputBinding forKey(InputAction action, int keyCode) {
        return new InputBinding(action, keyCode, false);
    }

    public static InputBinding forMouse(InputAction action, int buttonCode) {
        return new InputBinding(action, buttonCode, true);
    }

    public InputAction getAction() { return action; }
    public int getCode() { return code; }
    public boolean isMouse() { return mouse; }
}
