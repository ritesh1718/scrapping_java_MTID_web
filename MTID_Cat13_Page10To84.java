import org.jsoup.Jsoup;
import org.jsoup.Connection;
import org.jsoup.Connection.Method;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.FileWriter;
import java.io.PrintWriter;

public class MTID_Cat13_Page10To84 {

    private static final String BASE_LIST_URL = "http://mtid.in/dashboard.aspx?cat_id=10&sub_cat_id=1";
    private static final String BASE_DETAIL_URL = "http://mtid.in/";

    private static final int START_SCRAPE = 90;   // Start from page 10
    private static final int END_PAGE = 135;       // Last page to scrape

    // Direct GET (no ScraperAPI)
    private static Document fetchWithRetry(String url, int retries) throws Exception {
        int attempt = 0;
        while (true) {
            try {
                System.out.println("   (GET direct) attempt " + (attempt + 1));
                return Jsoup.connect(url)
                        .userAgent("Mozilla/5.0")
                        .timeout(30000)
                        .get();
            } catch (Exception e) {
                attempt++;
                System.out.println("   GET error: " + e.getClass().getSimpleName());
                if (attempt >= retries) throw e;
                Thread.sleep(1500);
            }
        }
    }

    // POST directly (ScraperAPI blocks POST)
    private static Document postPage(Document currentDoc, int nextPage, int retries) throws Exception {

        String viewState = currentDoc.selectFirst("input[name=__VIEWSTATE]").attr("value");
        String viewStateGen = currentDoc.selectFirst("input[name=__VIEWSTATEGENERATOR]").attr("value");
        Element ev = currentDoc.selectFirst("input[name=__EVENTVALIDATION]");
        String eventValidation = ev != null ? ev.attr("value") : "";

        int attempt = 0;
        while (true) {
            try {
                System.out.println("   (POST direct) Go to Page$" + nextPage + " attempt " + (attempt + 1));

                Connection conn = Jsoup.connect(BASE_LIST_URL)
                        .userAgent("Mozilla/5.0")
                        .timeout(30000)
                        .method(Method.POST)
                        .data("__VIEWSTATE", viewState)
                        .data("__VIEWSTATEGENERATOR", viewStateGen)
                        .data("__EVENTTARGET", "ctl00$ContentPlaceHolder1$GridView1")
                        .data("__EVENTARGUMENT", "Page$" + nextPage)
                        .data("tksmanager_HiddenField", "");

                if (!eventValidation.isEmpty())
                    conn.data("__EVENTVALIDATION", eventValidation);

                return conn.post();

            } catch (Exception e) {
                attempt++;
                System.out.println("   POST error: " + e.getClass().getSimpleName());
                if (attempt >= retries) throw e;
                Thread.sleep(1500);
            }
        }
    }

    // Email fetch — direct GET
    private static String fetchEmail(String href) {
        try {
            if (href == null || href.isEmpty()) return "";

            String full = BASE_DETAIL_URL + href;

            Document d = Jsoup.connect(full)
                    .userAgent("Mozilla/5.0")
                    .timeout(30000)
                    .get();

            Element e = d.selectFirst("h3:has(i.fa-mail-forward)");
            if (e == null) return "";

            return e.text().replace("Email :", "").trim();

        } catch (Exception ex) {
            System.out.println("   ! Email fetch failed: " + href);
            return "";
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\"", "\"\"");
    }

    // MAIN
    public static void main(String[] args) {

        try (PrintWriter csv = new PrintWriter(new FileWriter("mtid_full_email_233pages.csv", true))) {

            System.out.println("Loading page 1 (direct GET)...");
            Document doc = fetchWithRetry(BASE_LIST_URL, 5);

           //gi Skip pages 1–89 without scraping
            for (int p = 2; p <= 89; p++) {
                System.out.println("Navigating to page " + p + " (skip)");
                doc = postPage(doc, p, 5);
            }

            // SCRAPE pages 10 → 84
            for (int page = START_SCRAPE; page <= END_PAGE; page++) {

                System.out.println("\n==============================");
                System.out.println("SCRAPING PAGE: " + page);
                System.out.println("==============================");

                if (page > 10) {
                    doc = postPage(doc, page, 5);
                }

                Elements rows = doc.select("#ContentPlaceHolder1_GridView1 tr");
                int count = 0;

                for (Element row : rows) {

                    Element box = row.selectFirst("div.homes-content");
                    if (box == null) continue;

                    count++;

                    Element a = row.selectFirst("a[href*='dashboard_info.aspx']");
                    String detailHref = a != null ? a.attr("href") : "";
                    String fullDetail = detailHref.isEmpty() ? "" : BASE_DETAIL_URL + detailHref;

                    String name = box.select("h3 span[id*='COMPNA']").text();
                    String addr = box.select(".enty.mt-5 p span").text();
                    String phone = box.select("div.price-properties:has(b:contains(Landline)) li.ml-0").text();
                    String contact = box.select("div.price-properties:has(b:contains(Contact Person)) li.ml-0").text();
                    String category = box.select("div.price-properties:has(b:contains(Category)) li.ml-0").text();
                    String service = box.select("div.price-properties:has(b:contains(Service)) li.mb-0").text();
                    String location = box.select("div.price-properties:has(b:contains(Location)) li.mb-0").text();

                    String email = fetchEmail(detailHref);

                    csv.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                            esc(name), esc(addr), esc(phone), esc(contact),
                            esc(category), esc(service), esc(location),
                            esc(email), esc(fullDetail)
                    );
                }

                System.out.println("✔ Page " + page + " listings scraped: " + count);
                System.out.println("✔ Page " + page + " data added in CSV");   // <-- YOUR REQUESTED LINE
            }

            System.out.println("\n====================================");
            System.out.println("✔ Completed pages 10 → 84 (cat 13)");
            System.out.println("✔ All data appended to mtid_full_email_233pages.csv");

        } catch (Exception e) {
            System.out.println("❌ Fatal error — but CSV safe.");
            e.printStackTrace();
        }
    }
}
