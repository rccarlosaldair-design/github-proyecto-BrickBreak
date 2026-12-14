package events;

public record CollisionEvent(CollisionType type, Object first, Object second) {
}