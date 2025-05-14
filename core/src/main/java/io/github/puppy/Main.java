package io.github.puppy;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import javax.swing.text.AttributeSet;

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

    @Override
    public void create() {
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
        walls = new Wall[32];
        for (int i = 0; i < walls.length; i++) {
            walls[i] = new Wall();
            walls[i].setXVal(i);
            walls[i].setZVal(0);
            if (i > 5) {
                walls[i].setXVal(5);
                walls[i].setZVal(i-5);
                if (i > 10) {
                    walls[i].setXVal(i-5);
                    walls[i].setZVal(5);
                }
            }
            walls[i].translate(grid.getXVal(walls[i].getXVal()), 0,grid.getZVal(walls[i].getZVal()));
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

        modelBatch.end();
    }

    public void updateCamera() {
        boolean blend = true; //blend = true will keep rotating towards targetAngle, but turn fast when car is straight.. i had to learn how to use linear interpolation for this shit grrrr
        float carRotation = movement.getRotation();
        float targetAngle = (carRotation + 90f) % 360f;
        boolean isTurning = Math.abs(carRotation - prevRotation) > 0.5f;
        if (blend) {
            float shortestAngle = (((targetAngle - currentCameraAngle + 540f) % 360f) - 180f);
            float blendAmount = isTurning ? 0.5f : 2.0f; // aforementioned slow during turns but fast when straight
            currentCameraAngle += shortestAngle * Gdx.graphics.getDeltaTime() * blendAmount;
        } else {
            if (!isTurning) {
                float shortestAngle = (((targetAngle - currentCameraAngle + 540f) % 360f) - 180f);
                currentCameraAngle += shortestAngle * Gdx.graphics.getDeltaTime() * lerpSpeed;
            } //shitty "follow the car at all times" code, keeping ts just in case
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
