import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.FileWriter;

public class JustDialKolhapurScraper {

    public static void main(String[] args) {

        String apiKey = "ff83b9a34ff52a2ac09ebf09b47c408d";

        String baseUrl = "https://www.justdial.com/Kolhapur/Transporters-For-All-India/nct-10495232";
        String outputFile = "kolhapur_transporters.csv";

        try (FileWriter writer = new FileWriter(outputFile)) {

            // CSV Header
            writer.write("Name,Phone,City,Address,Email\n");

            for (int page = 1; page <= 20; page++) {

                String pageUrl = (page == 1)
                        ? baseUrl
                        : baseUrl + "/page-" + page;

                System.out.println("\n🔍 Scraping Page: " + pageUrl);

                String apiUrl =
                        "https://api.scraperapi.com?api_key=" + apiKey +
                                "&url=" + pageUrl +
                                "&render=true&country_code=IN&premium=true";

                Document doc = Jsoup.connect(apiUrl)
                        .ignoreContentType(true)
                        .ignoreHttpErrors(true)
                        .userAgent("Mozilla/5.0")
                        .timeout(60000)
                        .get();

                Elements items = doc.select("div.resultbox_info");

                if (items.isEmpty()) {
                    System.out.println("⚠ No more listings found. Stopping.");
                    break;
                }

                for (Element item : items) {

                    String name = item.select("h3.resultbox_title_anchor").text();
                    String phone = item.select("span.callcontent").text();
                    String city = item.select("div.locatcity").text();
                    String address = item.select("div.address__name").text();

                    // Detail page link
                    Element detail = item.selectFirst("a[href]");
                    String detailUrl = (detail != null) ? detail.absUrl("href") : "";

                    String email = "";

                    if (!detailUrl.isEmpty()) {
                        try {
                            String detailApi =
                                    "https://api.scraperapi.com?api_key=" + apiKey +
                                            "&url=" + detailUrl + "&render=true";

                            Document detailDoc = Jsoup.connect(detailApi)
                                    .ignoreContentType(true)
                                    .userAgent("Mozilla/5.0")
                                    .timeout(60000)
                                    .get();

                            Element emailTag = detailDoc.selectFirst("a[href^=mailto:]");
                            if (emailTag != null) {
                                email = emailTag.text();
                            }

                        } catch (Exception ex) {
                            System.out.println("⚠ Failed to fetch detail page for email.");
                        }
                    }

                    writer.write("\"" + name + "\",\"" + phone + "\",\"" + city + "\",\"" +
                            address + "\",\"" + email + "\"\n");

                    System.out.println("✔ Saved: " + name + " | " + phone);
                }

                Thread.sleep(2000);
            }

            System.out.println("\n🎉 SCRAPING COMPLETED — Saved to " + outputFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
