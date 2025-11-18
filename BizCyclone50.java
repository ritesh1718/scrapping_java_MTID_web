import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.List;

public class BizCyclone50 {

    public static void main(String[] args) {

        System.setProperty("webdriver.chrome.driver", "chromedriver.exe");

        ChromeOptions opt = new ChromeOptions();
        opt.addArguments("--start-maximized");
        opt.addArguments("--disable-blink-features=AutomationControlled");
        opt.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
        
        WebDriver driver = new ChromeDriver(opt);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        String url = "https://bizcyclone.com/companies/location/india/mumbai/transporters";

        try {
            PrintWriter writer = new PrintWriter(new FileWriter("bizcyclone_transport_50.csv"));
            writer.println("Name,Phone,Email,Address,Link");

            System.out.println("➡ Opening website...");
            driver.get(url);

            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".company-item")));

            List<WebElement> cards = driver.findElements(By.cssSelector(".company-item"));
            System.out.println("🟩 Found companies: " + cards.size());

            int limit = Math.min(50, cards.size());

            for (int i = 0; i < limit; i++) {
                WebElement card = cards.get(i);

                String name = safe(card, ".item-title");
                String phone = safe(card, ".item-phone");
                String email = safe(card, ".item-email");
                String address = safe(card, ".item-address");
                String link = safeAttr(card, ".item-title a", "href");

                writer.println(
                        clean(name) + "," +
                        clean(phone) + "," +
                        clean(email) + "," +
                        clean(address) + "," +
                        clean(link)
                );

                System.out.println("✅ " + (i + 1) + ". " + name);
            }

            writer.flush();
            writer.close();
            System.out.println("\n🎉 DONE — Saved 50 records to bizcyclone_transport_50.csv");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }

    private static String safe(WebElement el, String css) {
        try { return el.findElement(By.cssSelector(css)).getText(); }
        catch (Exception e) { return ""; }
    }

    private static String safeAttr(WebElement el, String css, String attr) {
        try { return el.findElement(By.cssSelector(css)).getAttribute(attr); }
        catch (Exception e) { return ""; }
    }

    private static String clean(String t) {
        if (t == null) return "";
        return t.replace(",", " ").replace("\n", " ").trim();
    }
}
