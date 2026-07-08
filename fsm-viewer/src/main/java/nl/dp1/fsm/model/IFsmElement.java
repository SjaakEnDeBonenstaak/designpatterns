package nl.dp1.fsm.model;

public interface IFsmElement {
    void accept(IFsmVisitor visitor);
}
