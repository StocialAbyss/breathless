package engine.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class EntityManager {

    private final List<Entity> entities = new ArrayList<>();

    public void addEntity(Entity entity) {
        if (entity == null) return;
        entities.add(entity);
    }

    public boolean removeEntity(Entity entity) {
        if (entity == null) return false;
        return entities.remove(entity);
    }

    public Entity getById(int id) {
        for (Entity e : entities) {
            if (e != null && e.getId() == id) return e;
        }
        return null;
    }

    public List<Entity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    public List<Entity> getActiveEntities() {
        List<Entity> active = new ArrayList<>();
        for (Entity e : entities) {
            if (e != null && e.isActive()) active.add(e);
        }
        return active;
    }

    public void purgeInactive() {
        Iterator<Entity> it = entities.iterator();
        while (it.hasNext()) {
            Entity e = it.next();
            if (e == null || !e.isActive()) it.remove();
        }
    }

    public void clear() {
        entities.clear();
    }

    public int size() {
        return entities.size();
    }
}
