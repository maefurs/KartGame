package io.github.puppy;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.math.Vector3;

import java.io.File;
import java.io.IOException;
import java.util.*;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;
    private CameraInputController camController;
    private Box box;
    private Map map;

    Wall[] walls;
    Grid grid;

    private Movement movement;
    float currentCameraAngle = 0f;
    float prevRotation = 0f;
    float lerpSpeed = 20; //linear interpolation speed (distance between 2 points)
    int numOfWalls = 0;
    int numOfSpaces = 0;

    private int[] filePos = new int[64];

    @Override
    public void create() {
        reader();

        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(-10f, 10f, 0f);
        camera.lookAt(0f, 0f, 0f);
        camera.projection.set(camera.projection);
        camera.near = 0.1f;
        camera.far = 300.0f;

        modelBatch = new ModelBatch();

        map = new Map();
        box = new Box();
        grid = new Grid();
        walls = new Wall[numOfWalls + numOfSpaces];
        for (int i = 0; i < walls.length; i++) {
            walls[i] = new Wall();
            walls[i].setXVal(i);
            walls[i].setZVal(0);

            if (filePos[i] == 1) {
                walls[i].translate(grid.getXVal(walls[i].getXVal()), 0,grid.getZVal(walls[i].getZVal()));
            }
            //walls[i].translate(grid.getXVal(walls[i].getXVal()), 0,grid.getZVal(walls[i].getZVal()));
        }

        movement = new Movement();

        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f));

        camController = new CameraInputController(camera);
        Gdx.input.setInputProcessor(camController);
    }

    @Override
    public void render() {
        Gdx.graphics.setTitle("[Jump: " + movement.getIsJumping() + "] [Drift: " + movement.getIsDrifting() + "] [Rotation: " + movement.getRotation() + "] [YSpeed: " + movement.getJumpVelocity() + "] [Vel: " + movement.getMoveVelocity() + "] XYZ: (" + box.getXPosition() + ", " + box.getYPosition() + ", " + box.getZPosition() + ")");

        movement.move(box);

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(Gdx.gl20.GL_COLOR_BUFFER_BIT | Gdx.gl20.GL_DEPTH_BUFFER_BIT);

        camera.position.set(box.getXPosition() - 10f, 5, box.getZPosition());
        updateCamera();

        camera.update();
        modelBatch.begin(camera);
        modelBatch.render(box.getInstance(), environment);
        //modelBatch.render(map.getInstance(), environment);

        for (int i = 0; i < walls.length; i++) {
            modelBatch.render(walls[i].getInstance(), environment);
        }

        movement.wallCollider(box, walls);

        modelBatch.end();
    }

    public void updateCamera() {
        boolean blend = true; //blend = true will keep rotating towards targetAngle, but turn fast when car is straight.. i had to learn how to use linear interpolation for this shit grrrr
        float carRotation = movement.getRotation();
        float targetAngle = (carRotation + 90f) % 360f;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) { // if ur reversing then the camera will flip allowing
            targetAngle = (carRotation - 90f) % 360; // you to see the back of the car and therefore
        } //                                            reversing is easier.
        boolean isTurning = Math.abs(carRotation - prevRotation) > 0.5f;
        if (blend) {
            float shortestAngle = (((targetAngle - currentCameraAngle + 540f) % 360f) - 180f);
            float blendAmount = isTurning ? 0.5f : 2.0f; // aforementioned slow during turns but fast when straight
            currentCameraAngle += shortestAngle * Gdx.graphics.getDeltaTime() * blendAmount;
        } else {
            if (!isTurning) {
                float shortestAngle = (((targetAngle - currentCameraAngle + 540f) % 360f) - 180f);
                currentCameraAngle += shortestAngle * Gdx.graphics.getDeltaTime() * lerpSpeed;
            } //"follow the car at all times" code, keeping ts just in case the other camera thingy goes wrong (update 09/06/25: apparently this now isnt "follow the car at all times", it just... makes the rotation faster?
        }

        float radians = (float)Math.toRadians(currentCameraAngle);

        float offsetDistance = 10f;
        float offsetX = (float)(Math.sin(radians) * offsetDistance);
        float offsetZ = (float)(Math.cos(radians) * offsetDistance);
        float cameraHeight = 5f;

        camera.position.set(box.getXPosition() - offsetX, cameraHeight, box.getZPosition() - offsetZ);

        camera.lookAt(box.getXPosition(), box.getYPosition() + 1f, box.getZPosition());
        camera.up.set(Vector3.Y);
        camera.update();

        prevRotation = carRotation; //store that shi every frame

    }


    @Override
    public void dispose() {
        modelBatch.dispose();
        map.dispose();
        box.dispose();
        for (int i = 0; i < walls.length; i++) {
            walls[i].dispose();
        }
    }

    public void reader() {
        String filePath = "assets/testing.txt";
        try (Scanner scanner = new Scanner(new File(filePath))) {
            int position = 0;
            while (scanner.hasNextLine()) {
                char space = '0', wall = '1', boost = '2', right = '3', left = '4'; // we currently have a system that spawns in blocks based on if there are 1s or 0s in a file. the number 1 spawns a block (wall) whilst 0 leaves a space. make it so that when R or L is detected in the file, the walls will now increase or decrease the Z value at where it spawns, so we can draw a track by using a plain text file with something like "11111r110001"
                for (char ch : scanner.nextLine().toCharArray()) {
                    if (ch == space) {
                        //System.out.println("Space in position: " + position);
                        filePos[position] = 0;
                        numOfSpaces += 1;
                    } else if (ch == wall) {
                        //System.out.println("Wall in position: " + position);
                        filePos[position] = 1;
                        numOfWalls += 1;
                    }
                    position++;
                    //System.out.println(ch);
                }
                position = 0;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }
}
