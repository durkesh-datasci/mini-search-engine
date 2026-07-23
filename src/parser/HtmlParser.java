package parser;

import model.ParsedDocument;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class HtmlParser {

    public ParsedDocument parse(Document doc, String url) {
        String title = doc.title();
        
        // We use a StringBuilder because string concatenation in a loop is very slow in Java.
        StringBuilder contentBuilder = new StringBuilder();
        
        // Select all paragraph tags
        Elements paragraphs = doc.select("p");
        for (Element p : paragraphs) {
            // .text() strips the HTML tags from inside the paragraph
            contentBuilder.append(p.text()).append(" "); 
        }

        return new ParsedDocument(url, title, contentBuilder.toString().trim());
    }
}