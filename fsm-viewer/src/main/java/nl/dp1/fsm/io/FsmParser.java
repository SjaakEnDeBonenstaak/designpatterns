package nl.dp1.fsm.io;

import nl.dp1.fsm.model.*;

import java.util.ArrayList;
import java.util.List;

public class FsmParser {
    private final IFsmReader reader;

    public FsmParser(IFsmReader reader) {
        this.reader = reader;
    }

    public StateMachine parse(String path) {
        List<String> definitions = reader.readDefinitions(path);
        FsmBuilder builder = new FsmBuilder();
        builder.setName(path);

        for (String def : definitions) {
            List<String> tokens = tokenize(def);
            if (tokens.isEmpty()) continue;

            String keyword = tokens.get(0).toUpperCase();
            switch (keyword) {
                case "STATE"      -> parseState(tokens, builder);
                case "TRIGGER"    -> parseTrigger(tokens, builder);
                case "ACTION"     -> parseAction(tokens, builder);
                case "TRANSITION" -> parseTransition(tokens, builder);
                default -> throw new ParseException("Unknown keyword: " + keyword);
            }
        }

        return builder.build();
    }

    private void parseState(List<String> tokens, FsmBuilder builder) {
        // verwacht formaat: STATE <id> <parent|_> "<naam>" : <TYPE>
        if (tokens.size() < 6) throw new ParseException("Invalid STATE definition: " + tokens);
        String id       = tokens.get(1);
        String parentId = tokens.get(2);
        String name     = unquote(tokens.get(3));
        String typeStr  = tokens.get(5); // index 4 is de ":" separator
        StateType type;
        try {
            type = StateType.valueOf(typeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ParseException("Unknown state type: " + typeStr);
        }
        builder.addState(id, parentId, name, type);
    }

    private void parseTrigger(List<String> tokens, FsmBuilder builder) {
        if (tokens.size() < 3) throw new ParseException("Invalid TRIGGER definition: " + tokens);
        builder.addTrigger(tokens.get(1), unquote(tokens.get(2)));
    }

    private void parseAction(List<String> tokens, FsmBuilder builder) {
        if (tokens.size() < 5) throw new ParseException("Invalid ACTION definition: " + tokens);
        String ownerId     = tokens.get(1);
        String description = unquote(tokens.get(2));
        String typeStr     = tokens.get(4); // index 3 is de ":" separator
        ActionType type = switch (typeStr.toUpperCase()) {
            case "ENTRY_ACTION"      -> ActionType.ENTRY;
            case "DO_ACTION"         -> ActionType.DO;
            case "EXIT_ACTION"       -> ActionType.EXIT;
            case "TRANSITION_ACTION" -> ActionType.TRANSITION;
            default -> throw new ParseException("Unknown action type: " + typeStr);
        };
        builder.addAction(ownerId, description, type);
    }

    private void parseTransition(List<String> tokens, FsmBuilder builder) {
        if (tokens.size() < 5) throw new ParseException("Invalid TRANSITION definition: " + tokens);
        String id    = tokens.get(1);
        String srcId = tokens.get(2);
        if (!tokens.get(3).equals("->")) throw new ParseException("Expected '->' in TRANSITION: " + tokens);
        String dstId = tokens.get(4);

        String triggerId = null;
        String guard     = "";

        int idx = 5;
        if (idx < tokens.size()) {
            String next = tokens.get(idx);
            // een niet-geciteerd token na het doel is een trigger-id
            if (!isQuoted(next)) {
                triggerId = next;
                idx++;
            }
        }
        if (idx < tokens.size()) {
            guard = unquote(tokens.get(idx));
        }

        builder.addTransition(id, srcId, dstId, triggerId, guard);
    }

    // geciteerde strings blijven met aanhalingstekens zodat de parser ze kan onderscheiden van ids
    List<String> tokenize(String definition) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;

        for (int i = 0; i < definition.length(); i++) {
            char c = definition.charAt(i);
            if (c == '"') {
                if (inQuote) {
                    current.append(c);
                    tokens.add(current.toString());
                    current = new StringBuilder();
                    inQuote = false;
                } else {
                    inQuote = true;
                    current.append(c);
                }
            } else if (Character.isWhitespace(c) && !inQuote) {
                if (!current.isEmpty()) {
                    tokens.add(current.toString());
                    current = new StringBuilder();
                }
            } else {
                current.append(c);
            }
        }
        if (!current.isEmpty()) tokens.add(current.toString());
        return tokens;
    }

    private boolean isQuoted(String token) {
        return token.startsWith("\"");
    }

    private String unquote(String token) {
        if (token.startsWith("\"") && token.endsWith("\"") && token.length() >= 2) {
            return token.substring(1, token.length() - 1);
        }
        return token;
    }
}
