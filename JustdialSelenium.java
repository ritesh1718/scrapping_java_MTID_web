import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.FileWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JustdialSelenium {
    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        // Comment this line if you want to see the browser
        // options.addArguments("--headless");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-gpu");

        WebDriver driver = new ChromeDriver(options);

        try {
            String url = "https://www.justdial.com/Raigad-Maharashtra/Crane-Services-in-Mangaon/nct-10146337";
            driver.get(url);

            Thread.sleep(5000);

            // Scroll to load data
            for (int i = 0; i < 20; i++) {
                ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 1000)");
                Thread.sleep(1500);
            }

            // CSS selectors
            List<WebElement> names = driver.findElements(By.cssSelector(".store-name, .lng_cont_name, h2 a"));
            List<WebElement> addresses = driver.findElements(By.cssSelector(".store-location, .cont_fl_addr, .address-info, address"));
            List<WebElement> phones = driver.findElements(By.cssSelector(".contact-info, .mobilesv, span[class*='mobilesv']"));

            // Mapping Justdial’s encoded classes to digits
            Map<String, String> phoneMap = new HashMap<>();
            phoneMap.put("icon-ji", "0");
            phoneMap.put("icon-dc", "1");
            phoneMap.put("icon-fe", "2");
            phoneMap.put("icon-hg", "3");
            phoneMap.put("icon-ba", "4");
            phoneMap.put("icon-lk", "5");
            phoneMap.put("icon-nm", "6");
            phoneMap.put("icon-po", "7");
            phoneMap.put("icon-rq", "8");
            phoneMap.put("icon-ts", "9");

            FileWriter writer = new FileWriter("output_selenium.csv");
            writer.append("Business Name,Phone,Address\n");

            System.out.println("\nCrane Services in Mangaon, Raigad:\n");

            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i).getText().replace(",", " ");
                String address = (i < addresses.size()) ? addresses.get(i).getText().replace(",", " ") : "N/A";
                String phone = "N/A";

                if (i < phones.size()) {
                    WebElement phoneElem = phones.get(i);
                    String phoneHTML = phoneElem.getAttribute("innerHTML");
                    phone = decodePhone(phoneHTML, phoneMap);
                }

                System.out.println("---------------------------------------------");
                System.out.println("Business Name: " + name);
                System.out.println("Phone: " + phone);
                System.out.println("Address: " + address);

                writer.append(name + "," + phone + "," + address + "\n");
            }

            writer.close();
            System.out.println("\n✅ Data saved successfully in output_selenium.csv");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }

    // Decode phone number from Justdial’s icon classes
    private static String decodePhone(String html, Map<String, String> phoneMap) {
        StringBuilder phone = new StringBuilder();
        for (Map.Entry<String, String> entry : phoneMap.entrySet()) {
            html = html.replaceAll(entry.getKey(), entry.getValue());
        }
        // Clean unwanted characters
        html = html.replaceAll("<.*?>", "").replaceAll("\\D+", "");
        return html.isEmpty() ? "N/A" : html;
    }
}
