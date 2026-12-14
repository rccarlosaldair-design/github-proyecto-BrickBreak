package events;

import java.util.ArrayList;
import java.util.List;

public class CollisionSystem {

    private final List<CollisionObserver> observers;

    public CollisionSystem() {
        this.observers = new ArrayList<>();
    }

    public void addObserver(CollisionObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(CollisionObserver observer) {
        observers.remove(observer);
    }

    public void notifyCollision(CollisionEvent event) {
        for (CollisionObserver observer : observers) {
            observer.onCollision(event);
        }
    }
}