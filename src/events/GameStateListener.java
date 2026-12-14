package events;

import enums.State;

public interface GameStateListener {
    void onStateChanged(State state);
}