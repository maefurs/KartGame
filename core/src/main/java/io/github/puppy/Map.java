package io.github.puppy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.ModelLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.loader.G3dModelLoader;
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.utils.JsonReader;

public class Map {
    private Model map;
    private ModelInstance mapInstance;

    public Map() {
        ModelBuilder modelBuilder = new ModelBuilder();

        ModelLoader loader = new ObjLoader();
        map = loader.loadModel(Gdx.files.internal("Track2/track2.obj"));
        mapInstance = new ModelInstance(map, 0, -0.5f, 0);
    }

    public ModelInstance getInstance() {
        return mapInstance;
    }

    public void dispose() {
        map.dispose();
    }
}
