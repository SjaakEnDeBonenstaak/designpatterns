package nl.dp1.fsm.model;

public abstract class AbstractFsmVisitor implements IFsmVisitor {

    @Override
    public void visit(InitialState state) {
        visitState(state);
    }

    @Override
    public void visit(SimpleState state) {
        visitState(state);
    }

    @Override
    public void visit(CompoundState state) {
        visitState(state);
        state.getChildren().forEach(child -> child.accept(this));
    }

    @Override
    public void visit(FinalState state) {
        visitState(state);
    }

    @Override
    public void visit(Transition transition) {}

    // Override for behaviour shared across all state types.
    // Adding a new state type only requires a new visit() override here;
    // subclasses that rely on visitState() need no changes.
    protected void visitState(State state) {}
}
