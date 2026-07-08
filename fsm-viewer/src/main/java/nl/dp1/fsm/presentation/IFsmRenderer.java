package nl.dp1.fsm.presentation;

import nl.dp1.fsm.model.IFsmElement;
import nl.dp1.fsm.model.StateMachine;

public interface IFsmRenderer {
    String render(StateMachine fsm);
    String render(IFsmElement element);
}
