import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.FileWriter;
import java.time.Duration;
import java.util.List;

public class MahaDirectoryScraper {
    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        // options.addArguments("--headless");
        WebDriver driver = new ChromeDriver(options);

        try {
            String url = "https://www.maharashtradirectory.com/district/mumbai/transport-contractors.html";
            driver.get(url);
            System.out.println("✅ Opened Maharashtra Directory");

            Thread.sleep(5000); // allow JS to initialise

            List<WebElement> entries = driver.findElements(By.cssSelector("div.result_container-2"));
            System.out.println("✅ Found entries: " + entries.size());

            FileWriter csv = new FileWriter("output_transport.csv");
            csv.append("Name,Phone,Email,Address\n");

            for (WebElement entry : entries) {
                try {
                    String name = "", phone = "", email = "", address = "";

                    try {
                        name = entry.findElement(By.cssSelector("div.result_container--right-title")).getText().trim();
                    } catch (Exception ignored) {}

                    try {
                        address = entry.findElement(By.cssSelector("div.result_container--right-location")).getText().trim();
                    } catch (Exception ignored) {}

                    // 🔹 Click the "View Number" link if present
                    try {
                        WebElement phoneDiv = entry.findElement(By.cssSelector("div.result_container--right-contactno"));
                        WebElement viewBtn = null;
                        try { viewBtn = phoneDiv.findElement(By.xpath(".//a[contains(text(),'View')]")); } catch (Exception ignored) {}
                        if (viewBtn != null) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", viewBtn);
                            Thread.sleep(1200); // wait for number to load
                        }
                        phone = phoneDiv.getText().replace("View Number", "").trim();
                    } catch (Exception ignored) {}

                    // 🔹 Email / website
                    try {
                        email = entry.findElement(By.cssSelector("div.result_container--right-website")).getText().trim();
                    } catch (Exception ignored) {}

                    // clean
                    name = name.replace(",", " ");
                    phone = phone.replace(",", " ");
                    email = email.replace(",", " ");
                    address = address.replace(",", " ");

                    System.out.println("📞 " + name + " -> " + phone + " | " + email);

                    if (!name.isEmpty()) {
                        csv.append(name + "," + phone + "," + email + "," + address + "\n");
                    }

                } catch (Exception e) {
                    System.out.println("⚠️ " + e.getMessage());
                }
            }

            csv.flush();
            csv.close();
            System.out.println("✅ Done. See output_transport.csv");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
