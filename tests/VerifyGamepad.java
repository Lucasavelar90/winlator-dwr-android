import com.winlator.inputcontrols.GamepadState;

public class VerifyGamepad {
    static GamepadState merge(GamepadState touch, GamepadState pad) {
        GamepadState merged = new GamepadState();
        merged.copy(touch);
        merged.merge(pad);
        return merged;
    }
    public static void main(String[] args) {
        GamepadState t = new GamepadState(), p = new GamepadState(), zero = new GamepadState();
        t.setPressed(0,true);
        p.setPressed(0,true);
        p.setPressed(4,true);
        GamepadState snapshot = merge(t,p);
        p.setPressed(0,false);
        assert merge(t,p).isPressed(0);
        t.setPressed(0,false);
        assert !merge(t,p).isPressed(0);
        assert snapshot.isPressed(0) && snapshot.isPressed(4);
        assert merge(t,zero).sameInput(zero);
        t.thumbLX = 0.25f;
        t.thumbLY = -0.15f;
        p.thumbLY = 0.85f;
        t.thumbRX = 0.7f;
        p.triggerR = 0.6f;
        t.triggerL = 0.4f;
        t.dpad[0] = true;
        p.dpad[1] = true;
        GamepadState s = merge(t,p);
        assert s.thumbLX == 0 && s.thumbLY == 0.85f;
        assert s.thumbRX == 0.7f;
        assert s.triggerR == 0.6f && s.triggerL == 0.4f;
        assert s.getPovHat() == 1;
        assert merge(t,zero).sameInput(t);
        assert !merge(t,zero).sameInput(s);
        assert merge(zero,zero).sameInput(zero);
        System.out.println("OK: same button from two sources, independent release, snapshot, analog pairs, both triggers, diagonal, disconnect");
    }
}
