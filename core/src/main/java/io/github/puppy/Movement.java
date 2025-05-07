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

    private boolean goingToSit = false; // experimental, delete later
    private boolean isSitting = false;


    public void move(Box box) {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            isSitting = false;
            box.translate(moveSpeed, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            isSitting = false;
            box.translate(-moveSpeed, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            isSitting = false;
            box.rotate(Vector3.Y, 2);
            rotation -= 2;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            isSitting = false;
            box.rotate(Vector3.Y, -2);
            rotation += 2;
        }

        if (rotation > 360 || rotation < -360) {
            rotation = 0;
        }

        // below this line is used for the jumping physics, it was a pain in the ass to write so remember not to edit it.
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && !isJumping) {
            isSitting = false;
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


        //below is some experimental code to try and get the "dog" (currently a box" to walk over to the camera and "sit" (output some shit on the console to let me know that it worked)
        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
             goingToSit = true;
        }
        if (goingToSit) {
            if (ZVal > 0) {
                box.translate(0, 0, -moveSpeed);
                ZVal -= moveSpeed;
                if (ZVal - moveSpeed < 0) {
                    box.translate(0, 0, -ZVal);
                    ZVal = 0;
                }
            }
            if (XVal > 0) {
                box.translate(-moveSpeed, 0, 0);
                XVal -= moveSpeed;
                if (XVal - moveSpeed < 0) {
                    box.translate(-XVal, 0, 0);
                    XVal = 0;
                }
            }
            if (ZVal < 0) {
                box.translate(0, 0, moveSpeed);
                ZVal += moveSpeed;
                if (ZVal + moveSpeed > 0) {
                    box.translate(0, 0, ZVal);
                    ZVal = 0;
                }
            }
            if (XVal < 0) {
                box.translate(moveSpeed, 0, 0);
                XVal += moveSpeed;
                if (XVal + moveSpeed > 0) {
                    box.translate(XVal, 0, 0);
                    XVal = 0;
                }
            }
            if (XVal == 0 && ZVal == 0) {
                isSitting = true;
                goingToSit = false;
            }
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
}
