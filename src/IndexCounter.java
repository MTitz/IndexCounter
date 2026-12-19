import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.TreeMap;

public class IndexCounter {
    private static int maxLength = 45;

    private static boolean verbose = false;
    private static boolean silent  = false;

    private static Map<Pair<String, String>, Integer> indexEntries = new TreeMap<>();

    private static void showHelp()
    {
        System.out.println("IndexCounter --help shows this information.");
        System.out.println("IndexCounter [OPTIONS...] file");
        System.out.println(" -m [number]        sets maximum length of page numbers part in a line, default " + maxLength);
        System.out.println(" -s    --silent     gives no progress output");
        System.out.println(" -v    --verbose    gives additional output");
    }

    private static void processIdxLine(String line) {
        if (line.startsWith("\\indexentry")) {
            int open1 = line.indexOf('{');
            int close1 = line.indexOf('}', open1);
            if (open1 > 0 && close1 > 0) {
                int open2 = line.indexOf('{', close1);
                int close2 = line.indexOf('}', open2);
                if (open2 > 0 && close2 > 0) {
                    String entry = line.substring(open1 + 1, close1);
                    String page  = line.substring(open2 + 1, close2);
                    if (verbose) {
                        System.err.println("  got index entry '" + entry + "' for page number " + page);
                    }
                    Pair<String, String> key = new Pair<String, String>(entry, page);
                    if (indexEntries.containsKey(key)) {
                        indexEntries.put(key, indexEntries.get(key) + 1);
                    } else {
                        indexEntries.put(key, 1);
                    }
                }
            }
        }
    }

