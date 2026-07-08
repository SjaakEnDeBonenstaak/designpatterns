package nl.dp1.fsm.model;

public class InitialState extends State {

    public InitialState(String id, String name) {
        super(id, name);
    }

    @Override
    public String getLabel() { return "Initial"; }

    @Override
    public void accept(IFsmVisitor visitor) {
        visitor.visit(this);
    }
}
