// // import crawler.Crawler;
// // import java.nio.file.Files;
// // import java.nio.file.Path;
// // import java.io.IOException;
// // import java.util.List;

// import indexer.LuceneIndexer;

// public class Main {
//     public static void main(String[] args) {
        
//         // --- PHASE 1: CRAWLING (Commented out because we already have the data) ---
//         // try {
//         //     List<String> seedUrls = Files.readAllLines(Path.of("data/seed_url.txt"));
//         //     Crawler crawler = new Crawler();
//         //     crawler.startCrawling(seedUrls, 2); 
//         // } catch (IOException e) { ... }

//         // --- PHASE 2: INDEXING ---
//         System.out.println("Starting Lucene Indexer...");
//         LuceneIndexer indexer = new LuceneIndexer();
//         indexer.buildIndex();
//     }
// }
// // public class Main {
// //     public static void main(String[] args) {
// //         try {
// //             List<String> seedUrls = Files.readAllLines(Path.of("data/seed_url.txt"));
// //             System.out.println("Loaded " + seedUrls.size() + " seed URLs.");

// //             Crawler crawler = new Crawler();
// //             // Let it run to Depth 2. This will take a few minutes but build a great dataset!
// //             crawler.startCrawling(seedUrls, 2); 

// //         } catch (IOException e) {
// //             System.out.println("Critical Error: Could not read seed_url.txt. " + e.getMessage());
// //         }
// //     }
// // }
import search.SearchEngine;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        
        // --- PHASE 1 & 2: CRAWLING & INDEXING (Commented out) ---
        // We already have our index, so we skip directly to Phase 3.
        
        // --- PHASE 3: SEARCHING ---
        System.out.println("Initializing Mini Search Engine...");
        SearchEngine engine = new SearchEngine();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Engine ready! Type your search query (or 'exit' to quit):");

        while (true) {
            System.out.print("> ");
            String query = scanner.nextLine().trim();

            if (query.equalsIgnoreCase("exit")) {
                System.out.println("Shutting down...");
                break;
            }

            if (!query.isEmpty()) {
                // Fetch the Top 10 results
                engine.search(query, 10);
            }
        }
        
        scanner.close();
    }
}