package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import demo.wrappers.Wrappers;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;
        
        Wrappers wrapper=new Wrappers();
        WebDriverWait wait;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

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
                wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                
        }
                
              

        //testCase01: Go to YouTube.com and Assert you are on the correct URL. 
        // Click on "About" at the bottom of the sidebar,
        //  and print the message on the screen.
       
        @Test(priority=1)
        void tc_01_about() throws InterruptedException {
                 //Go to YouTube.com 
                    driver.get("https://www.youtube.com"); 
               //Assert you are on the correct URL. 
               Assert.assertEquals(driver.getCurrentUrl(),"https://www.youtube.com/");
               //Click on "About" at the bottom of the sidebar,
               Thread.sleep(5000);
               WebElement element = driver.findElement(By.xpath(" //a[text()='About']"));
                wrapper.clickOn(driver,element);
                //print the message on the screen.
                wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                
            WebElement aboutMsgEWebElement=wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[@class='glue-subheadline glue-spacer-2-top']")));
              System.out.println("_____________________________");
                System.out.println(wrapper.getMessage(driver,aboutMsgEWebElement));
                
        }

        // testCase02: 
        // Go to the "Films" or "Movies" tab
        // and in the Top Selling section, scroll to the extreme right. 
        // Apply a Soft Assert on whether the movie is marked A for Mature or not.
        // Apply a Soft assert on the movie category to check if it exists ex: Comedy, Animation, Drama.
         @Test(priority=2)
         void tc_02_Movies_and_TV() throws InterruptedException
         {
                  driver.get("https://www.youtube.com"); 
                Thread.sleep(5000); 
                // // Go to the Films or Movies tab
              JavascriptExecutor js = (JavascriptExecutor) driver;
                 //WebElement element =  wait.until(ExpectedConditions.elementToBeClickable(driver.findElement(By.xpath("//yt-formatted-string[text()='Movies & TV']"))));
               // wrapper.clickOn(driver,element);
               WebElement moviesTab = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//yt-formatted-string[normalize-space()='Movies & TV' or normalize-space()='Movies' or normalize-space()='Films']")
                ));
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", moviesTab);
                js.executeScript("arguments[0].click();", moviesTab);
                Thread.sleep(5000);

                WebElement topSellingShelf = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//ytd-shelf-renderer[.//*[normalize-space()='Top selling' or normalize-space()='Top Selling']]")
                )
                );
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", topSellingShelf);
                new Actions(driver).moveToElement(topSellingShelf).perform();

                By nextBtnLocator = By.xpath(
                ".//button[contains(@aria-label, 'Next') and not(contains(@aria-label, 'Previous'))]"
                );
                while (true) {
                List<WebElement> nextBtns = topSellingShelf.findElements(nextBtnLocator);
                WebElement activeNext = null;
                for (WebElement btn : nextBtns) {
                        if (btn.isDisplayed() && "false".equals(btn.getAttribute("aria-disabled"))) {
                        activeNext = btn;
                        break;
                        }
                }
                if (activeNext == null) {
                        break;
                }
                js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", activeNext);
                try {
                        wait.until(ExpectedConditions.elementToBeClickable(activeNext)).click();
                } catch (ElementClickInterceptedException e) {
                        js.executeScript("arguments[0].click();", activeNext);
                }
                Thread.sleep(800);
                }

         }
         //testCase03: Go to the Music tab and in the 1st section. 
         // Print the name of the playlist on the most right. 
         // Soft Assert on whether the number of tracks listed is less than or equal to 50.
         @Test(priority=3)
         void tc_03_Music() throws InterruptedException
         {
                driver.get("https://www.youtube.com"); 
                Thread.sleep(5000);

                //Go to the "Music" tab and in the 1st section. 
                     JavascriptExecutor js = (JavascriptExecutor) driver;
               WebElement musicTab = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//yt-formatted-string[normalize-space()='Music']")
                ));
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", musicTab);
                js.executeScript("arguments[0].click();", musicTab);
                Thread.sleep(3000);

                System.out.println("***********************************TITLE TEXT****************************");
                System.out.println(wrapper.getTitlePlaylistOnTopMostRight(driver));

                SoftAssert softAssert = new SoftAssert();
                By trackCountLocator = By.xpath(
                "//ytm-shelf-renderer[2]//ytm-vertical-list-renderer[1]//ytm-compact-station-renderer[1]//div[1]//div[1]//a[1]//div[1]//div[2]//span[1]"
                );
                List<WebElement> trackElements = driver.findElements(trackCountLocator);
                if (!trackElements.isEmpty()) {
                String text = trackElements.get(0).getText().trim();
                if (text.isEmpty()) {
                        text = js.executeScript("return arguments[0].textContent;", trackElements.get(0)).toString().trim();
                }
                System.out.println("Track count text: " + text);
                String digits = text.replaceAll("\\D+", "");
                if (!digits.isEmpty()) {
                        int trackCount = Integer.parseInt(digits);
                        softAssert.assertTrue(trackCount <= 50, "Expected <= 50 tracks, but found: " + trackCount);
                }
                }
                softAssert.assertAll();
   }
   @Test(dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
        public void tc_05(String searchTerm) throws InterruptedException 
        {
        final long TARGET_VIEWS = 100_000_000L; // 10 Cr = 10,00,00,000 views
        final int MAX_SCROLL_ATTEMPTS = 60;     // Safety guard against infinite scroll

        driver.get("https://www.youtube.com/");
        Assert.assertEquals(driver.getCurrentUrl(), "https://www.youtube.com/");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // 1. Locate search input and submit the search term from data.xlsx
        By searchInputLocator = By.xpath(
                "//input[@id='search' or @name='search_query' or @placeholder='Search']"
        );
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(searchInputLocator));
        searchBox.clear();
        searchBox.sendKeys(searchTerm);
        searchBox.sendKeys(Keys.ENTER);

        // Wait for search results renderers to appear
        By videoResultLocator = By.xpath("//ytd-video-renderer | //yt-lockup-view-model");
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(videoResultLocator));

        long totalViews = 0L;
        int processedCount = 0;
        int scrollAttempts = 0;
        int noNewVideosStreak = 0;

        // 2. Keep scrolling until total views reach 10 Cr (100,000,000)
        while (totalViews < TARGET_VIEWS && scrollAttempts < MAX_SCROLL_ATTEMPTS) {
                List<WebElement> videos = driver.findElements(videoResultLocator);

                // Only sum views for newly loaded video renderers so we don't double-count
                if (videos.size() > processedCount) {
                noNewVideosStreak = 0;
                for (int i = processedCount; i < videos.size(); i++) {
                        long views = extractVideoViews(videos.get(i));
                        totalViews += views;

                        if (totalViews >= TARGET_VIEWS) {
                        break;
                        }
                }
                processedCount = videos.size();
                } else {
                noNewVideosStreak++;
                }

                if (totalViews >= TARGET_VIEWS) {
                break;
                }

                // Scroll down to trigger lazy loading of more search results
                long previousHeight = ((Number) js.executeScript("return document.documentElement.scrollHeight;")).longValue();
                js.executeScript("window.scrollTo(0, document.documentElement.scrollHeight);");
                Thread.sleep(1500);

                long currentHeight = ((Number) js.executeScript("return document.documentElement.scrollHeight;")).longValue();
                if (currentHeight == previousHeight && noNewVideosStreak >= 3) {
                System.out.println("Reached bottom of results for '" + searchTerm + "' before hitting 10 Cr.");
                break;
                }

                scrollAttempts++;
        }

        System.out.println("Search Term : " + searchTerm);
        System.out.println("Total Views : " + totalViews + " (Target: " + TARGET_VIEWS + ")");
        Assert.assertTrue(
                totalViews >= TARGET_VIEWS,
                "Expected views for '" + searchTerm + "' to reach 10 Cr (" + TARGET_VIEWS + "), but got " + totalViews
        );
        }

       private long extractVideoViews(WebElement card) {
    List<WebElement> nodes = card.findElements(
        By.xpath(".//span | .//yt-formatted-string | .//div[contains(@class, 'metadata')] | .//*[@aria-label]")
    );

    for (WebElement el : nodes) {
        String combined = "";
        String text = el.getText();
        String aria = el.getAttribute("aria-label");

        if (text != null && !text.trim().isEmpty()) {
            combined = text.trim().toLowerCase();
        } else if (aria != null && !aria.trim().isEmpty()) {
            combined = aria.trim().toLowerCase();
        }

        if (combined.isEmpty() || combined.contains("no views")) {
            continue;
        }

        if (combined.contains("view") || combined.contains("views") || combined.contains("watching")) {
            long parsed = parseYouTubeViewCount(combined);
            if (parsed > 0) {
                return parsed;
            }
        }
    }
    return 0L;
}
        private long parseYouTubeViewCount(String viewText) {
        // Ignore live/upcoming streams with no numeric view count
        if (viewText.contains("watching") || viewText.contains("no views")) {
                return 0L;
        }

        String normalized = viewText.replace(",", "").trim();

        // Handle Indian units if displayed (e.g., "12 Cr views", "45 L views")
        java.util.regex.Matcher crMatcher = java.util.regex.Pattern
                .compile("(\\d+(?:\\.\\d+)?)\\s*cr")
                .matcher(normalized);
        if (crMatcher.find()) {
                return Math.round(Double.parseDouble(crMatcher.group(1)) * 10_000_000.0);
        }

        java.util.regex.Matcher lakhMatcher = java.util.regex.Pattern
                .compile("(\\d+(?:\\.\\d+)?)\\s*l(?:akh)?\\b")
                .matcher(normalized);
        if (lakhMatcher.find()) {
                return Math.round(Double.parseDouble(lakhMatcher.group(1)) * 100_000.0);
        }

        // Handle standard K / M / B / plain numbers (e.g., "1.5M views", "850K views", "12345 views")
        java.util.regex.Matcher stdMatcher = java.util.regex.Pattern
                .compile("(\\d+(?:\\.\\d+)?)\\s*([kmb])?")
                .matcher(normalized);
        if (!stdMatcher.find()) {
                return 0L;
        }

        double value = Double.parseDouble(stdMatcher.group(1));
        String suffix = stdMatcher.group(2);
        if ("k".equals(suffix)) {
                value *= 1_000.0;
        } else if ("m".equals(suffix)) {
                value *= 1_000_000.0;
        } else if ("b".equals(suffix)) {
                value *= 1_000_000_000.0;
        }
        return Math.round(value);
        }
    
   
  
         
        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}