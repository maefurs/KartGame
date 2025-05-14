package io.github.puppy;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Grid {
    private int[] XVal, ZVal;
    public Grid() {
        XVal = new int[64];
        ZVal = new int[64];
        for (int i=0; i< XVal.length; i++) {
            XVal[i] = 2*i;
            ZVal[i] = 2*i;
        }
    }

    public int getXVal(int x) {
        return XVal[x];
    }

    public void setXVal(int[] XVal) {
        this.XVal = XVal;
    }

    public int getZVal(int x) {
        return ZVal[x];
    }

    public void setZVal(int[] ZVal) {
        this.ZVal = ZVal;
    }

    public int getXArrLength() {
        return XVal.length;
    }

    public int getZArrLength() {
        return ZVal.length;
    }
}

