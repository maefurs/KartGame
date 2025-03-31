package io.github.puppy;

import com.badlogic.gdx.Gdx;

public class Dog {
    private float X, Y, Z, width, height, depth, XSpeed, YSpeed, ZSpeed, groundHeight;
    public boolean isJump, isOnScreen;

    public Dog() {
        X = 0f;
        Y = 0f;
        width = 2f;
        height = 2f;
        depth = 2f;
        groundHeight = 0f;
        isJump = false;
        isOnScreen = true;
    }

    public float getX() {
        return X;
    }

    public void setX(float x) {
        X = x;
    }

    public float getY() {
        return Y;
    }

    public void setY(float y) {
        Y = y;
    }

    public float getZ() {
        return Z;
    }

    public void setZ(float z) {
        Z = z;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public float getDepth() {
        return depth;
    }

    public void setDepth(float depth) {
        this.depth = depth;
    }

    public float getXSpeed() {
        return XSpeed;
    }

    public void setXSpeed(float XSpeed) {
        this.XSpeed = XSpeed;
    }

    public float getYSpeed() {
        return YSpeed;
    }

    public void setYSpeed(float YSpeed) {
        this.YSpeed = YSpeed;
    }

    public float getZSpeed() {
        return ZSpeed;
    }

    public void setZSpeed(float ZSpeed) {
        this.ZSpeed = ZSpeed;
    }

    public float getGroundHeight() {
        return groundHeight;
    }

    public void setGroundHeight(float groundHeight) {
        this.groundHeight = groundHeight;
    }

    public boolean isJump() {
        return isJump;
    }

    public void setJump(boolean jump) {
        isJump = jump;
    }

    public boolean isOnScreen() {
        return isOnScreen;
    }

    public void setOnScreen(boolean onScreen) {
        isOnScreen = onScreen;
    }

    public void movement() {
        Gdx.graphics.setTitle("X: " + X + " Y: " + Y + " Z " + Z + " XSpeed " + XSpeed + " YSpeed " + YSpeed + " ZSpeed " + ZSpeed);

    }
}
