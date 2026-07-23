package crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import model.ParsedDocument;
import parser.HtmlParser;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class Crawler {
    private final HtmlParser parser = new HtmlParser();
    // A record is an immutable data class. It automatically creates constructor and getter methods.
    private record UrlDepthPair(String url, int depth) {}

    public void startCrawling(List<String> seedUrls, int maxDepth) {
        Queue<UrlDepthPair> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        // Initialize the BFS queue with ALL seed URLs at depth 0
        for (String seed : seedUrls) {
            // Clean up any trailing spaces from the text file
            String cleanSeed = seed.trim(); 
            if (!cleanSeed.isEmpty()) {
                queue.add(new UrlDepthPair(cleanSeed, 0));
                visited.add(cleanSeed);
            }
        }

        while (!queue.isEmpty()) {
            // Java's poll() is equivalent to C++'s front() followed by pop(). It retrieves and removes the head.
            UrlDepthPair current = queue.poll(); 
            String currentUrl = current.url();
            int currentDepth = current.depth();

            // 1. Boundary Check
            if (currentDepth > maxDepth) {
                continue; 
            }

            try {
                System.out.println("Crawling [Depth " + currentDepth + "]: " + currentUrl);
                Document doc = Jsoup.connect(currentUrl).get();

                // --> NEW: Parse the document
                ParsedDocument parsedDoc = parser.parse(doc, currentUrl);
                System.out.println("   Parsed: " + parsedDoc.title() + " (" + parsedDoc.content().length() + " chars)");

                if (currentDepth < maxDepth) {
                    extractAndEnqueueLinks(doc, currentDepth, queue, visited);
                }

            } catch (IOException e) {
                // Why catch? In the real world, servers timeout, pages get deleted (404), or connections drop.
                // If we don't catch this, one broken link crashes the entire BFS.
                System.out.println("Failed to fetch " + currentUrl + " - " + e.getMessage());
            }
        }
    }

    private void extractAndEnqueueLinks(Document doc, int currentDepth, Queue<UrlDepthPair> queue, Set<String> visited) {
        // Change 1: Select only links that are INSIDE a <p> tag
        Elements links = doc.select("p a[href]");
        
        int linksAdded = 0; // Change 2: Counter for out-degree limit

        for (Element link : links) {
            if (linksAdded >= 15) {
                break; // Stop after finding 15 valid links
            }

            String nextUrl = link.attr("abs:href");

            int hashIndex = nextUrl.indexOf("#");
            if (hashIndex != -1) {
                nextUrl = nextUrl.substring(0, hashIndex);
            }

            if (!nextUrl.startsWith("https://en.wikipedia.org/wiki/")) {
                continue;
            }

            if (!visited.contains(nextUrl)) {
                visited.add(nextUrl);
                queue.add(new UrlDepthPair(nextUrl, currentDepth + 1));
                linksAdded++; // Increment our counter
            }
        }
    }
}