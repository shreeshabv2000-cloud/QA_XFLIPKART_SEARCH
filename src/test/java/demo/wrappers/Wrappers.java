package demo.wrappers;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */
    private final WebDriver driver;
    private final WebDriverWait wait;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void searchFor(String searchText) {
        closeLoginPopupIfPresent();
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
        searchBox.clear();
        searchBox.sendKeys(searchText);
        searchBox.sendKeys(Keys.ENTER);
        waitForResults();
    }

    public void clickByText(String text) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[normalize-space()='" + text + "']")));
        element.click();
        waitForResults();
    }

    public List<WebElement> getProductCards() {
        waitForResults();
        return driver.findElements(By.xpath("//div[@data-id]"));
    }

    public String getText(WebElement element) {
        try {
            return element.getText();
        } catch (StaleElementReferenceException exception) {
            return "";
        }
    }

    public String getPageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public String getImageUrl(WebElement element) {
        List<WebElement> images = element.findElements(By.tagName("img"));
        if (images.isEmpty()) {
            return "";
        }
        String source = images.get(0).getAttribute("src");
        return source == null ? "" : source;
    }

    public void closeLoginPopupIfPresent() {
        List<By> closeButtons = new ArrayList<>();
        closeButtons.add(By.xpath("//button[contains(text(),'x') or contains(text(),'X')]"));
        closeButtons.add(By.xpath("//button[contains(@class,'_2KpZ6l')]"));
        closeButtons.add(By.xpath("//*[contains(text(),'Not Now')]"));

        for (By closeButton : closeButtons) {
            List<WebElement> buttons = driver.findElements(closeButton);
            if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
                buttons.get(0).click();
                return;
            }
        }
    }

    public void waitForResults() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@data-id]")),
                ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(),'results for')]"))));
    }
}