    public static boolean readIdxFile(String filename) {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(filename), StandardCharsets.UTF_8)) {
            if (!silent) {
                System.err.println();
                System.err.println("Reading in file " + filename);
            }
            while (br.ready()) {
                String line = br.readLine();
                processIdxLine(line);
            }
            br.close();
        }
        catch (NoSuchFileException e) {
            System.err.println("File " + filename + " does not exist.");
            return false;
        }
        catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public static boolean checkMap() {
        boolean hasMultipleEntries = false;
        for (Pair<String, String> entry : indexEntries.keySet()) {
            int c = indexEntries.get(entry);
            if (c > 1) {
                hasMultipleEntries = true;
                break;
            }
        }
        return hasMultipleEntries;
    }

    private static int getPageNumbersIndex(String line) {
        // determine start of section in line with page numbers
        int startIndex = -1;
        char ch = line.charAt(0);
        if (ch == '\t') {
            startIndex = line.lastIndexOf('\t');
        } else {
           int posClosed = line.lastIndexOf('}');
           if (posClosed > 0) {
               startIndex = posClosed;
           } else {
              int posComma = line.indexOf(',');
              if (posComma > 0) {
                  startIndex = posComma;
              } else {
                  System.err.println("Cannot find section with page numbers in line " + line);
              }
           }
        }
        if (startIndex >= 0) {
            ++startIndex;
        }
        return startIndex;
    }

    private static boolean hasContinuation(String line) {
        return line.endsWith(", ") || line.endsWith(",");
    }

    private static void parseLine(List<String> entries, String line) {
        /* parse a String with page numbers separated by ',' and ' ' */
        for (String s : line.split(",| |\t")) {
            if (s != null && s.length() > 0) {
                entries.add(s);
            }
        }
    }

    public static void writeIndexEntry(BufferedWriter bw,
                                       String indexEntry,
                                       List<String> pageNumbers) throws IOException
    {
        int currentLineLength = 0; /* line length only for index entry section */
        boolean alreadyHasEntry = false;
        for (String page : pageNumbers) {
            Pair<String, String> key = new Pair<String, String>(indexEntry, page);
            int count = indexEntries.containsKey(key) ? indexEntries.get(key) : 1;
            String pageEntry = count == 1 ? page : page + '(' + count + ')';
            if (currentLineLength + 1 + pageEntry.length() > maxLength) {
                if (alreadyHasEntry) bw.write(",");
                bw.newLine();
                bw.write("\t");  /* indent next line */
                alreadyHasEntry = false;
                currentLineLength = 0;
            }
            if (alreadyHasEntry) {
                bw.write(", ");
                currentLineLength += 2;
            }
            bw.write(pageEntry);
            currentLineLength += pageEntry.length();
            alreadyHasEntry = true;
        }
        bw.newLine();
    }

    public static boolean processIndFile(String filename) {
        List<String> lines = new LinkedList<>();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(filename), StandardCharsets.UTF_8)) {
            if (!silent) {
                System.err.println("Reading in file " + filename);
            }
            while (br.ready()) {
                String line = br.readLine();
                lines.add(line);
            }
            br.close();
        }
        catch (NoSuchFileException e) {
            System.err.println("File " + filename + " does not exist.");
            return false;
        }
        catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(filename), StandardCharsets.UTF_8)) {
            if (!silent) {
                System.err.println("Writing to file " + filename);
            }
            Iterator<String> it = lines.iterator();
            while (it.hasNext()) {
                String line = it.next();

                // check for next index entry
                if (line.startsWith("  \\item")) {
                    // Two possible sample entries for entry 'D00':
                    //  \item D00, 2
                    //  \item D00\hspace{5mm}2
                    int pos = 8;
                    char ch = line.charAt(pos);
                    String indexEntry = "";
                    int len = line.length();
                    while (++pos < len && ch != ' ' && ch != ',' && ch != '\\') {
                        indexEntry += ch;
                        ch = line.charAt(pos);
                    }
                    int ind = getPageNumbersIndex(line);
                    if (ind == -1) {
                        System.err.println("Cannot process line '" + line + "', aborting...");
                        System.exit(2);
                    }
                    // first part of line is until ind
                    // after that page numbers
                    // continuation line follows if line ends with ','
                    String indexPart = line.substring(0, ind);
                    bw.write(indexPart);

                    List<String> refer = new LinkedList<>();
                    line = line.substring(ind);
                    parseLine(refer, line);
                    while (hasContinuation(line) && it.hasNext()) {
                        line = it.next();
                        parseLine(refer, line);
                    }
                    writeIndexEntry(bw, indexEntry, refer);
                } else {
                    bw.write(line);
                    bw.newLine();
                }
            }
            bw.close();
        }
        catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }

    public static void main(String args[]) {
        final String ARG_MISSING = "Not enough arguments.";
        final String NUMBER_FORMAT = "Number format error.";
        final String MISSING_ARGUMENT = "Missing file argument.";

        for (int i = 0; i < args.length; ++i) {
            if (args[i].equals("-h") || args[i].equals("--help")) {
                showHelp();
                System.exit(0);
            } else if (args[i].equals("-m")) {
                if (i > args.length-3) {
                    System.err.println(ARG_MISSING);
                    System.exit(2);
                }
                try {
                    maxLength = Integer.parseInt(args[++i]);
                }
                catch (NumberFormatException e) {
                    System.err.println(NUMBER_FORMAT);
                    System.exit(2);
                }
            } else if (args[i].equals("-s") || args[i].equals("--silent")) {
                silent = true;
            } else if (args[i].equals("-v") || args[i].equals("--verbose")) {
                verbose = true;
            } else {
                String basename = args[i];
                if (basename.endsWith(".idx") || basename.endsWith(".ind")) {
                    basename = basename.substring(0, basename.length() - 4);
                }
                boolean allOK = readIdxFile(basename + ".idx");
                if (allOK && checkMap()) {
                    allOK = processIndFile(basename + ".ind");
                }
                System.exit(allOK ? 0 : 1);
            }
        }
        System.err.println(MISSING_ARGUMENT);
        System.exit(2);
    }
}
