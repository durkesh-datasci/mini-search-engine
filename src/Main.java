import crawler.Crawler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            // Modern Java NIO: Read all lines into a List in one go
            List<String> seedUrls = Files.readAllLines(Path.of("data/seed_url.txt"));
            
            System.out.println("Loaded " + seedUrls.size() + " seed URLs.");

            Crawler crawler = new Crawler();
            // We'll set maxDepth to 2 for a healthy crawl
            crawler.startCrawling(seedUrls, 2); 

        } catch (IOException e) {
            System.out.println("Critical Error: Could not read seed_urls.txt. " + e.getMessage());
        }
    }
}