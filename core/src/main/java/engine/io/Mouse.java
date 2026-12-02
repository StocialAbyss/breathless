package engine.io;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Mouse {
    public boolean isButtonPressed(int button) {
        return Gdx.input.isButtonPressed(button);
    }

    public int getX() { return Gdx.input.getX(); }

    public int getY() {
        return Gdx.graphics.getHeight() - Gdx.input.getY();
    }

    public int getYFlipped(int screenHeight) {
        return screenHeight - Gdx.input.getY();
    }

    public void poll() {
    }

    public boolean leftClick() { return isButtonPressed(Input.Buttons.LEFT); }
    public boolean rightClick() { return isButtonPressed(Input.Buttons.RIGHT); }
}
