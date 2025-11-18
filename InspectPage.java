import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.List;

public class InspectPage {
    public static void main(String[] args) throws Exception {
        System.setProperty("webdriver.chrome.driver", "chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        WebDriver driver = new ChromeDriver(options);

        driver.get("https://www.maharashtradirectory.com/district/mumbai/transport-contractors.html");
        Thread.sleep(4000);

        System.out.println("✅ Opened page. Listing main container tags:");

        // print all main div classes to identify pattern
        List<WebElement> divs = driver.findElements(By.xpath("//div"));
        for (WebElement div : divs) {
            String cls = div.getAttribute("class");
            if (cls != null && !cls.trim().isEmpty()) {
                System.out.println(cls);
            }
        }

        // also print all table tags to check structure
        List<WebElement> tables = driver.findElements(By.xpath("//table"));
        System.out.println("\n✅ Found " + tables.size() + " tables on the page.");
        for (WebElement table : tables) {
            System.out.println("Table sample text: " + table.getText().substring(0, Math.min(100, table.getText().length())));
        }

        driver.quit();
    }
}
