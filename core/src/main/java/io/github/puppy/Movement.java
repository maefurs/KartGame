package io.github.puppy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;

public class Movement {
    private float jumpVelocity = 0f;
    private float jumpHeight = 2f;
    private boolean isJumping = false;
    private static float groundHeight = 0f;
    private static float gravity = -9.8f;
    private float rotation = 0.0f;

    private static float fwdAccel = 0.4f;
    private static float maxDriveVel = 1.25f;
    private static float rotSpeed = 8.0f; //speed rotation decelerates
    private float rotAccel = 6.0f; //testing again
    private float rotVelocity = 0.0f; //testing again
    private float moveVelocity = 0.0f;
    private boolean fwdAccelerating = false;
    private boolean revAccelerating = false;
    private boolean isRotating = false; // testing again
    private boolean isDrifting = false;
    private boolean rotLeft = false;
    private boolean rotRight = false;

    private float maxDriftSpeed = 8f;
    private Vector3 driftVelocity = new Vector3(); // stores drift movement



    public void move(Box box) {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            fwdAccelerating = true;
            if (moveVelocity < maxDriveVel) {
                moveVelocity += Gdx.graphics.getDeltaTime() * fwdAccel;
            }
        } else {
            fwdAccelerating = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            revAccelerating = true;
            if (moveVelocity > -maxDriveVel) {
                moveVelocity -= Gdx.graphics.getDeltaTime() * fwdAccel;
            }
        } else {
            revAccelerating = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            isRotating = true;
            rotLeft = false;
            rotRight = true;
            if (rotVelocity < 2.5f) {
                rotVelocity += Gdx.graphics.getDeltaTime() * rotSpeed;
            }
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            isRotating = true;
            rotRight = false;
            rotLeft = true;
            if (rotVelocity > -2.5f) {
                rotVelocity -= Gdx.graphics.getDeltaTime() * rotSpeed;
            }
        }

        if (!Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {
            isRotating = false;
        }

        if (rotation > 360) {
            rotation = 0;
        }
        if (rotation < 0) {
            rotation = 360;
        }

        if (isDrifting) {
            float radians = (float)Math.toRadians(rotation + 90f);
            Vector3 desiredDriftDir = new Vector3((float)Math.sin(radians), 0, (float)Math.cos(radians));

            float driftAcceleration = 20f; // how fast it builds up
            driftVelocity.mulAdd(desiredDriftDir, driftAcceleration * Gdx.graphics.getDeltaTime());

            if (driftVelocity.len() > maxDriftSpeed) {
                driftVelocity.nor().scl(maxDriftSpeed);
            }
        } else {

            float driftDecay = 5f; // higher = faster stop
            driftVelocity.scl(1f - driftDecay * Gdx.graphics.getDeltaTime());

            if (driftVelocity.len2() < 0.01f) {
                driftVelocity.setZero();
            }
        }

        box.translate(driftVelocity.x * Gdx.graphics.getDeltaTime(), 0, driftVelocity.z * Gdx.graphics.getDeltaTime());

        //rotation
        box.rotate(Vector3.Y, rotVelocity);
        rotation += rotVelocity;
        if (!isRotating) {
            if (rotRight) {
                rotVelocity -= Gdx.graphics.getDeltaTime() * (2*rotAccel);
                if (rotVelocity - Gdx.graphics.getDeltaTime() * (2*rotAccel) < 0) {
                    rotVelocity = 0;
                }
            }
            if (rotLeft) {
                rotVelocity += Gdx.graphics.getDeltaTime() * (2*rotAccel);
                if (rotVelocity + Gdx.graphics.getDeltaTime() * (2*rotAccel) > 0) {
                    rotVelocity = 0;
                }
            }
        }

        //acceleration, forwards and backwards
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

        // below is the drifting logic, if it has just jumped and space is still held it will drift.
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && !isJumping) {
            if (box.getYPosition() != 0) {
                isDrifting = false;
            } else {
                isDrifting = true;
            }
        } else {
            isDrifting = false;
        }
        // below this line is used for the jumping physics, it was a pain in the ass to write so remember not to edit it.
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && !isJumping) {
            isJumping = true;
            jumpVelocity = jumpHeight;
        }

        if (isJumping && box.getYPosition() >= groundHeight) {
            jumpVelocity += Gdx.graphics.getDeltaTime()*gravity;
            box.translate(0, jumpVelocity*Gdx.graphics.getDeltaTime(), 0); //i have barely any idea how the fuck i got to this point but it works :-)
        }
        if (box.getYPosition() + jumpVelocity >= groundHeight) {
            box.translate(0, jumpVelocity*Gdx.graphics.getDeltaTime(), 0);
        } else if (box.getYPosition() <= groundHeight) {
            isJumping = false;
            box.translate(0, box.getYPosition()*-1, 0);
        }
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

    public boolean getIsJumping() {
        return isJumping;
    }

    public boolean getIsDrifting() {
        return isDrifting;
    }
}
