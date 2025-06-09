package io.github.puppy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;

import java.security.Key;

public class Movement {
    private float jumpVelocity = 0f;
    private float jumpHeight = 2f;
    private boolean isJumping = false;
    private static float groundHeight = 0f;
    private static float gravity = -9.8f;
    private float rotation = 0.0f;

    private float fwdAccel = 0.4f, revAccel = 0.4f;
    private static float maxDriveVel = 1.0f;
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
    private boolean collideWallForward = false, collideWallBackward = false;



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
            if (moveVelocity > -(0.5 * maxDriveVel)) {
                moveVelocity -= Gdx.graphics.getDeltaTime() * revAccel;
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
                moveVelocity -= Gdx.graphics.getDeltaTime() * revAccel;
                if (moveVelocity - Gdx.graphics.getDeltaTime() * revAccel < 0) {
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
        // below this line is used for the jumping physics, it was a pain in the ass to write (and i do NOT understand how i got here :< ) so remember not to edit it.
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


    //shitty ass wall collision:
    public void wallCollider(Box box, Wall[] walls) {
        for (int i = 0; i < walls.length; i++) {
            if (box.getZPosition() + (box.getWidth() / 2) > walls[i].getZPosition() - 0.5f && box.getZPosition() - (box.getWidth() / 2) < walls[i].getZPosition() + 0.5f) {
                if (box.getXPosition() - (box.getDepth() / 2) < walls[i].getXPosition() + 0.5f && box.getXPosition() + (box.getDepth() / 2) > walls[i].getXPosition() - 0.5f) {
                    if (moveVelocity > 0) {
                        if (!collideWallBackward) {
                            collideWallForward = true;
                        }
                    } else {
                        if (collideWallForward) {
                            collideWallBackward = true;
                        }
                    }
                    System.out.println("Player and wall (" + i + ") are intercepting, CF: " + collideWallForward + " CB: " + collideWallBackward);
                }
            } else {
                collideWallBackward = false;
                collideWallForward = false;
            }
        }

        //COLLISION STUFF REMOVE IF IT BREAKS REMOVE IT REMOVE
        if (collideWallForward) {
            fwdAccel = -32*moveVelocity; // make it  a high value so the car bvounces off of the wall, im lazy so it means i dont have to do the collisions properly and differently lfor forward/backwards!!!!
            moveVelocity = 0f;
            if (Gdx.input.isKeyPressed(Input.Keys.S)){
                collideWallForward = false;
                collideWallBackward = false;
            }
        } else {
            fwdAccel = 0.4f;
        }
        if (collideWallBackward) {
            revAccel = -32*moveVelocity;
            moveVelocity = 0f;
            if (Gdx.input.isKeyPressed(Input.Keys.W)){
                collideWallBackward = false;
                collideWallForward = false;
            }
        } else {
            revAccel = 0.4f;
        } // i need to find a way to make it apply l/r forces if hit diag, much like how the drifting works with a sorts "fake weight"... IT WILL PROBABLY WORK IF I ACCOUNT FOR THE CAR HITTING HALFWAY BETWEEN A BLOCK!!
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
