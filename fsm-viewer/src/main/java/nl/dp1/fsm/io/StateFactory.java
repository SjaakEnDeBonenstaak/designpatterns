package nl.dp1.fsm.io;

import nl.dp1.fsm.model.*;

public class StateFactory implements IStateFactory {

    @Override
    public State create(StateType type, String id, String name) {
        return switch (type) {
            case INITIAL  -> new InitialState(id, name);
            case SIMPLE   -> new SimpleState(id, name);
            case COMPOUND -> new CompoundState(id, name);
            case FINAL    -> new FinalState(id, name);
        };
    }
}
