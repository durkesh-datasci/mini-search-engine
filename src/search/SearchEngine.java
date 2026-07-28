package search;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.io.IOException;
import java.nio.file.Paths;

public class SearchEngine {

    private static final String INDEX_DIR = "data/index";
    private IndexSearcher searcher;
    private QueryParser queryParser;

    public SearchEngine() {
        try {
            // 1. Open the Directory where the index is stored
            Directory dir = FSDirectory.open(Paths.get(INDEX_DIR));
            
            // 2. Create a Reader to read the binary index files
            IndexReader reader = DirectoryReader.open(dir);
            
            // 3. Create the Searcher, which handles the BM25 scoring and Priority Queues
            this.searcher = new IndexSearcher(reader);
            
            // 4. Set up the QueryParser. 
            // We tell it to search against the "content" field by default.
            // We use the exact same StandardAnalyzer we used during indexing.
            Analyzer analyzer = new StandardAnalyzer();
            this.queryParser = new QueryParser("content", analyzer);
            
        } catch (IOException e) {
            System.out.println("Failed to initialize Search Engine: " + e.getMessage());
        }
    }

    public void search(String queryString, int topK) {
        try {
            // 1. Parse the user's raw string into a Lucene Query object
            Query query = queryParser.parse(queryString);
            
            System.out.println("Searching for: " + queryString + "...");
            long startTime = System.currentTimeMillis();

            // 2. Execute the search! Get the top K results.
            TopDocs topDocs = searcher.search(query, topK);
            
            long endTime = System.currentTimeMillis();
            System.out.println("Found " + topDocs.totalHits.value + " hits in " + (endTime - startTime) + " ms.");

            // 3. Loop through the results and display them
            ScoreDoc[] hits = topDocs.scoreDocs;
            for (int i = 0; i < hits.length; i++) {
                int docId = hits[i].doc; // This is Lucene's internal array ID for the document
                float score = hits[i].score; // The BM25 relevance score
                
                // Fetch the actual Document from disk using the ID
                Document doc = searcher.doc(docId);
                
                // Extract the fields we stored (Store.YES)
                String title = doc.get("title");
                String url = doc.get("url");

                System.out.println((i + 1) + ". " + title);
                System.out.println("   URL: " + url);
                System.out.println("   Score: " + score);
            }
            System.out.println("-".repeat(50));

        } catch (ParseException | IOException e) {
            System.out.println("Search failed: " + e.getMessage());
        }
    }
}