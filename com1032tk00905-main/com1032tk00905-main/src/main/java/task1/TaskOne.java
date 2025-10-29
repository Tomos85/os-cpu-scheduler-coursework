package task1;

import java.util.*;
import java.io.*;

public class TaskOne {
    
    // store all the output in this ArrayList for testing purposes
    private static final List<String> bufferOutput = new ArrayList<>();
    
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            TaskOne taskA = new TaskOne();
            
            System.out.println("Enter commands: cat, sort, uniq, wc or | ");
            while (true) {
                System.out.print(">> ");
                String input = scanner.nextLine().trim();
                try {
                    taskA.executeCommands(input);
                    bufferOutput.forEach(System.out::println);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                } finally {
                    bufferOutput.clear();
                }
            }
        }
    }
    
    // =================== EXECUTE COMMANDS ===================
    public void executeCommands(String inputString) {
        if (inputString.isEmpty()) return;

        String[] parts = inputString.split("\\|");

        List<String> intermediateResult = null;

        for (String commandPart : parts) {
            String[] tokens = commandPart.trim().split("\\s+");
            String command = tokens[0];

            // ========== CAT ==========
            if (command.equals("cat")) {
                if (tokens.length != 2) {
                    throw new IllegalArgumentException("Missing filename");
                }
                String filename = tokens[1];
                intermediateResult = handleCat(filename);

            // ========== WC ==========
            } else if (command.equals("wc")) {
                boolean onlyLineCount = false;
                String filename = "";

                if (tokens.length >= 2 && tokens[1].equals("-l")) {
                    onlyLineCount = true;
                    if (tokens.length == 3) {
                        filename = tokens[2];
                        intermediateResult = handleWc(filename, onlyLineCount, null);
                    } else {
                        if (intermediateResult == null) {
                            throw new IllegalArgumentException("Missing input for wc -l");
                        }
                        intermediateResult = handleWc(null, onlyLineCount, intermediateResult);
                    }
                } else if (tokens.length == 2) {
                    filename = tokens[1];
                    intermediateResult = handleWc(filename, false, null);
                } else if (tokens.length == 1) {
                    if (intermediateResult == null) {
                        throw new IllegalArgumentException("Missing input for wc");
                    }
                    intermediateResult = handleWc(null, false, intermediateResult);
                } else {
                    throw new IllegalArgumentException("Invalid wc command format");
                }

            // ========== SORT ==========
            } else if (command.equals("sort")) {
                if (tokens.length == 2) {
                    String filename = tokens[1];
                    intermediateResult = handleSort(filename, null);
                } else {
                    if (intermediateResult == null) {
                        throw new IllegalArgumentException("Missing input for sort");
                    }
                    intermediateResult = handleSort(null, intermediateResult);
                }

            // ========== UNIQ ==========
            } else if (command.equals("uniq")) {
                if (tokens.length == 2) {
                    String filename = tokens[1];
                    intermediateResult = handleUniq(filename, null);
                } else {
                    if (intermediateResult == null) {
                        throw new IllegalArgumentException("Missing input for uniq");
                    }
                    intermediateResult = handleUniq(null, intermediateResult);
                }

            // ========== INVALID ==========
            } else {
                throw new IllegalArgumentException("Invalid command " + command);
            }
        }

        // Print final output
        if (intermediateResult != null) {
            bufferOutput.addAll(intermediateResult);
        }
    }

    // =================== CAT ===================
    public List<String> handleCat(String filename) {
        List<String> result = new ArrayList<>();
        File file = new File(filename);

        if (!file.exists()) {
            throw new IllegalArgumentException("Invalid file " + filename);
        }

        if (file.isDirectory()) {
            throw new IllegalArgumentException(filename + " is a directory");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                result.add(line);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading file: " + filename);
        }
        return result;
    }

    // =================== WC ===================
    public List<String> handleWc(String filename, boolean onlyLineCount, List<String> inputLines) {
        List<String> lines = new ArrayList<>();

        if (filename != null) {
            File file = new File(filename);

            if (!file.exists()) {
                throw new IllegalArgumentException("Invalid file " + filename);
            }

            if (file.isDirectory()) {
                throw new IllegalArgumentException(filename + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("Error reading file: " + filename);
            }

        } else {
            lines.addAll(inputLines);
        }

        int lineCount = lines.size();
        int wordCount = 0;
        int byteCount = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);

            if (!line.trim().isEmpty()) {
                wordCount += line.trim().split("\\s+").length;
            }

            byteCount += line.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            if (i < lines.size() - 1) {
                byteCount += 1;
            }
        }

        if (onlyLineCount) {
            bufferOutput.add(String.valueOf(lineCount));
        } else {
            bufferOutput.add(lineCount + " " + wordCount + " " + byteCount);
        }

        return null; // wc doesn't pass output forward
    }

    // =================== SORT ===================
    public List<String> handleSort(String filename, List<String> inputLines) {
        List<String> lines = new ArrayList<>();

        if (filename != null) {
            File file = new File(filename);

            if (!file.exists()) {
                throw new IllegalArgumentException("Invalid file " + filename);
            }

            if (file.isDirectory()) {
                throw new IllegalArgumentException(filename + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("Error reading file: " + filename);
            }
        } else {
            lines.addAll(inputLines);
        }

        Collections.sort(lines);
        return lines;
    }

    // =================== UNIQ ===================
    public List<String> handleUniq(String filename, List<String> inputLines) {
        List<String> lines = new ArrayList<>();

        if (filename != null) {
            File file = new File(filename);

            if (!file.exists()) {
                throw new IllegalArgumentException("Invalid file " + filename);
            }

            if (file.isDirectory()) {
                throw new IllegalArgumentException(filename + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("Error reading file: " + filename);
            }
        } else {
            lines.addAll(inputLines);
        }

        List<String> result = new ArrayList<>();
        String prev = null;
        for (String line : lines) {
            if (!line.equals(prev)) {
                result.add(line);
            }
            prev = line;
        }
        return result;
    }

    // =================== TESTING SUPPORT ===================
    public List<String> getCommandOutput() {
        return new ArrayList<>(bufferOutput);
    }
}
