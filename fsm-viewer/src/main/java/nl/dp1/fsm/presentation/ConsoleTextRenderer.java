package nl.dp1.fsm.presentation;

import nl.dp1.fsm.model.*;

public class ConsoleTextRenderer implements IFsmRenderer, IFsmVisitor {
    private StringBuilder builder;
    private int indent;

    @Override
    public String render(StateMachine fsm) {
        builder = new StringBuilder();
        indent = 0;

        line("StateMachine: " + fsm.getName());
        indent++;

        for (State state : fsm.getTopLevelStates()) {
            state.accept(this);
        }

        if (!fsm.getAllTransitions().isEmpty()) {
            line("Transitions:");
            indent++;
            for (Transition t : fsm.getAllTransitions()) {
                t.accept(this);
            }
            indent--;
        }

        return builder.toString();
    }

    @Override
    public String render(IFsmElement element) {
        builder = new StringBuilder();
        indent = 0;
        element.accept(this);
        return builder.toString();
    }

    @Override
    public void visit(InitialState state) {
        line("[INITIAL] " + state.getName() + " (id: " + state.getId() + ")");
        renderOutgoingTransitions(state);
    }

    @Override
    public void visit(FinalState state) {
        line("[FINAL] " + state.getName() + " (id: " + state.getId() + ")");
    }

    @Override
    public void visit(SimpleState state) {
        line("[SIMPLE] " + state.getName() + " (id: " + state.getId() + ")");
        indent++;
        renderActions(state);
        indent--;
        renderOutgoingTransitions(state);
    }

    @Override
    public void visit(CompoundState state) {
        line("[COMPOUND] " + state.getName() + " (id: " + state.getId() + ")");
        indent++;
        renderActions(state);
        for (State child : state.getChildren()) {
            child.accept(this);
        }
        indent--;
        renderOutgoingTransitions(state);
    }

    @Override
    public void visit(Transition t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t.getId()).append(": ")
          .append(t.getSource().getId())
          .append(" --");

        if (t.getTrigger() != null) {
            sb.append("[").append(t.getTrigger().getDescription()).append("]");
        }
        if (t.hasGuard()) {
            sb.append("[").append(t.getGuard()).append("]");
        }
        if (t.getEffect() != null) {
            sb.append("{").append(t.getEffect().getDescription()).append("}");
        }

        sb.append("--> ").append(t.getTarget().getId());

        if (t.isSelfTransition()) sb.append(" (self)");

        line(sb.toString());
    }

    private void renderActions(State state) {
        for (Action a : state.getEntryActions()) line("Entry: " + a.getDescription());
        for (Action a : state.getDoActions())    line("Do: "    + a.getDescription());
        for (Action a : state.getExitActions())  line("Exit: "  + a.getDescription());
    }

    private void renderOutgoingTransitions(State state) {
        if (!state.getOutgoingTransitions().isEmpty()) {
            indent++;
            for (Transition t : state.getOutgoingTransitions()) {
                t.accept(this);
            }
            indent--;
        }
    }

    private void line(String text) {
        builder.append("  ".repeat(indent)).append(text).append("\n");
    }
}
