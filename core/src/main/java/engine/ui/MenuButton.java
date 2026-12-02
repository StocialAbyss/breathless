package engine.ui;

public class MenuButton {
    public float x, y, w, h;
    public boolean hovered;

    public MenuButton(float x, float y, float w, float h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }
    public void update(float mx, float my) {
        hovered = mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    public void updateWithPadding(float mx, float my, float padX, float padY) {
        hovered = mx >= x + padX && mx <= x + w - padX
               && my >= y + padY && my <= y + h - padY;
    }
}
