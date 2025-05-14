package io.github.puppy;

import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;

public class Wall {
    private Model wall;
    private ModelInstance wallInstance;
    private int XVal, ZVal;

    public Wall() {
        ModelBuilder modelBuilder = new ModelBuilder();
        wall = modelBuilder.createBox(2f, 2f, 2f,

            new Material(ColorAttribute.createDiffuse(Color.WHITE)),

            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal

        );
        wallInstance = new ModelInstance(wall,0,0,-5);   //boxInstance = new ModelInstance(box,0,0,0);
    }

    public ModelInstance getInstance() {
        return wallInstance;
    }

    public void dispose() {
        wall.dispose();
    }

    public void translate(float x, float y, float z) {
        wallInstance.transform.translate(x, y, z);
    }

    public void rotate(Vector3 axis, float degrees) {
        wallInstance.transform.rotate(axis, degrees);
    }


    public Vector3 getPosition() {
        Vector3 position = wallInstance.transform.getTranslation(Vector3.X);
        return position;
    }

    public float getXPosition() {
        Vector3 position = wallInstance.transform.getTranslation(Vector3.X);
        float XPosition = position.x;
        return XPosition;
    }
    public float getYPosition() {
        Vector3 position = wallInstance.transform.getTranslation(Vector3.X);
        float YPosition = position.y;
        return YPosition;
    }
    public float getZPosition() {
        Vector3 position = wallInstance.transform.getTranslation(Vector3.X);
        float ZPosition = position.z;
        return ZPosition;
    }

    public int getXVal() {
        return XVal;
    }

    public void setXVal(int XVal) {
        this.XVal = XVal;
    }

    public int getZVal() {
        return ZVal;
    }

    public void setZVal(int ZVal) {
        this.ZVal = ZVal;
    }
}
