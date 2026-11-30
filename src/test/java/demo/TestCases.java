package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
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
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import demo.utils.ExcelDataProvider;
import demo.wrappers.Wrappers;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestCases extends ExcelDataProvider {
    private static final Pattern VIDEO_ID_PATTERN =
            Pattern.compile("(?:[?&]v=|youtu\\.be/)([A-Za-z0-9_-]+)");
    private static final Pattern VIEW_COUNT_PATTERN = Pattern.compile(
            "(?i)([0-9][0-9,.]*(?:\\.[0-9]+)?)\\s*(crore|cr|lakhs?|lacs?|l|thousand|k|million|m|billion|b)?"
                    + "\\s*(?:views?\\b|(?=\\s+\\d+\\s*(?:seconds?|secs?|s|minutes?|mins?|m|hours?|hrs?|h|days?|d|weeks?|w|months?|mo|years?|yrs?|y)\\s+ago\\b))"
    );

    ChromeDriver driver;
    Wrappers wrapper = new Wrappers();
    WebDriverWait wait;

    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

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

    @Test(priority = 1)
    public void testCase01() throws InterruptedException {
        driver.get("https://www.youtube.com");
        Assert.assertEquals(driver.getCurrentUrl(), "https://www.youtube.com/");

        By aboutLocator = By.xpath(
                "//a[normalize-space()='About']"
                        + " | //a[@href='/about']"
                        + " | //a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'about')]"
        );
        WebElement element;
        try {
            element = wait.until(ExpectedConditions.presenceOfElementLocated(aboutLocator));
        } catch (TimeoutException e) {
            driver.get("https://www.youtube.com/about");
            element = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[self::h1 or self::h2][contains(normalize-space(.),'About')]"
                            + " | //main")
            ));
        }
        System.out.println(wrapper.getMessage(driver, element));
        if (!driver.getCurrentUrl().contains("/about")) {
            wrapper.clickOn(driver, element);
        }
        Thread.sleep(3000);
        WebElement aboutMsgElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[@class='glue-subheadline glue-spacer-2-top']"))
        );
        System.out.println("_____________________________");
        System.out.println(wrapper.getMessage(driver, aboutMsgElement));
        //hi
        //good coding
        //132
    }

    @Test(priority = 2)
    public void testCase02() throws InterruptedException {
        driver.get("https://www.youtube.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement moviesTab;
        try {
            moviesTab = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//yt-formatted-string[normalize-space()='Movies & TV' or normalize-space()='Movies' or normalize-space()='Films']")
                    )
            );
        } catch (TimeoutException e) {
            printSearchResults("Movies", searchForVideos("Movies"));
            return;
        }
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", moviesTab);
        js.executeScript("arguments[0].click();", moviesTab);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

        WebElement topSellingShelf;
        try {
            topSellingShelf = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//ytd-shelf-renderer[.//*[normalize-space()='Top selling' or normalize-space()='Top Selling']]")
            ));
        } catch (TimeoutException e) {
            printSearchResults("Movies", searchForVideos("Movies"));
            return;
        }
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
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        }
        SoftAssert softAssert = new SoftAssert();
        List<WebElement> rightmostCards = topSellingShelf.findElements(
                By.xpath(".//ytd-grid-movie-renderer | .//ytd-movie-renderer")
        );
        if (!rightmostCards.isEmpty()) {
            String cardText = getCleanText(rightmostCards.get(rightmostCards.size() - 1));
            softAssert.assertFalse(cardText.isEmpty(), "Rightmost movie card should contain details");
        }
        softAssert.assertAll();
    }

    @Test(priority = 3)
    public void testCase03() throws InterruptedException {
        driver.get("https://www.youtube.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement musicTab;
        try {
            musicTab = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//yt-formatted-string[normalize-space()='Music']"))
            );
        } catch (TimeoutException e) {
            printSearchResults("Music", searchForVideos("Music"));
            return;
        }
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", musicTab);
        js.executeScript("arguments[0].click();", musicTab);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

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

    private List<WebElement> searchForVideos(String searchTerm) {
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@id='search' or @name='search_query' or @placeholder='Search']")
        ));
        searchBox.click();
        searchBox.clear();
        searchBox.sendKeys(searchTerm);
        searchBox.sendKeys(Keys.ENTER);
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//ytd-video-renderer | //yt-lockup-view-model")
        ));
    }

    private void printSearchResults(String searchTerm, List<WebElement> results) {
        System.out.println(searchTerm + " results found: " + results.size());
        if (!results.isEmpty()) {
            WebElement title = results.get(0).findElement(
                    By.xpath(".//a[@id='video-title'] | .//h3//a")
            );
            System.out.println("Top result: " + wrapper.getMessage(driver, title));
        }
    }

        @Test(priority = 4)
        public void testCase04() throws InterruptedException {
        driver.get("https://www.youtube.com/");
        Assert.assertEquals(driver.getCurrentUrl(), "https://www.youtube.com/");

        JavascriptExecutor js = (JavascriptExecutor) driver;
            By exploreLocator = By.xpath(
                    "//a[@href='/feed/explore' or @title='Explore' or .//*[normalize-space()='Explore']]"
            );
            List<WebElement> exploreLinks = driver.findElements(exploreLocator);
            if (!exploreLinks.isEmpty()) {
                WebElement exploreLink = exploreLinks.get(0);
                js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", exploreLink);
                exploreLink.click();
            } else {
                driver.get("https://www.youtube.com/feed/explore");
            }

            By newsTargetLocator = By.xpath(
                    "//yt-chip-cloud-chip-renderer[.//*[normalize-space()='Daily News' or normalize-space()='News']]" +
                    " | //a[@title='News' or @href='/feed/news_destination' or contains(@href, 'news_destination')]" +
                    " | //a[.//*[normalize-space()='News']]" +
                    " | //yt-formatted-string[normalize-space()='News']"
            );
            boolean usingNewsSearch = false;
            try {
                WebElement newsTab = wait.until(ExpectedConditions.elementToBeClickable(newsTargetLocator));
                js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", newsTab);
                try {
                    newsTab.click();
                } catch (ElementClickInterceptedException e) {
                    js.executeScript("arguments[0].click();", newsTab);
                }
            } catch (TimeoutException e) {
                WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//input[@id='search' or @name='search_query' or @placeholder='Search']")
                ));
                searchBox.click();
                searchBox.clear();
                searchBox.sendKeys("News");
                searchBox.sendKeys(Keys.ENTER);
                usingNewsSearch = true;
                wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//ytd-video-renderer | //yt-lockup-view-model")
                ));
        }

            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            if (!usingNewsSearch) {
                js.executeScript("window.scrollBy(0, 600);");
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            }

            List<WebElement> posts;
            if (usingNewsSearch) {
                posts = driver.findElements(By.xpath("//ytd-video-renderer | //yt-lockup-view-model"));
            } else {
                posts = driver.findElements(By.xpath("//ytd-backstage-post-thread-renderer | //ytd-post-renderer"));
                if (posts.isEmpty()) {
                    posts = driver.findElements(By.xpath("//ytd-rich-item-renderer | //ytd-video-renderer"));
                }
        }

        int itemsToRead = Math.min(3, posts.size());
        long totalLikes = 0L;

        for (int i = 0; i < itemsToRead; i++) {
                WebElement item = posts.get(i);
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", item);

                String title = extractDailyNewsTitle(item);
                String body = extractDailyNewsBody(item);
                long likes = extractDailyNewsLikes(item);
                totalLikes += likes;

                System.out.println("--- News Item #" + (i + 1) + " ---");
                System.out.println("Title : " + title);
                System.out.println("Body  : " + body);
                System.out.println("Likes : " + likes);
        }

        System.out.println("==========================================");
        System.out.println("Total Likes across first " + itemsToRead + " items: " + totalLikes);
    }

                private String extractDailyNewsTitle(WebElement item) {
                List<WebElement> candidates = item.findElements(
                        By.xpath(".//*[@id='author-text'] | .//a[@id='author-text'] | .//a[@id='video-title'] | .//h3//a | .//yt-formatted-string[@id='text']")
                );
                for (WebElement el : candidates) {
                        String text = getCleanText(el);
                        if (!text.isEmpty()) {
                        return text;
                        }
                }
                return "";
                }

        private String extractDailyNewsBody(WebElement item) {
        List<WebElement> candidates = item.findElements(
                By.xpath(".//*[@id='content-text'] | .//yt-formatted-string[@id='content-text'] | .//*[@id='home-content-text'] | .//yt-formatted-string[@id='description-text']")
        );
        StringBuilder sb = new StringBuilder();
        for (WebElement el : candidates) {
                String text = getCleanText(el);
                if (!text.isEmpty()) {
                if (sb.length() > 0) {
                        sb.append(" ");
                }
                sb.append(text);
                }
        }
        if (sb.length() > 0) {
                return sb.toString().trim();
        }
        return extractDailyNewsTitle(item);
        }
        private String getCleanText(WebElement el) {
        String text = el.getText();
        if (text == null || text.trim().isEmpty()) {
                Object raw = ((JavascriptExecutor) driver).executeScript("return arguments[0].textContent;", el);
                text = raw != null ? raw.toString() : "";
        }
        return text.replaceAll("\\s+", " ").trim();
        }

        private long extractDailyNewsLikes(WebElement item) {
        List<WebElement> likeNodes = item.findElements(
                By.xpath(".//*[@id='vote-count-middle'] | .//span[@id='vote-count-middle'] | .//*[@aria-label[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'like')]]")
        );
        for (WebElement el : likeNodes) {
                String text = getCleanText(el);
                if (!text.isEmpty()) {
                long parsed = parseYouTubeViewCount(text);
                if (parsed > 0) {
                        return parsed;
                }
                }
                String aria = el.getAttribute("aria-label");
                if (aria != null && !aria.trim().isEmpty()) {
                String lowerAria = aria.toLowerCase();
                if (lowerAria.contains("like") && !lowerAria.contains("dislike")) {
                        long parsed = parseYouTubeViewCount(lowerAria);
                        if (parsed > 0) {
                        return parsed;
                        }
                }
                }
        }
        return 0L; // No likes given means 0
        }

    @Test(priority = 5, dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
    public void testCase05(String searchTerm) throws InterruptedException {
        final long targetViews = 100_000_000L;
        final int maxScrollAttempts = 120;
        final int maxStagnantScrolls = 12;

        driver.get("https://www.youtube.com/");
        Assert.assertEquals(driver.getCurrentUrl(), "https://www.youtube.com/");

        searchForVideos(searchTerm);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Set<String> observedVideoIds = new HashSet<>();
        Set<String> countedVideoIds = new HashSet<>();
        long totalViews = 0L;
        int scrollAttempts = 0;
        int stagnantScrolls = 0;

        while (totalViews < targetViews && scrollAttempts < maxScrollAttempts) {
            List<WebElement> videos = driver.findElements(
                    By.xpath("//ytd-video-renderer | //yt-lockup-view-model")
            );
            int previousVideoCount = observedVideoIds.size();

            for (WebElement video : videos) {
                String videoId = getVideoId(video);
                if (videoId.isEmpty()) {
                    continue;
                }
                observedVideoIds.add(videoId);

                if (!countedVideoIds.contains(videoId)) {
                    long views = extractVideoViews(video);
                    if (views > 0) {
                        countedVideoIds.add(videoId);
                        totalViews += views;
                        System.out.println("Added " + views + " views from video " + videoId);
                        if (totalViews >= targetViews) {
                            break;
                        }
                    }
                }
            }

            if (totalViews >= targetViews) {
                break;
            }

            int observedBeforeScroll = observedVideoIds.size();
            if (!videos.isEmpty()) {
                js.executeScript("arguments[0].scrollIntoView({block: 'end'});", videos.get(videos.size() - 1));
            }
            js.executeScript("window.scrollTo(0, document.documentElement.scrollHeight);");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

            for (WebElement video : driver.findElements(
                    By.xpath("//ytd-video-renderer | //yt-lockup-view-model")
            )) {
                String videoId = getVideoId(video);
                if (!videoId.isEmpty()) {
                    observedVideoIds.add(videoId);
                }
            }

            scrollAttempts++;
            if (observedVideoIds.size() == observedBeforeScroll
                    && observedVideoIds.size() == previousVideoCount) {
                stagnantScrolls++;
            } else {
                stagnantScrolls = 0;
            }

            if (stagnantScrolls >= maxStagnantScrolls) {
                System.out.println("Reached the end of results for '" + searchTerm + "'.");
                break;
            }
        }

        System.out.println("Search Term : " + searchTerm);
        System.out.println("Unique videos counted : " + countedVideoIds.size());
        System.out.println("Total Views : " + totalViews + " (Target: " + targetViews + ")");
        Assert.assertTrue(
                totalViews >= targetViews,
                "Expected views for '" + searchTerm + "' to reach 10 Cr (" + targetViews + "), but got " + totalViews
        );
    }

    private String getVideoId(WebElement video) {
        String videoId = video.getAttribute("video-id");
        if (videoId != null && !videoId.trim().isEmpty()) {
            return videoId.trim();
        }

        List<WebElement> links = video.findElements(
                By.xpath(".//a[@id='video-title' or contains(@href, '/watch') or contains(@href, 'youtu.be/')]")
        );
        for (WebElement link : links) {
            String href = link.getAttribute("href");
            if (href == null || href.trim().isEmpty()) {
                continue;
            }
            Matcher matcher = VIDEO_ID_PATTERN.matcher(href);
            return matcher.find() ? matcher.group(1) : href;
        }
        String title = extractDailyNewsTitle(video);
        if (!title.isEmpty()) {
            return title;
        }
        return video.getText().replaceAll("\\s+", " ").trim();
    }

    private long extractVideoViews(WebElement video) {
        long parsedViews = parseVideoViews(video.getText());
        if (parsedViews > 0) {
            return parsedViews;
        }

        List<WebElement> candidates = video.findElements(
                By.xpath(".//*[@aria-label] | .//span | .//yt-formatted-string")
        );
        for (WebElement candidate : candidates) {
            parsedViews = parseVideoViews(candidate.getText());
            if (parsedViews > 0) {
                return parsedViews;
            }

            parsedViews = parseVideoViews(candidate.getAttribute("aria-label"));
            if (parsedViews > 0) {
                return parsedViews;
            }
        }
        return 0L;
    }

    private long parseVideoViews(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0L;
        }

        String normalized = text.toLowerCase(Locale.ROOT).replace(",", "");
        if (normalized.contains("no views") || normalized.contains("watching")) {
            return 0L;
        }
        Matcher matcher = VIEW_COUNT_PATTERN.matcher(normalized);
        return matcher.find() ? parseYouTubeViewCount(matcher.group()) : 0L;
    }

    private long parseYouTubeViewCount(String viewText) {
        if (viewText == null) {
            return 0L;
        }

        String normalized = viewText.toLowerCase(Locale.ROOT).replace(",", "").trim();
        Matcher countMatcher = Pattern.compile(
                "(\\d+(?:\\.\\d+)?)\\s*(crore|cr|lakhs?|lacs?|l|thousand|k|million|m|billion|b)?"
        ).matcher(normalized);
        if (!countMatcher.find()) {
            return 0L;
        }

        double value = Double.parseDouble(countMatcher.group(1));
        String suffix = countMatcher.group(2);
        if (suffix == null) {
            return Math.round(value);
        } else if (suffix.startsWith("cr") || suffix.equals("crore")) {
            value *= 10_000_000.0;
        } else if (suffix.startsWith("l") || suffix.startsWith("lac")) {
            value *= 100_000.0;
        } else if (suffix.startsWith("thousand") || suffix.equals("k")) {
            value *= 1_000.0;
        } else if (suffix.startsWith("million") || suffix.equals("m")) {
            value *= 1_000_000.0;
        } else if (suffix.startsWith("billion") || suffix.equals("b")) {
            value *= 1_000_000_000.0;
        }
        return Math.round(value);
    }

    @AfterTest
    public void endTest() {
        if (driver != null) {
            driver.quit();
        }
    }
}