package io.github.puppy;

import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;

public class Box {
    private Model box;
    private ModelInstance boxInstance;
    private float width = 4.0f, height = 1.0f, depth = 2.0f;

    public Box() {
        ModelBuilder modelBuilder = new ModelBuilder();
        box = modelBuilder.createBox(width, height, depth, new Material(ColorAttribute.createDiffuse(Color.DARK_GRAY)), VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        boxInstance = new ModelInstance(box,0,0,0);   //boxInstance = new ModelInstance(box,0,0,0);
    }

    public ModelInstance getInstance() {
        return boxInstance;
    }

    public void dispose() {
        box.dispose();
    }

    public void translate(float x, float y, float z) {
        boxInstance.transform.translate(x, y, z);
    }

    public void rotate(Vector3 axis, float degrees) {
        boxInstance.transform.rotate(axis, degrees);
    }


    public Vector3 getPosition() {
        Vector3 position = boxInstance.transform.getTranslation(Vector3.X);
        return position;
    }

    public float getXPosition() {
        Vector3 position = boxInstance.transform.getTranslation(Vector3.X);
        float XPosition = position.x;
        return XPosition;
    }
    public float getYPosition() {
        Vector3 position = boxInstance.transform.getTranslation(Vector3.X);
        float YPosition = position.y;
        return YPosition;
    }
    public float getZPosition() {
        Vector3 position = boxInstance.transform.getTranslation(Vector3.X);
        float ZPosition = position.z;
        return ZPosition;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getDepth() {
        return depth;
    }
}
