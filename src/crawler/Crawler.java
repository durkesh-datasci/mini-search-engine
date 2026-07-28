package crawler;

import model.ParsedDocument;
import parser.HtmlParser;
import utils.DocumentWriter;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class Crawler {

    private record UrlDepthPair(String url, int depth) {}
    
    private final HtmlParser parser = new HtmlParser();

    public void startCrawling(List<String> seedUrls, int maxDepth) {
        DocumentWriter documentWriter = null;
        
        try {
            // 1. Open the file stream ONCE
            documentWriter = new DocumentWriter("data/pages.jsonl");
            
            Queue<UrlDepthPair> queue = new LinkedList<>();
            Set<String> visited = new HashSet<>();

            // 2. Load all seeds into the queue at Depth 0
            for (String seed : seedUrls) {
                String cleanSeed = seed.trim();
                if (!cleanSeed.isEmpty()) {
                    queue.add(new UrlDepthPair(cleanSeed, 0));
                    visited.add(cleanSeed);
                }
            }

            // 3. The BFS Engine
            while (!queue.isEmpty()) {
                UrlDepthPair current = queue.poll();
                String currentUrl = current.url();
                int currentDepth = current.depth();

                if (currentDepth > maxDepth) {
                    continue;
                }

                try {
                    System.out.println("Crawling [Depth " + currentDepth + "]: " + currentUrl);
                    Document doc = Jsoup.connect(currentUrl).get();

                    // Parse HTML into our clean DTO
                    ParsedDocument parsedDoc = parser.parse(doc, currentUrl);
                    System.out.println("   Parsed: " + parsedDoc.title() + " (" + parsedDoc.content().length() + " chars)");
                    
                    // Write to the JSONL file immediately
                    documentWriter.writeDocument(parsedDoc);

                    // Only extract edges if we haven't hit the max depth
                    if (currentDepth < maxDepth) {
                        extractAndEnqueueLinks(doc, currentDepth, queue, visited);
                    }

                } catch (IOException e) {
                    System.out.println("Failed to fetch " + currentUrl + " - " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Crawler initialization failed: Could not open DocumentWriter. " + e.getMessage());
        } finally {
            // 4. Guarantee the file is closed and saved, even if the crawler crashes
            if (documentWriter != null) {
                try {
                    documentWriter.close();
                    System.out.println("Crawling complete. DocumentWriter closed safely.");
                } catch (IOException e) {
                    System.out.println("Failed to close DocumentWriter.");
                }
            }
        }
    }

    private void extractAndEnqueueLinks(Document doc, int currentDepth, Queue<UrlDepthPair> queue, Set<String> visited) {
        // Target only links inside paragraphs
        Elements links = doc.select("p a[href]");
        int linksAdded = 0;

        for (Element link : links) {
            if (linksAdded >= 15) {
                break;
            }

            String nextUrl = link.attr("abs:href");

            // Normalize (remove fragments)
            int hashIndex = nextUrl.indexOf("#");
            if (hashIndex != -1) {
                nextUrl = nextUrl.substring(0, hashIndex);
            }

            // Domain confinement
            if (!nextUrl.startsWith("https://en.wikipedia.org/wiki/")) {
                continue;
            }

            // Add to queue if unvisited
            if (!visited.contains(nextUrl)) {
                visited.add(nextUrl);
                queue.add(new UrlDepthPair(nextUrl, currentDepth + 1));
                linksAdded++;
            }
        }
    }
}