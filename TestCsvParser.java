import java.io.File;
import java.nio.file.Files;
import java.util.*;

public class TestCsvParser {
    public static void main(String[] args) throws Exception {
        String content = new String(Files.readAllBytes(new File("d:/du/code/knowledge/theories.csv").toPath()), "UTF-8");
        
        List<List<String>> records = parseCsvRecords(content);
        System.out.println("Parsed " + records.size() + " records.");
        if (records.size() > 1) {
            System.out.println("First record fields count: " + records.get(1).size());
            System.out.println("First record Title: " + records.get(1).get(0));
            System.out.println("First record Tag: " + (records.get(1).size() >= 3 ? records.get(1).get(2) : "None"));
        }
    }

    private static List<List<String>> parseCsvRecords(String content) {
        List<List<String>> records = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        List<String> currentRecord = new ArrayList<>();
        boolean inQuotes = false;

        int i = 0;
        while (i < content.length()) {
            char ch = content.charAt(i);

            if (ch == '"' && !inQuotes) {
                inQuotes = true;
            } else if (ch == '"' && inQuotes) {
                if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                    currentField.append('"');
                    i++;
                } else {
                    inQuotes = false;
                }
            } else if (ch == ',' && !inQuotes) {
                currentRecord.add(currentField.toString());
                currentField.setLength(0);
            } else if ((ch == '\r' || ch == '\n') && !inQuotes) {
                if (ch == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                    i++;
                }
                currentRecord.add(currentField.toString());
                currentField.setLength(0);
                boolean hasContent = false;
                for (String s : currentRecord) { if (!s.trim().isEmpty()) { hasContent = true; break; } }
                if (hasContent) {
                    records.add(new ArrayList<>(currentRecord));
                }
                currentRecord.clear();
            } else if (ch == '\n' && inQuotes) {
                currentField.append('\n');
            } else {
                currentField.append(ch);
            }
            i++;
        }

        if (currentField.length() > 0 || !currentRecord.isEmpty()) {
            currentRecord.add(currentField.toString());
            boolean hasContent = false;
            for (String s : currentRecord) { if (!s.trim().isEmpty()) { hasContent = true; break; } }
            if (hasContent) {
                records.add(new ArrayList<>(currentRecord));
            }
        }
        return records;
    }
}
