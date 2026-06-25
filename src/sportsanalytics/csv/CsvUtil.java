package sportsanalytics.csv;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Minimal CSV reader/writer. Handles commas and double-quoted fields
 * (with embedded commas and escaped "" quotes). Newlines must not appear
 * inside fields.
 */
public class CsvUtil {

    public static final String DATA_DIR = "data";

    public static Path dataFile(String name) {
        try { Files.createDirectories(Paths.get(DATA_DIR)); }
        catch (IOException ignored) {}
        return Paths.get(DATA_DIR, name);
    }

    public static List<String[]> read(Path file) {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) return rows;
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                rows.add(parseLine(line));
            }
        } catch (IOException e) {
            System.err.println("CSV read error: " + e.getMessage());
        }
        return rows;
    }

    private static String[] parseLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQ) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"'); i++;
                    } else inQ = false;
                } else sb.append(ch);
            } else {
                if (ch == ',') { out.add(sb.toString()); sb.setLength(0); }
                else if (ch == '"' && sb.length() == 0) inQ = true;
                else sb.append(ch);
            }
        }
        out.add(sb.toString());
        return out.toArray(new String[0]);
    }

    public static void write(Path file, List<String[]> rows) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            try (BufferedWriter bw = Files.newBufferedWriter(file)) {
                for (String[] row : rows) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < row.length; i++) {
                        if (i > 0) sb.append(',');
                        sb.append(escape(row[i]));
                    }
                    sb.append('\n');
                    bw.write(sb.toString());
                }
            }
        } catch (IOException e) {
            System.err.println("CSV write error: " + e.getMessage());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        boolean needs = s.indexOf(',') >= 0 || s.indexOf('"') >= 0;
        if (!needs) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}