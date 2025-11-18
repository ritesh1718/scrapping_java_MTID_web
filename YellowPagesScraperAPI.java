import java.io.*;
import java.net.*;
import org.jsoup.*;
import org.jsoup.nodes.*;
import org.jsoup.select.*;

public class YellowPagesScraperAPI {

    public static void main(String[] args) {

        // ⚠️ PUT YOUR NEW API KEY HERE (do NOT share it)
        String API_KEY = "8cdb3da72d4d1b1a065514e2aec04b2d";

        String city = "mumbai";
        String keyword = "transport";

        String targetUrl = "https://www.yellowpages.in/search/" + keyword + "/" + city;

        // FULL RENDER + WAIT + INDIA IP
        String scraperApiUrl =
                "https://api.scraperapi.com/?api_key=" + API_KEY +
                        "&render=true&country_code=in&wait_for=selector:.np-list-box&url=" +
                        encodeURL(targetUrl);

        try {
            System.out.println("➡ Requesting page through ScraperAPI...");
            String html = httpGET(scraperApiUrl);

            // HTML Preview
            System.out.println("\n----- HTML PREVIEW -----");
            System.out.println(html.substring(0, Math.min(800, html.length())));
            System.out.println("-------------------------\n");

            Document doc = Jsoup.parse(html);

            // New selectors
            Elements boxes = doc.select(".np-list-box");

            // fallback
            if (boxes.isEmpty()) boxes = doc.select(".box");
            if (boxes.isEmpty()) boxes = doc.select(".box-list");
            if (boxes.isEmpty()) boxes = doc.select("[class*=list]");
            if (boxes.isEmpty()) boxes = doc.select("[class*=box]");

            System.out.println("🟦 Boxes found: " + boxes.size());

            // CSV writer
            PrintWriter writer = new PrintWriter(new FileWriter("yellowpages_output.csv"));
            writer.println("Name,Category,Address,Phone,Website");

            int count = 0;

            for (Element box : boxes) {

                // Print first box HTML for debugging
                if (count == 0) {
                    System.out.println("\n----- BOX HTML -----");
                    System.out.println(box.outerHtml());
                    System.out.println("---------------------\n");
                }
                count++;

                // Extract using latest YP structure
                String name = safe(box, ".np-title, .store-name, h3");
                String category = safe(box, ".np-cat, .catg");
                String address = safe(box, ".np-address, .address");
                String phone = safe(box, ".np-mobile, .np-phone, .phone a");
                String website = safe(box, ".np-website a, .website a");

                writer.println(
                        clean(name) + "," +
                                clean(category) + "," +
                                clean(address) + "," +
                                clean(phone) + "," +
                                clean(website)
                );
            }

            writer.close();
            System.out.println("✅ DONE! Data saved to yellowpages_output.csv");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // HTTP GET
    private static String httpGET(String urlStr) throws Exception {

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();
        System.out.println("➡ ScraperAPI Response Code: " + status);

        if (status != 200) {
            BufferedReader err = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            String line;
            System.out.println("❌ ERROR RESPONSE:");
            while ((line = err.readLine()) != null) System.out.println(line);
            throw new IOException("ScraperAPI error: HTTP " + status);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();

        String line;
        while ((line = in.readLine()) != null)
            response.append(line);

        in.close();
        return response.toString();
    }

    // Safe selector
    private static String safe(Element parent, String css) {
        try { return parent.select(css).text(); }
        catch (Exception e) { return ""; }
    }

    private static String clean(String t) {
        return t.replace(",", " ").replace("\n", " ").trim();
    }

    private static String encodeURL(String url) {
        try {
            return URLEncoder.encode(url, java.nio.charset.StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            return url;
        }
    }
}
