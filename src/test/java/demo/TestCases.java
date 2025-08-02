package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in
     * instructions
     */
    @Test
    public void testCase01() {
        System.out.println("Testcase01 started");

        // Step 1: Open Flipkart
        driver.get("https://www.flipkart.com");

        // Step 3: Search
        Wrappers wrapper = new Wrappers(driver);
        By searchBox = By.xpath("//input[@placeholder='Search for Products, Brands and More']");
        wrapper.searchBox(searchBox, "Washing Machine");
        driver.findElement(searchBox).sendKeys(org.openqa.selenium.Keys.ENTER);

        try {
            Thread.sleep(4000); // wait for results to load
        } catch (InterruptedException e) {
        }

        // Step 4: Click on 'Popularity' sort
        try {
            WebElement popularity = driver.findElement(By.xpath("//div[normalize-space()='Popularity']"));
            popularity.click();
            System.out.println("Clicked Popularity sort.");
            Thread.sleep(3000); // wait for sorted results
        } catch (Exception e) {
            System.out.println("Popularity button not found.");
        }

        // Step 5: Extract ratings
        List<WebElement> ratings = driver.findElements(By.xpath("//div[contains(@class,'XQDdHH')]"));

        int count = 0;
        for (WebElement rating : ratings) {
            try {
                double value = Double.parseDouble(rating.getText().trim());
                if (value <= 4.0) {
                    count++;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        System.out.println("Number of products with rating <= 4.0: " + count);
        System.out.println("Testcase01 Ended");
    }

    @Test
    public void testCase02() {

        System.out.println("Testcase02 started");

        // Step 1: Open Flipkart
        driver.get("https://www.flipkart.com");

        Wrappers wrapper = new Wrappers(driver);
        By searchBox = By.xpath("//input[@placeholder='Search for Products, Brands and More']");
        wrapper.searchBox(searchBox, "iPhone");
        driver.findElement(searchBox).sendKeys(org.openqa.selenium.Keys.ENTER);

        List<WebElement> phoneTitles = driver.findElements(By.xpath("//div[@class='KzDlHZ']"));
        List<WebElement> phoneDiscounts = driver.findElements(By.xpath("//div[@class='UkUFwK']"));

        System.out.println("Phones with >17% discount:");
        for (int i = 0; i < Math.min(phoneTitles.size(), phoneDiscounts.size()); i++) {
            String title = phoneTitles.get(i).getText().trim();
            String discountText = phoneDiscounts.get(i).getText().trim(); // e.g., "20% off"

            try {
                int percent = Integer.parseInt(discountText.replaceAll("[^0-9]", ""));
                if (percent > 17) {
                    System.out.println(title + " - " + discountText);
                }
            } catch (NumberFormatException e) {

            }
           
        }
 System.out.println("Testcase02 Ended");
    }


@Test
public void testCase03() {
    System.out.println("Testcase03 started");

    driver.get("https://www.flipkart.com");
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    // Close login popup if present
    try {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'✕')]"))).click();
    } catch (Exception e) {
        System.out.println("Login popup not shown.");
    }

    // Search for Coffee Mug
    By searchBox = By.xpath("//input[@placeholder='Search for Products, Brands and More']");
    wait.until(ExpectedConditions.elementToBeClickable(searchBox)).sendKeys("Coffee Mug", Keys.ENTER);

    // Wait for results
    try { Thread.sleep(3000); } catch (InterruptedException e) {}

    // Apply "4★ & above" filter
    try {
        driver.findElement(By.xpath("//div[contains(text(),'4★ & above')]")).click();
        Thread.sleep(3000);
    } catch (Exception e) {
        System.out.println("Rating filter not found.");
    }

    // Extract all product cards
    List<WebElement> cards = driver.findElements(By.xpath("//div[@class='_1AtVbE']"));
    List<Map<String, String>> products = new ArrayList<>();

    for (WebElement card : cards) {
        try {
            String title = card.findElement(By.xpath(".//a[@class='wjcEIp']")).getText().trim();
            String img = card.findElement(By.xpath(".//img[@class='DByuf4']")).getAttribute("src");
            String reviewText = card.findElement(By.xpath(".//span[contains(@class,'Wphh3N')]")).getText().replaceAll("[^0-9]", "");

            int reviews = Integer.parseInt(reviewText);

            if (!title.isEmpty() && !img.isEmpty()) {
                Map<String, String> p = new HashMap<>();
                p.put("title", title);
                p.put("image", img);
                p.put("reviews", String.valueOf(reviews));
                products.add(p);
            }
        } catch (Exception ignored) {}
    }

    // Sort by reviews descending
    products.sort((a, b) -> Integer.compare(Integer.parseInt(b.get("reviews")), Integer.parseInt(a.get("reviews"))));

    // Print top 5
    System.out.println("\nTop 5 Coffee Mugs with highest reviews:");
    for (int i = 0; i < Math.min(5, products.size()); i++) {
        Map<String, String> p = products.get(i);
        System.out.printf("Product %d:\nTitle: %s\nImage: %s\nReviews: %s\n%s\n", 
            i + 1, p.get("title"), p.get("image"), p.get("reviews"), "-".repeat(50));
    }

    if (products.isEmpty()) {
        System.out.println("No products matched the filter.");
    }

    System.out.println("Testcase03 Ended");
}



























    /*
     * Do not change the provided methods unless necessary, they will help in
     * automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();

    }
}