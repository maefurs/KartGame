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

    private Model box;

    private ModelInstance boxInstance;

    private Environment environment;

    public CameraInputController camController;
    public float XVal = 0, YVal = 0, ZVal = 0, YSpeed = 0;
    boolean isJumping = false;



    @Override

    public void create() {

        camera = new PerspectiveCamera(

            67,

            Gdx.graphics.getWidth(),

            Gdx.graphics.getHeight());


        camera.position.set(-10f,10f,0f);

        camera.lookAt(0f,0f,0f);

        camera.projection.set(camera.projection);


        camera.near = 0.1f;

        camera.far = 300.0f;



        modelBatch = new ModelBatch();

        ModelBuilder modelBuilder = new ModelBuilder();



        box = modelBuilder.createBox(2f, 2f, 2f,

            new Material(ColorAttribute.createDiffuse(Color.PINK)),

            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal

        );




        boxInstance = new ModelInstance(box,0,0,0);   //boxInstance = new ModelInstance(box,0,0,0);




        environment = new Environment();

        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f));

        camController = new CameraInputController(camera); //pan camera with left mouse down + mouse movement
        Gdx.input.setInputProcessor(camController);

    }



    @Override

    public void dispose() {

        modelBatch.dispose();

        box.dispose();

    }



    @Override

    public void render() {

        Gdx.graphics.setTitle("X: " + XVal + " Y: " + YVal + " Z: " + ZVal + " YSpeed: " + YSpeed);

        //movement test
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            boxInstance.transform.translate(4/60f, 0, 0);
            XVal += 4/60f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            boxInstance.transform.translate(-4/60f, 0, 0);
            XVal -= 4/60f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            boxInstance.transform.translate(0, 0, -4/60f);
            ZVal -= 4/60f;;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            boxInstance.transform.translate(0, 0, 4/60f);
            ZVal += 4/60f;
        }

        //jump physics !! !! !! !! !! !! !! !! !! !! !!

        float groundHeight = 0;
        if (Gdx.input.isKeyPressed((Input.Keys.SPACE)) && !isJumping) {
            isJumping = true;
            YSpeed = 4;
        }
        if (isJumping && YVal >= groundHeight) {
            YSpeed -= 1;
        }
        if (YVal + YSpeed >= groundHeight) {
            YVal += YSpeed;
            boxInstance.transform.translate(0,YSpeed,0);
        } else if (YVal + YSpeed < groundHeight) {
            isJumping = false;
        }

        //jump physics end !! !! !! !! !! !! !! !! !! !! !!


        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        Gdx.gl.glClearColor(1, 1, 1, 1);

        Gdx.gl.glClear(Gdx.gl20.GL_COLOR_BUFFER_BIT | Gdx.gl20.GL_DEPTH_BUFFER_BIT);




        //camera.rotateAround(Vector3.Zero, new Vector3(0,1,0),1f);


        camera.update();




        modelBatch.begin(camera);

        modelBatch.render(boxInstance, environment);

        modelBatch.end();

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
