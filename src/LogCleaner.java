import java.io.*;
import java.util.regex.*;

public class LogCleaner {

    private static final Pattern LOG_PATTERN = Pattern.compile(
        "^\\S+\\s+\\S+\\s+\\S+\\s+\\[([^]]+)\\]\\s+(.*)\\s+(\\d{3})\\s+(-|\\d+)$"
    );

    public static void main(String[] args) throws IOException {

        String base = System.getProperty("user.dir");

        processFile(
            base + "/data/original/NASA_access_log_Jul95",
            base + "/data/processed/july_clean.txt"
        );

        processFile(
            base + "/data/original/NASA_access_log_Aug95",
            base + "/data/processed/august_clean.txt"
        );
    }

    private static void processFile(String inputPath,
                                    String outputPath) throws IOException {

        long total = 0;
        long accepted = 0;
        long rejected = 0;
        long missingBytes = 0;

        File input = new File(inputPath);
        File output = new File(outputPath);

        try (
            BufferedReader reader = new BufferedReader(
                new FileReader(input)
            );

            BufferedWriter writer = new BufferedWriter(
                new FileWriter(output)
            )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {

                total++;

                Matcher matcher = LOG_PATTERN.matcher(line);

                if (!matcher.matches()) {
                    rejected++;
                    continue;
                }

                String date = matcher.group(1);
                String request = matcher.group(2);
                String status = matcher.group(3);
                String bytes = matcher.group(4);

                request = request.trim();

                // Remove incorrect or normal quotation marks
                if (request.startsWith("\"")) {
                    request = request.substring(1);
                }

                if (request.endsWith("\"")) {
                    request = request.substring(
                        0, request.length() - 1
                    );
                }

                // Remove HTTP version
                request = request.replaceFirst(
                    "\\s+HTTP/\\d\\.\\d$", ""
                );

                // Remove remaining quotation marks at the end
                request = request.replaceFirst(
                    "\"+$", ""
                ).trim();

                // Extract method and URL
                String[] parts = request.split("\\s+", 3);

                if (parts.length < 2) {
                    rejected++;
                    continue;
                }

                String method = parts[0];
                String url = parts[1];

                if (!method.matches("[A-Z]+") ||
                    !url.startsWith("/")) {

                    rejected++;
                    continue;
                }

                if (bytes.equals("-")) {
                    missingBytes++;
                }

                // Host is excluded (anonymisation)
                writer.write(
                    date + "\t" +
                    method + "\t" +
                    url + "\t" +
                    status + "\t" +
                    bytes
                );

                writer.newLine();

                accepted++;
            }
        }

        System.out.println("\nFile: " + input.getName());
        System.out.println("----------------------------");
        System.out.println("Total lines: " + total);
        System.out.println("Accepted: " + accepted);
        System.out.println("Rejected: " + rejected);
        System.out.println("Missing bytes: " + missingBytes);
        System.out.println("Output: " + outputPath);
    }
}
