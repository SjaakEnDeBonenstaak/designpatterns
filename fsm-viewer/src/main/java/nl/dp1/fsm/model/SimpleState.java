package nl.dp1.fsm.model;

public class SimpleState extends State {

    public SimpleState(String id, String name) {
        super(id, name);
    }

    @Override
    public String getLabel() { return "Simple"; }

    @Override
    public void accept(IFsmVisitor visitor) {
        visitor.visit(this);
    }
}
