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
    private Movement movement;
    float currentCameraAngle = 0f;
    float previousRotation = 0f;
    float lerpSpeed = 2f;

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
        modelBatch.render(map.getInstance(), environment);
        modelBatch.end();
    }

    public void updateCameraOld() {
        float behindDegrees = (movement.getRotation() + 90f) % 360f;
        float radians = (float)Math.toRadians(behindDegrees);
        float offsetDistance = 10f;
        float offsetX = (float)(Math.sin(radians) * offsetDistance);
        float offsetZ = (float)(Math.cos(radians) * offsetDistance);
        float cameraHeight = 5f;
        camera.position.set(
            box.getXPosition() - offsetX,
            cameraHeight,
            box.getZPosition() - offsetZ
        );
        camera.lookAt(box.getXPosition(), box.getYPosition() + 1f, box.getZPosition());
        camera.up.set(Vector3.Y);
    }

    public void updateCamera() {
        float carRotation = movement.getRotation(); // 0–360
        float targetAngle = (carRotation + 90f) % 360f;

        boolean isTurning = Math.abs(carRotation - previousRotation) > 0.5f;
        if (!isTurning) {
            float shortestAngle = (((targetAngle - currentCameraAngle + 540f) % 360f) - 180f);
            currentCameraAngle += shortestAngle * Gdx.graphics.getDeltaTime() * lerpSpeed;
        } //rotate only when the car isnt B)

        float radians = (float)Math.toRadians(currentCameraAngle);

        float offsetDistance = 10f;
        float offsetX = (float)(Math.sin(radians) * offsetDistance);
        float offsetZ = (float)(Math.cos(radians) * offsetDistance);
        float cameraHeight = 5f;

        camera.position.set(
            box.getXPosition() - offsetX,
            cameraHeight,
            box.getZPosition() - offsetZ
        );

        camera.lookAt(box.getXPosition(), box.getYPosition() + 1f, box.getZPosition());
        camera.up.set(Vector3.Y);
        camera.update();

        previousRotation = carRotation; //store that shi every frame
    }


    @Override
    public void dispose() {
        modelBatch.dispose();
        map.dispose();
        box.dispose();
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
