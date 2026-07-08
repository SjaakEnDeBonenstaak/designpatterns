package nl.dp1.fsm.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextFileFsmReader implements IFsmReader {

    @Override
    public List<String> readDefinitions(String path) {
        String content;
        try {
            content = Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new ParseException("Cannot read file: " + path + " — " + e.getMessage());
        }
        return splitIntoDefinitions(content);
    }

    List<String> readDefinitionsFromString(String content) {
        return splitIntoDefinitions(content);
    }

    private List<String> splitIntoDefinitions(String content) {
        StringBuilder stripped = new StringBuilder();
        for (String line : content.lines().toList()) {
            int hashIdx = indexOfCommentChar(line);
            String cleaned = (hashIdx >= 0) ? line.substring(0, hashIdx) : line;
            stripped.append(cleaned).append(' ');
        }

        List<String> definitions = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;

        for (char c : stripped.toString().toCharArray()) {
            if (c == '"') {
                inQuote = !inQuote;
                current.append(c);
            } else if (c == ';' && !inQuote) {
                String def = current.toString().trim();
                if (!def.isBlank()) {
                    definitions.add(def);
                }
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        return definitions;
    }

    private int indexOfCommentChar(String line) {
        boolean inQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') inQuote = !inQuote;
            else if (c == '#' && !inQuote) return i;
        }
        return -1;
    }
}
