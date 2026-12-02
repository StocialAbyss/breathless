package engine.entity.factory;

import java.util.HashMap;
import java.util.Map;

import engine.entity.Entity;

public class EntityFactoryRegistry {

    private final Map<String, EntityFactory<? extends Entity>> factories = new HashMap<>();

    public void registerFactory(String key, EntityFactory<? extends Entity> factory) {
        if (key == null || factory == null) return;
        factories.put(key.toUpperCase(), factory);
    }

    public EntityFactory<? extends Entity> getFactory(String key) {
        if (key == null) return null;
        return factories.get(key.toUpperCase());
    }
}