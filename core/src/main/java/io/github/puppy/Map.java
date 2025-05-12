package io.github.puppy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.ModelLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.loader.G3dModelLoader;
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.JsonReader;

public class Map {
    private Model map;
    private ModelInstance mapInstance;

    public Map() {
        ModelLoader loader = new ObjLoader();
        //map = loader.loadModel(Gdx.files.internal("assets/course.g3db"));
        map = new G3dModelLoader(new JsonReader()).loadModel(Gdx.files.internal("assets/course.g3dj"));
        mapInstance = new ModelInstance(map);
    }

    public ModelInstance getInstance() {
        return mapInstance;
    }

    public void dispose() {
        map.dispose();
    }

}
