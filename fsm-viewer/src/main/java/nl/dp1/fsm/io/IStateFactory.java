package nl.dp1.fsm.io;

import nl.dp1.fsm.model.State;
import nl.dp1.fsm.model.StateType;

public interface IStateFactory {
    State create(StateType type, String id, String name);
}
