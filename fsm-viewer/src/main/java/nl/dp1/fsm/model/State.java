package nl.dp1.fsm.model;

import java.util.ArrayList;
import java.util.List;

public abstract class State implements IFsmElement {
    private final String id;
    private final String name;
    private CompoundState parent;
    private final List<Transition> outgoingTransitions = new ArrayList<>();
    private final List<Action> entryActions = new ArrayList<>();
    private final List<Action> doActions    = new ArrayList<>();
    private final List<Action> exitActions  = new ArrayList<>();

    protected State(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public CompoundState getParent() { return parent; }
    public void setParent(CompoundState parent) { this.parent = parent; }

    public List<Transition> getOutgoingTransitions() { return List.copyOf(outgoingTransitions); }
    public void addOutgoingTransition(Transition t)  { outgoingTransitions.add(t); }

    public void addEntryAction(Action a) { entryActions.add(a); }
    public void addDoAction(Action a)    { doActions.add(a); }
    public void addExitAction(Action a)  { exitActions.add(a); }

    public List<Action> getEntryActions() { return List.copyOf(entryActions); }
    public List<Action> getDoActions()    { return List.copyOf(doActions); }
    public List<Action> getExitActions()  { return List.copyOf(exitActions); }

    public abstract String getLabel();

    @Override
    public abstract void accept(IFsmVisitor visitor);
}
