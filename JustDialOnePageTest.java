import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.FileWriter;

public class JustDialOnePageTest {
    public static void main(String[] args) {

        // ❗ VERY IMPORTANT: Insert your full ScraperAPI key here
        String apiKey = "3feab60c3d63695f129529966970fda7";

        String targetUrl = "https://www.justdial.com/Raigad-Maharashtra/Transporters-For-Mumbai-in-Mangaon/nct-10495845";

        // ⚡ Use better ScraperAPI settings for JustDial
        String apiUrl =
                "http://api.scraperapi.com?api_key=" + apiKey +
                "&url=" + targetUrl +
                "&render=true&country_code=IN&timeout=60000";

        String outputFile = "jd_onepage_test.csv";

        try (FileWriter writer = new FileWriter(outputFile)) {

            writer.write("Name,Phone,City,Rating,Years,Service\n");

            System.out.println("Connecting to ScraperAPI...");

            // 🔥 Use better Jsoup connection
            Document doc = Jsoup.connect(apiUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .ignoreContentType(true)
                    .ignoreHttpErrors(true)
                    .timeout(60000)
                    .get();

            Elements items = doc.select("div.resultbox_info");

            if (items.isEmpty()) {
                System.out.println("❌ No listings found. Try increasing timeout or check API key.");
            }

            for (Element item : items) {

                String name = item.select("h3.resultbox_title_anchor").text();
                String phone = item.select("span.callcontent").text();
                String city = item.select("div.locatcity").text();
                String rating = item.select("li.resultbox_totalrate").text();
                String years = item.select("div.font14.fw800.color111").text();
                String service = item.select("li.amenities_tabs").text();

                writer.write("\"" + name + "\",\"" + phone + "\",\"" + city + "\",\"" +
                        rating + "\",\"" + years + "\",\"" + service + "\"\n");

                System.out.println(name + " | " + phone + " | " + city);
            }

            System.out.println("\n✔ TEST COMPLETED — CSV saved as " + outputFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
