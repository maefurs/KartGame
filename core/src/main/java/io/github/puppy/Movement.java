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


    public void move(Box box) {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            box.translate(moveSpeed, 0, 0);
            XVal += moveSpeed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            box.translate(-moveSpeed, 0, 0);
            XVal -= moveSpeed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            box.translate(0, 0, -moveSpeed);
            ZVal -= moveSpeed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            box.translate(0, 0, moveSpeed);
            ZVal += moveSpeed;
        }

        // below this line is used for the jumping physics, it was a pain in the ass to write so remember not to edit it.
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && !isJumping) {
            isJumping = true;
            jumpVelocity = 5f;
        }

        if (isJumping && YVal >= groundHeight) {
            jumpVelocity += Gdx.graphics.getDeltaTime()*gravity;
            box.translate(0, jumpVelocity*Gdx.graphics.getDeltaTime(), 0);
            YVal += jumpVelocity*Gdx.graphics.getDeltaTime();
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

    public float getJumpVelocity() {
        return jumpVelocity;
    }
}
