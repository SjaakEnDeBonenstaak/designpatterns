package nl.dp1.fsm.model;

public class Transition implements IFsmElement {
    private final String id;
    private final State source;
    private final State target;
    private final Trigger trigger;
    private final String guard;
    private Action effect;

    public Transition(String id, State source, State target, Trigger trigger, String guard) {
        this.id = id;
        this.source = source;
        this.target = target;
        this.trigger = trigger;
        this.guard = guard;
    }

    public String getId() { return id; }
    public State getSource() { return source; }
    public State getTarget() { return target; }
    public Trigger getTrigger() { return trigger; }
    public String getGuard() { return guard; }
    public Action getEffect() { return effect; }
    public void setEffect(Action effect) { this.effect = effect; }

    public boolean isSelfTransition() { return source == target; }
    public boolean isAutomatic()      { return trigger == null; }
    public boolean hasGuard()         { return guard != null && !guard.isEmpty(); }

    @Override
    public void accept(IFsmVisitor visitor) {
        visitor.visit(this);
    }
}
