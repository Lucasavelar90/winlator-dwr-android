// Modified for DWR Runner on 2026-12-27. See CHANGES.md.
package com.winlator.inputcontrols;

public class GamepadState {
    public float thumbLX = 0;
    public float thumbLY = 0;
    public float thumbRX = 0;
    public float thumbRY = 0;
    public float triggerL = 0;
    public float triggerR = 0;
    public final boolean[] dpad = new boolean[4];
    public short buttons = 0;

    public byte getPovHat() {
        byte povHat = -1;
        if (dpad[0] && dpad[1]) povHat = 1;
        else if (dpad[1] && dpad[2]) povHat = 3;
        else if (dpad[2] && dpad[3]) povHat = 5;
        else if (dpad[3] && dpad[0]) povHat = 7;
        else if (dpad[0]) povHat = 0;
        else if (dpad[1]) povHat = 2;
        else if (dpad[2]) povHat = 4;
        else if (dpad[3]) povHat = 6;
        return povHat;
    }

    public void setPressed(int buttonIdx, boolean pressed) {
        if (buttonIdx == ExternalController.IDX_BUTTON_L2) {
            triggerL = pressed ? 1.0f : 0.0f;
        }
        else if (buttonIdx == ExternalController.IDX_BUTTON_R2) {
            triggerR = pressed ? 1.0f : 0.0f;
        }
        int flag = 1<<buttonIdx;
        if (pressed) {
            buttons |= flag;
        }
        else buttons &= ~flag;
    }

    public boolean isPressed(int buttonIdx) {
        return (buttons & (1<<buttonIdx)) != 0;
    }

    public byte getDPadX() {
        return (byte)(dpad[1] ? 1 : (dpad[3] ? -1 : 0));
    }

    public byte getDPadY() {
        return (byte)(dpad[0] ? -1 : (dpad[2] ? 1 : 0));
    }

    // Buttons can be held on either device. Keep both coordinates of a stick together.
    public void merge(GamepadState other) {
        buttons |= other.buttons;
        for (int i = 0; i < dpad.length; i++) dpad[i] |= other.dpad[i];
        triggerL = Math.max(triggerL, other.triggerL);
        triggerR = Math.max(triggerR, other.triggerR);
        if (other.thumbLX * other.thumbLX + other.thumbLY * other.thumbLY > thumbLX * thumbLX + thumbLY * thumbLY) {
            thumbLX = other.thumbLX;
            thumbLY = other.thumbLY;
        }
        if (other.thumbRX * other.thumbRX + other.thumbRY * other.thumbRY > thumbRX * thumbRX + thumbRY * thumbRY) {
            thumbRX = other.thumbRX;
            thumbRY = other.thumbRY;
        }
    }

    public boolean sameInput(GamepadState other) {
        return buttons == other.buttons && getPovHat() == other.getPovHat() &&
                thumbLX == other.thumbLX && thumbLY == other.thumbLY &&
                thumbRX == other.thumbRX && thumbRY == other.thumbRY &&
                triggerL == other.triggerL && triggerR == other.triggerR;
    }

    public void copy(GamepadState other) {
        this.thumbLX = other.thumbLX;
        this.thumbLY = other.thumbLY;
        this.thumbRX = other.thumbRX;
        this.thumbRY = other.thumbRY;
        this.triggerL = other.triggerL;
        this.triggerR = other.triggerR;
        this.buttons = other.buttons;
        System.arraycopy(other.dpad, 0, this.dpad, 0, 4);
    }
}
