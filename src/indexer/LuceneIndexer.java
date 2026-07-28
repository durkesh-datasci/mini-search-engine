package indexer;

import com.google.gson.Gson;
import model.ParsedDocument;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Paths;

public class LuceneIndexer {

    // Where we will save the Lucene index files
    private static final String INDEX_DIR = "data/index";
    private static final String DATA_FILE = "data/pages.jsonl";

    public void buildIndex() {
        // 1. The Analyzer: chops text into lowercase words, removes punctuation
        Analyzer analyzer = new StandardAnalyzer();
        
        // 2. The Config: tells the writer how to behave (e.g., overwrite existing index)
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE); // Always build a fresh index

        Gson gson = new Gson();
        int docsIndexed = 0;

        try {
            // 3. The Directory: where on the hard drive to store the index
            Directory dir = FSDirectory.open(Paths.get(INDEX_DIR));
            
            // 4. The Writer: the core Lucene class that builds the index
            IndexWriter writer = new IndexWriter(dir, config);

            // 5. Read our JSONL file line-by-line
            try (BufferedReader br = new BufferedReader(new FileReader(DATA_FILE))) {
                String line;
                while ((line = br.readLine()) != null) {
                    
                    // Convert JSON string back to our Java Record
                    ParsedDocument parsedDoc = gson.fromJson(line, ParsedDocument.class);

                    // Create a blank Lucene Document
                    Document luceneDoc = new Document();

                    // Add Fields mapping our data model to Lucene's types
                    // StringField = Exact match, no tokenization. Store it so we can print it later.
                    luceneDoc.add(new StringField("url", parsedDoc.url(), Field.Store.YES));
                    
                    // TextField = Tokenized for full-text search. Store it so we can print the title.
                    luceneDoc.add(new TextField("title", parsedDoc.title(), Field.Store.YES));
                    
                    // TextField = Tokenized for full-text search.
                    luceneDoc.add(new TextField("content", parsedDoc.content(), Field.Store.YES));

                    // Add the document to the index
                    writer.addDocument(luceneDoc);
                    docsIndexed++;
                }
            }

            // 6. Close the writer to flush everything to the hard drive
            writer.close();
            System.out.println("Indexing complete! Successfully indexed " + docsIndexed + " documents.");

        } catch (IOException e) {
            System.out.println("Failed to build index: " + e.getMessage());
        }
    }
}