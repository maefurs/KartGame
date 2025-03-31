package io.github.puppy;

import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;

public class Box {
    private Model box;
    private ModelInstance boxInstance;

    public Box() {
        ModelBuilder modelBuilder = new ModelBuilder();
        box = modelBuilder.createBox(2f, 2f, 2f,

            new Material(ColorAttribute.createDiffuse(Color.PINK)),

            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal

        );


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
}
