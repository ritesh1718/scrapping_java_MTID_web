import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.FileWriter;
import java.io.IOException;

public class BooksScraper {
    public static void main(String[] args) {
        String url = "https://books.toscrape.com/";
        String csvFile = "books_data.csv";

        try (FileWriter writer = new FileWriter(csvFile)) {
            // CSV Header
            writer.write("Title,Price,Availability\n");

            System.out.println("📘 Fetching data from: " + url);
            Document doc = Jsoup.connect(url).get();

            // Each book is inside <article class="product_pod">
            Elements books = doc.select("article.product_pod");

            for (Element book : books) {
                String title = book.select("h3 a").attr("title");
                String price = book.select(".price_color").text();
                String availability = book.select(".availability").text().trim();

                // Write to CSV
                writer.write("\"" + title + "\",\"" + price + "\",\"" + availability + "\"\n");

                // Print on console
                System.out.println("------------------------------------------");
                System.out.println("Title: " + title);
                System.out.println("Price: " + price);
                System.out.println("Availability: " + availability);
            }

            System.out.println("\n✅ Data saved to " + csvFile);

        } catch (IOException e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
