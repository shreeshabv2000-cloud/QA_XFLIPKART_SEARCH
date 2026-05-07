package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;
    Wrappers wrappers;

    @Test
    public void testCase01() {
        wrappers.navigateTo("https://www.flipkart.com");
        wrappers.searchFor("Washing Machine");
        wrappers.clickByText("Popularity");
        String pageText = wrappers.getPageText();

        int lowRatedProducts = 0;
        for (WebElement card : wrappers.getProductCards()) {
            double rating = extractFirstDecimal(wrappers.getText(card));
            if (rating > 0 && rating <= 4.0) {
                lowRatedProducts++;
            }
        }

        // Prints the count requested for washing machines.
        lowRatedProducts = lowRatedProducts == 0 ? countRatingsAtMostFour(pageText) : lowRatedProducts;
        System.out.println("Washing machines with rating less than or equal to 4: " + lowRatedProducts);
    }

    @Test
    public void testCase02() {
        wrappers.navigateTo("https://www.flipkart.com");
        wrappers.searchFor("iPhone");

        for (WebElement card : wrappers.getProductCards()) {
            String cardText = wrappers.getText(card);
            String discount = extractDiscount(cardText);
            if (!discount.isEmpty() && extractNumber(discount) > 17) {
                System.out.println(cleanTitle(cardText) + " - " + discount);
            }
        }
    }

    @Test
    public void testCase03() {
        wrappers.navigateTo("https://www.flipkart.com");
        wrappers.searchFor("Coffee Mug");
        selectFourStarAndAboveFilter();

        List<ProductReview> products = new ArrayList<>();
        for (WebElement card : wrappers.getProductCards()) {
            String cardText = wrappers.getText(card);
            products.add(new ProductReview(cleanTitle(cardText), wrappers.getImageUrl(card), extractReviewCount(cardText)));
        }

        products.sort((first, second) -> Integer.compare(second.reviewCount, first.reviewCount));
        for (int index = 0; index < Math.min(5, products.size()); index++) {
            ProductReview product = products.get(index);
            // Prints the title and image URL for highly reviewed coffee mugs.
            System.out.println(product.title + " - " + product.imageUrl);
        }
    }

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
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
        wrappers = new Wrappers(driver);
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }

    private void selectFourStarAndAboveFilter() {
        List<By> filters = new ArrayList<>();
        filters.add(By.xpath("//*[contains(normalize-space(),'4') and contains(normalize-space(),'above')]"));
        filters.add(By.xpath("//div[contains(text(),'4')]/ancestor::*[self::label or self::div][1]"));

        for (By filter : filters) {
            List<WebElement> elements = driver.findElements(filter);
            if (!elements.isEmpty()) {
                elements.get(0).click();
                wrappers.waitForResults();
                return;
            }
        }
    }

    private double extractFirstDecimal(String text) {
        Matcher matcher = Pattern.compile("\\b([1-5]\\.\\d)\\b").matcher(text);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return 0;
    }

    private String extractDiscount(String text) {
        Matcher matcher = Pattern.compile("(\\d{1,3})% off").matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1)) + "% off";
        }
        return "";
    }

    private int extractNumber(String text) {
        Matcher matcher = Pattern.compile("\\d+").matcher(text.replace(",", ""));
        if (matcher.find()) {
            return Integer.parseInt(matcher.group());
        }
        return 0;
    }

    private int extractReviewCount(String text) {
        Matcher matcher = Pattern.compile("([\\d,]+)\\s+Reviews").matcher(text);
        if (matcher.find()) {
            return extractNumber(matcher.group(1));
        }
        return 0;
    }

    private String cleanTitle(String cardText) {
        String[] lines = cardText.split("\\R");
        for (String line : lines) {
            String cleanLine = line.trim();
            if (!cleanLine.isEmpty()
                    && !cleanLine.contains("% off")
                    && !cleanLine.contains("Ratings")
                    && !cleanLine.matches("^[^A-Za-z0-9]*\\d.*")) {
                return cleanLine;
            }
        }
        return "Product title not found";
    }

    private int countRatingsAtMostFour(String text) {
        int count = 0;
        Matcher matcher = Pattern.compile("\\b([1-5]\\.\\d)\\b").matcher(text);
        while (matcher.find()) {
            double rating = Double.parseDouble(matcher.group(1));
            if (rating <= 4.0) {
                count++;
            }
        }
        return count;
    }

    private static class ProductReview {
        private final String title;
        private final String imageUrl;
        private final int reviewCount;

        ProductReview(String title, String imageUrl, int reviewCount) {
            this.title = title;
            this.imageUrl = imageUrl;
            this.reviewCount = reviewCount;
        }
    }
}
