package engine.io;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Keyboard {
    public boolean isKeyPressed(int keyCode) {
        return Gdx.input.isKeyPressed(keyCode);
    }

    public void poll() {

    }

    public boolean left()  { return isKeyPressed(Input.Keys.LEFT); }
    public boolean right() { return isKeyPressed(Input.Keys.RIGHT); }
    public boolean up()    { return isKeyPressed(Input.Keys.UP); }
    public boolean down()  { return isKeyPressed(Input.Keys.DOWN); }
}
