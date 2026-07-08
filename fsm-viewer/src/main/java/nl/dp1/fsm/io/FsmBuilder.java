package nl.dp1.fsm.io;

import nl.dp1.fsm.model.*;

import java.util.*;

public class FsmBuilder {
    private String name = "FSM";
    private final Map<String, State>      stateMap      = new LinkedHashMap<>();
    private final Map<String, Trigger>    triggerMap    = new LinkedHashMap<>();
    private final Map<String, Transition> transitionMap = new LinkedHashMap<>();
    private final List<String[]>          pendingEffects = new ArrayList<>();
    private final IStateFactory           factory;

    public FsmBuilder() {
        this(new StateFactory());
    }

    public FsmBuilder(IStateFactory factory) {
        this.factory = factory;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addState(String id, String parentId, String stateName, StateType type) {
        State state = factory.create(type, id, stateName);
        stateMap.put(id, state);
        if (parentId != null && !parentId.equals("_")) {
            State parent = stateMap.get(parentId);
            if (parent == null) {
                throw new ParseException("Parent state not found: " + parentId + " (for state " + id + ")");
            }
            if (!(parent instanceof CompoundState cs)) {
                throw new ParseException("Parent " + parentId + " is not a compound state");
            }
            cs.addChild(state);
        }
    }

    public void addTrigger(String id, String description) {
        triggerMap.put(id, new Trigger(id, description));
    }

    public void addAction(String ownerId, String description, ActionType type) {
        if (type == ActionType.TRANSITION) {
            pendingEffects.add(new String[]{ownerId, description});
            return;
        }
        State state = stateMap.get(ownerId);
        if (state == null) {
            throw new ParseException("State not found for action owner: " + ownerId);
        }
        Action action = new Action(ownerId, description, type);
        switch (type) {
            case ENTRY -> state.addEntryAction(action);
            case DO    -> state.addDoAction(action);
            case EXIT  -> state.addExitAction(action);
            default -> {}
        }
    }

    public void addTransition(String id, String srcId, String dstId, String triggerId, String guard) {
        State src = stateMap.get(srcId);
        State dst = stateMap.get(dstId);
        if (src == null) throw new ParseException("Source state not found: " + srcId);
        if (dst == null) throw new ParseException("Target state not found: " + dstId);

        Trigger trigger = null;
        if (triggerId != null && !triggerId.isEmpty()) {
            trigger = triggerMap.get(triggerId);
            if (trigger == null) throw new ParseException("Trigger not found: " + triggerId);
        }

        Transition t = new Transition(id, src, dst, trigger, guard);
        src.addOutgoingTransition(t);
        transitionMap.put(id, t);
    }

    public StateMachine build() {
        for (String[] pending : pendingEffects) {
            String ownerId = pending[0];
            String description = pending[1];
            Transition t = transitionMap.get(ownerId);
            if (t == null) throw new ParseException("Transition not found for effect owner: " + ownerId);
            t.setEffect(new Action(ownerId, description, ActionType.TRANSITION));
        }

        List<State> topLevel = new ArrayList<>();
        for (State s : stateMap.values()) {
            if (s.getParent() == null) {
                topLevel.add(s);
            }
        }

        return new StateMachine(name, topLevel, new ArrayList<>(triggerMap.values()));
    }
}
