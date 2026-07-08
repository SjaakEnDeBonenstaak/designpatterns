package nl.dp1.fsm.model;

import java.util.ArrayList;
import java.util.List;

public class CompoundState extends State {
    private final List<State> children = new ArrayList<>();

    public CompoundState(String id, String name) {
        super(id, name);
    }

    public void addChild(State state) {
        children.add(state);
        state.setParent(this);
    }

    public List<State> getChildren() {
        return List.copyOf(children);
    }

    @Override
    public String getLabel() { return "Compound"; }

    @Override
    public void accept(IFsmVisitor visitor) {
        visitor.visit(this);
    }
}
