import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.FileWriter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
// String apiKey = "3feab60c3d63695f129529966970fda7";
public class YellowPagesDialScraper {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}");

    public static void main(String[] args) {

        String baseUrl = "https://yellowpagesdial.com/in/mumbai/transport";
        String outputFile = "transport_mumbai_full.csv";

        try (FileWriter csv = new FileWriter(outputFile)) {

            csv.write("Name,Address,Description,Contacts,Email,DetailURL,ViewDetailsURL\n");

            int page = 1;
            int total = 0;

            while (true) {

                String pageUrl;

                if (page == 1) {
                    pageUrl = baseUrl;  // Page 1 has no pagination suffix
                } else {
                    pageUrl = baseUrl + "/page/" + (page - 1);
                }

                System.out.println("\n🔍 Fetching: " + pageUrl);

                Document doc = Jsoup.connect(pageUrl)
                        .userAgent("Mozilla/5.0")
                        .timeout(60000)
                        .get();

                Elements listings = doc.select("div.col-md-11 .box.box-solid");

                if (listings.isEmpty()) {
                    System.out.println("❌ No more listings. Stopping.");
                    break;
                }

                System.out.println("📌 Found: " + listings.size() + " items");

                for (Element item : listings) {

                    total++;

                    Element nameTag = item.selectFirst("a#head");
                    String name = nameTag != null ? nameTag.text().trim() : "";
                    String detailUrl = nameTag != null ? nameTag.absUrl("href") : "";

                    Element addressLi = item.selectFirst("li:has(i.fa-institution)");
                    String address = addressLi != null ? addressLi.text().trim() : "";

                    Element descLi = item.selectFirst("li:contains(Description)");
                    String description = descLi != null ? descLi.text().replace("Description:", "").trim() : "";

                    // Extract ALL phone numbers
                    String contacts = "";
                    for (Element li : item.select("li")) {
                        if (li.text().matches(".*\\d.*")) {
                            contacts += li.text().trim() + " | ";
                        }
                    }
                    contacts = contacts.replaceAll(" \\| $", "");

                    // Extract email
                    String email = "";
                    Matcher m = EMAIL_PATTERN.matcher(item.text());
                    if (m.find()) email = m.group();

                    Element viewBtn = item.selectFirst("a#ds");
                    String viewUrl = viewBtn != null ? viewBtn.absUrl("href") : "";

                    // Write to CSV
                    csv.write("\"" + esc(name) + "\",\"" + esc(address) + "\",\"" +
                            esc(description) + "\",\"" + esc(contacts) + "\",\"" +
                            esc(email) + "\",\"" + esc(detailUrl) + "\",\"" +
                            esc(viewUrl) + "\"\n");

                    System.out.println("✔ Saved: " + name);
                }

                page++;
                Thread.sleep(1500);
            }

            System.out.println("\n🎉 DONE! Total Records Saved: " + total);
            System.out.println("📁 File Saved: " + outputFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\"", "\"\"");
    }
}
