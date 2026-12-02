package engine.entity.factory;

import engine.entity.Entity;

public interface EntityFactory<T extends Entity> {
    T create();
}