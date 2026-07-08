package nl.dp1.fsm.model;

public class FinalState extends State {

    public FinalState(String id, String name) {
        super(id, name);
    }

    @Override
    public String getLabel() { return "Final"; }

    @Override
    public void accept(IFsmVisitor visitor) {
        visitor.visit(this);
    }
}
