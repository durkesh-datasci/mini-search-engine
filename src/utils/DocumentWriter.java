package utils;

import com.google.gson.Gson;
import model.ParsedDocument;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class DocumentWriter {
    private final BufferedWriter writer;
    private final Gson gson;

    public DocumentWriter(String filePath) throws IOException {
        // The 'true' parameter tells FileWriter to open in APPEND mode.
        // If the file exists, it won't overwrite it; it will add to the end.
        this.writer = new BufferedWriter(new FileWriter(filePath, true));
        this.gson = new Gson();
    }

    public void writeDocument(ParsedDocument doc) throws IOException {
        // 1. Convert the Java object to a JSON string
        String json = gson.toJson(doc);
        
        // 2. Write the JSON string to the buffer
        writer.write(json);
        
        // 3. Add a newline so the next object goes on a new line (JSONL format)
        writer.newLine();
        
        // 4. Force the buffer to write to the hard drive immediately. 
        // This ensures if we crash, we don't lose the data sitting in the RAM buffer.
        writer.flush(); 
    }

    public void close() throws IOException {
        writer.close();
    }
}