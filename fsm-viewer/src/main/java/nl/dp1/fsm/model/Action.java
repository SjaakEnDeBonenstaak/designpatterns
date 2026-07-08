package nl.dp1.fsm.model;

public class Action {
    private final String ownerId;
    private final String description;
    private final ActionType type;

    public Action(String ownerId, String description, ActionType type) {
        this.ownerId = ownerId;
        this.description = description;
        this.type = type;
    }

    public String getOwnerId() { return ownerId; }
    public String getDescription() { return description; }
    public ActionType getType() { return type; }

    @Override
    public String toString() {
        return description;
    }
}
