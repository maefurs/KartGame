package io.github.puppy;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Grid {
    private int[] XVal, YVal;
    public Grid() {
        XVal = new int[32];
        YVal = new int[32];
        for (int i=0; i< XVal.length; i++) {
            XVal[i] = 32*i;
            YVal[i] = 32*i;
        }
    }

    public int getXVal(int x) {
        return XVal[x];
    }

    public void setXVal(int[] XVal) {
        this.XVal = XVal;
    }

    public int getYVal(int x) {
        return YVal[x];
    }

    public void setYVal(int[] YVal) {
        this.YVal = YVal;
    }

    public int getXArrLength() {
        return XVal.length;
    }

    public int getYArrLength() {
        return YVal.length;
    }
}

