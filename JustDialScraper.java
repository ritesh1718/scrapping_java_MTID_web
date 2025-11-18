import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.FileWriter;

public class JustDialScraper {

    public static void main(String[] args) {

        String apiKey = "3feab60c3d63695f129529966970fda7"; // <<< put your real key here

        String baseUrl = "https://www.justdial.com/india/Transportation-Services-For-Maharashtra";
        String outputFile = "justdial_contacts.csv";

        try (FileWriter writer = new FileWriter(outputFile)) {

            writer.write("Name,City,Phone,Email\n");

            for (int page = 1; page <= 30; page++) {

                String pageUrl = (page == 1) ? baseUrl : baseUrl + "/page-" + page;

                System.out.println("\n🔍 Scraping Page: " + pageUrl);

                String apiUrl =
                        "https://api.scraperapi.com?api_key=" + apiKey +
                                "&url=" + pageUrl +
                                "&render=true";

                Document doc = Jsoup.connect(apiUrl)
                        .userAgent("Mozilla/5.0")
                        .ignoreContentType(true)
                        .timeout(90000)
                        .get();

                // NEW JustDial listing selector
                Elements items = doc.select("div.pointer");

                if (items.isEmpty()) {
                    System.out.println("⚠ No listings found. Stopping.");
                    break;
                }

                for (Element item : items) {

                    // NAME
                    String name = item.select("div.resultbox__name h3").text();

                    // CITY
                    String city = "";
                    Element cityTag = item.selectFirst("address.address__name");
                    if (cityTag != null) city = cityTag.ownText();

                    // DETAIL PAGE URL
                    String detailUrl = item.select("a[href]").attr("href");
                    if (!detailUrl.startsWith("http")) {
                        detailUrl = "https://www.justdial.com" + detailUrl;
                    }

                    // --- GET PHONE + EMAIL FROM DETAIL PAGE ---
                    String phone = "";
                    String email = "";

                    try {
                        String detailApi =
                                "https://api.scraperapi.com?api_key=" + apiKey +
                                        "&url=" + detailUrl +
                                        "&render=true";

                        Document detailDoc = Jsoup.connect(detailApi)
                                .userAgent("Mozilla/5.0")
                                .ignoreContentType(true)
                                .timeout(60000)
                                .get();

                        // PHONE (🤩 New working selector)
                        phone = detailDoc.select("div.rightaside_number a[href^=tel:]").text();

                        // EMAIL (if exists)
                        Element emailTag = detailDoc.selectFirst("a[href^=mailto:]");
                        if (emailTag != null) email = emailTag.text();

                    } catch (Exception ex) {
                        System.out.println("❌ Detail fetch failed for: " + name);
                    }

                    // SAVE ROW
                    writer.write("\"" + name + "\",\"" + city + "\",\"" + phone + "\",\"" + email + "\"\n");

                    System.out.println("✔ Saved: " + name + " | " + phone + " | " + email);
                }

                Thread.sleep(2000); // avoid rate limit
            }

            System.out.println("\n🎉 DONE! Saved → " + outputFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
