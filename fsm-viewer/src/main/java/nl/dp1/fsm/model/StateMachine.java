package nl.dp1.fsm.model;

import java.util.ArrayList;
import java.util.List;

public class StateMachine {
    private final String name;
    private final List<State> topLevelStates;
    private final List<Trigger> triggers;

    public StateMachine(String name, List<State> topLevelStates, List<Trigger> triggers) {
        this.name = name;
        this.topLevelStates = List.copyOf(topLevelStates);
        this.triggers = List.copyOf(triggers);
    }

    public String getName() { return name; }
    public List<State> getTopLevelStates() { return topLevelStates; }
    public List<Trigger> getTriggers() { return triggers; }

    public List<State> getAllStates() {
        List<State> all = new ArrayList<>();
        for (State s : topLevelStates) {
            collectStates(s, all);
        }
        return all;
    }

    private void collectStates(State state, List<State> acc) {
        acc.add(state);
        if (state instanceof CompoundState cs) {
            for (State child : cs.getChildren()) {
                collectStates(child, acc);
            }
        }
    }

    public List<Transition> getAllTransitions() {
        List<Transition> all = new ArrayList<>();
        for (State s : getAllStates()) {
            all.addAll(s.getOutgoingTransitions());
        }
        return all;
    }
}
