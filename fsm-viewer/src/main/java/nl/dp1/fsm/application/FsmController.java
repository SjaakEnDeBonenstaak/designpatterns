package nl.dp1.fsm.application;

import nl.dp1.fsm.io.FsmParser;
import nl.dp1.fsm.model.IFsmElement;
import nl.dp1.fsm.model.StateMachine;
import nl.dp1.fsm.presentation.IFsmRenderer;
import nl.dp1.fsm.validation.FsmValidator;
import nl.dp1.fsm.validation.ValidationError;

import java.util.List;

public class FsmController {
    private final FsmParser    parser;
    private final FsmValidator validator;
    private       IFsmRenderer renderer;

    public FsmController(FsmParser parser, FsmValidator validator, IFsmRenderer renderer) {
        this.parser    = parser;
        this.validator = validator;
        this.renderer  = renderer;
    }

    public void setRenderer(IFsmRenderer renderer) {
        this.renderer = renderer;
    }

    public StateMachine load(String path) {
        StateMachine fsm = parser.parse(path);
        List<ValidationError> errors = validator.validateAll(fsm);
        if (!errors.isEmpty()) {
            System.out.println("Validatiefouten gevonden:");
            for (ValidationError e : errors) {
                System.out.println("  - " + e);
            }
            return null;
        }
        return fsm;
    }

    public void showDiagram(StateMachine fsm) {
        System.out.print(renderer.render(fsm));
    }

    public void showElement(IFsmElement element) {
        System.out.print(renderer.render(element));
    }

    public void loadAndShow(String path) {
        StateMachine fsm = load(path);
        if (fsm != null) showDiagram(fsm);
    }
}
