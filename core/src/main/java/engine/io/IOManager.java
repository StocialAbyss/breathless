package engine.io;

import java.util.EnumMap;
import java.util.Map;

public class IOManager {

    private OutputHandler output;
    private int inputType; // kept for UML compatibility
    private final Keyboard keyboard;
    private final Mouse mouse;

    private final Map<InputAction, InputBinding> bindings = new EnumMap<>(InputAction.class);

    public IOManager(OutputHandler output) {
        this.output = output;
        this.keyboard = new Keyboard();
        this.mouse = new Mouse();
    }

    // output
    public void setOutputHandler(OutputHandler output) {
        this.output = output;
    }

    public void displayMessage(String message) {
        if (output != null) output.displayMessage(message);
    }

    // input
    public void bindKey(InputAction action, int keyCode) {
        bindings.put(action, InputBinding.forKey(action, keyCode));
    }

    public void bindMouse(InputAction action, int buttonCode) {
        bindings.put(action, InputBinding.forMouse(action, buttonCode));
    }

    public boolean isPressed(InputAction action) {
        InputBinding b = bindings.get(action);
        if (b == null) return false;

        return b.isMouse()
                ? mouse.isButtonPressed(b.getCode())
                : keyboard.isKeyPressed(b.getCode());
    }
    
    public InputBinding getBinding(InputAction action) {
        return bindings.get(action);
    }
    
    public Mouse getMouse() {
        return mouse;
    }

    public void setInputType(int inputType) { this.inputType = inputType; }
    public int getInputType() { return inputType; }
}
