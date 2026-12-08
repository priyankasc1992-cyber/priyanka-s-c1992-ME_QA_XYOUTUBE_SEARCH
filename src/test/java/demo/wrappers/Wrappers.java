package demo.wrappers;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Wrappers {

    public static WebElement waitAndClick(WebDriver driver, By locator, long timeoutSec) {
        WebElement element = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                .until(ExpectedConditions.elementToBeClickable(locator));
        element.click();
        return element;
    }

    public static WebElement waitForVisibility(WebDriver driver, By locator, long timeoutSec) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static List<WebElement> waitForPresenceOfAll(WebDriver driver, By locator, long timeoutSec) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                .until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public static void enterTextAndSubmit(WebDriver driver, By locator, String text, long timeoutSec) {
        WebElement input = waitAndClick(driver, locator, timeoutSec);
        input.clear();
        input.sendKeys(text);
        input.sendKeys(Keys.ENTER);
    }

    public static void scrollByPixels(WebDriver driver, int yPixels) {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, arguments[0]);", yPixels);
    }

    public static void scrollToBottom(WebDriver driver) {
        ((JavascriptExecutor) driver).executeScript(
                "window.scrollTo(0, document.documentElement.scrollHeight);");
    }

    public static void scrollIntoView(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    /**
     * Converts YouTube view/like strings (e.g., "1.5K", "2.3M", "10Cr", "450", "") into a numeric count.
     */
    public static long parseMetricCount(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return 0L;
        }
        String clean = rawText.toUpperCase()
                .replace("VIEWS", "")
                .replace("VIEW", "")
                .replace("LIKES", "")
                .replace("LIKE", "")
                .replace("TRACKS", "")
                .replace("TRACK", "")
                .replace("SONGS", "")
                .replace("SONG", "")
                .replace(",", "")
                .trim();

        if (clean.isEmpty() || clean.equals("NO")) {
            return 0L;
        }

        boolean hasPlus = clean.endsWith("+");
        if (hasPlus) {
            clean = clean.substring(0, clean.length() - 1).trim();
        }

        double multiplier = 1.0;
        if (clean.endsWith("K")) {
            multiplier = 1_000.0;
            clean = clean.substring(0, clean.length() - 1);
        } else if (clean.endsWith("M")) {
            multiplier = 1_000_000.0;
            clean = clean.substring(0, clean.length() - 1);
        } else if (clean.endsWith("B")) {
            multiplier = 1_000_000_000.0;
            clean = clean.substring(0, clean.length() - 1);
        } else if (clean.endsWith("CR")) {
            multiplier = 10_000_000.0;
            clean = clean.substring(0, clean.length() - 2);
        } else if (clean.endsWith("LAKH")) {
            multiplier = 100_000.0;
            clean = clean.substring(0, clean.length() - 4);
        } else if (clean.endsWith("L")) {
            multiplier = 100_000.0;
            clean = clean.substring(0, clean.length() - 1);
        }

        try {
            long count = (long) (Double.parseDouble(clean.trim()) * multiplier);
            return hasPlus ? count + 1 : count;
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void sleepQuietly(long millis) {
        pause(millis);
    }
    
}
