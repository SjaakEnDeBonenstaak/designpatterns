package nl.dp1.fsm.model;

public interface IFsmVisitor {
    void visit(InitialState state);
    void visit(SimpleState state);
    void visit(CompoundState state);
    void visit(FinalState state);
    void visit(Transition transition);
}
