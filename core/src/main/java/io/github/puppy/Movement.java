package io.github.puppy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;

public class Movement {
    private float XVal = 0, YVal = 0, ZVal = 0;
    private float jumpVelocity = 0f;
    private boolean isJumping = false;
    private static float moveSpeed = 6f / 60f;
    private static float groundHeight = 0f;
    private static float gravity = -9.8f;
    private float rotation = 0.0f;

    private static float fwdAccel = 0.5f;
    private static float rotSpeed = 3.0f;
    private float moveVelocity = 0.0f;
    private boolean fwdAccelerating = false;
    private boolean revAccelerating = false;



    public void move(Box box) {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            fwdAccelerating = true;
            if (moveVelocity < 0.3f) {
                moveVelocity += Gdx.graphics.getDeltaTime() * fwdAccel;
            }
        } else {
            fwdAccelerating = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            revAccelerating = true;
            if (moveVelocity > -0.3f) {
                moveVelocity -= Gdx.graphics.getDeltaTime() * fwdAccel;
            }
        } else {
            revAccelerating = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            box.rotate(Vector3.Y, rotSpeed);
            rotation -= rotSpeed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            box.rotate(Vector3.Y, -rotSpeed);
            rotation += rotSpeed;
        }

        if (rotation > 360 || rotation < -360) {
            rotation = 0;
        }

        //acceleration test
        box.translate(moveVelocity,0,0);
        if (!fwdAccelerating && !revAccelerating) {
            if (moveVelocity > 0) {
                moveVelocity -= Gdx.graphics.getDeltaTime() * fwdAccel;
                if (moveVelocity - Gdx.graphics.getDeltaTime() * fwdAccel < 0) {
                    moveVelocity = 0;
                }
            }
            if (moveVelocity < 0) {
                moveVelocity += Gdx.graphics.getDeltaTime() * fwdAccel;
                if (moveVelocity + Gdx.graphics.getDeltaTime() * fwdAccel > 0) {
                    moveVelocity = 0;
                }
            }
        }

        // below this line is used for the jumping physics, it was a pain in the ass to write so remember not to edit it.
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && !isJumping) {
            isJumping = true;
            jumpVelocity = 5f;
        }

        if (isJumping && YVal >= groundHeight) {
            jumpVelocity += Gdx.graphics.getDeltaTime()*gravity;
            box.translate(0, jumpVelocity*Gdx.graphics.getDeltaTime(), 0);
            YVal += jumpVelocity*Gdx.graphics.getDeltaTime(); //i have barely any idea how the fuck i got to this point but it works :-)
        }
        if (YVal + jumpVelocity >= groundHeight) {
            YVal += jumpVelocity*Gdx.graphics.getDeltaTime();
            box.translate(0, jumpVelocity*Gdx.graphics.getDeltaTime(), 0);
        } else if (YVal <= groundHeight) {
            isJumping = false;
            box.translate(0, YVal*-1, 0);
            YVal = 0;
        }
    }



    public float getX() {
        return XVal;
    }

    public float getY() {
        return YVal;
    }

    public float getZ() {
        return ZVal;
    }

    public float getRotation() {
        return rotation;
    }

    public float getJumpVelocity() {
        return jumpVelocity;
    }

    public float getMoveVelocity() {
        return moveVelocity;
    }
}
