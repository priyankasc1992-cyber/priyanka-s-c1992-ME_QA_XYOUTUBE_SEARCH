package demo;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import demo.utils.ExcelDataProvider;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider { // Lets us read the data
    ChromeDriver driver;
    private static final long DEFAULT_WAIT_SEC = 15L;
    private static final Pattern VIDEO_ID_PATTERN =
            Pattern.compile("(?:[?&]v=|youtu\\.be/|/shorts/)([A-Za-z0-9_-]+)");

    @Test(enabled = true)
    public void testCase01() {
        System.out.println("Start Test Case: testCase01");
        driver.get("https://www.youtube.com/");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("youtube.com"), "Expected URL to contain youtube.com, got: " + currentUrl);

        By aboutLink = By.xpath("//a[normalize-space(.)='About' and contains(@href,'about')]");
        openGuideItem(aboutLink, "https://about.youtube/");

        WebElement aboutHeading = Wrappers.waitForVisibility(driver, By.xpath("//main//h1"), DEFAULT_WAIT_SEC);
        String aboutTitle = getVisibleText(aboutHeading);
        Assert.assertTrue(aboutTitle.contains("About"), "Expected the About page heading, got: " + aboutTitle);
        WebElement aboutMessage = Wrappers.waitForVisibility(driver, By.xpath("//main//p"), DEFAULT_WAIT_SEC);
        System.out.println(aboutTitle + " Message:\n" + aboutMessage.getText().trim());
        System.out.println("End Test Case: testCase01");
    }

    @Test(enabled = true)
    public void testCase02() throws Exception {
        System.out.println("Start Test Case: testCase02");
        driver.get("https://www.youtube.com/");
        SoftAssert softAssert = new SoftAssert();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // 1. Go to "Movies" or "Films" tab in the sidebar
        By moviesLink = By.xpath("//a[contains(@href,'/feed/storefront') "
                + "or normalize-space(.)='Movies' or normalize-space(.)='Films']");
        openGuideItem(moviesLink, "https://www.youtube.com/feed/storefront?bp=ogUCKAU%3D");

        // 2. Locate the "Top selling" section and scroll to the extreme right
       // Scroll down a bit so lazy-loaded shelves on Movies/Films appear
        js.executeScript("window.scrollBy(0, 600);");

        By topSellingLocator = By.xpath(
                "//*[self::span or self::yt-formatted-string][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'top selling')]" +
                "/ancestor::*[self::ytd-shelf-renderer or self::ytd-item-section-renderer or self::ytd-rich-section-renderer][1]");

        WebElement topSellingSection = wait.until(ExpectedConditions.visibilityOfElementLocated(topSellingLocator));
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", topSellingSection);

        By nextButtonLocator = By.xpath(".//button[@aria-label='Next' or contains(@aria-label,'Next')]");
        while (true) {
            List<WebElement> nextButtons = topSellingSection.findElements(nextButtonLocator);
            if (nextButtons.isEmpty()) {
                break;
            }
            WebElement nextButton = nextButtons.get(0);
            if (!nextButton.isDisplayed() || "true".equalsIgnoreCase(nextButton.getAttribute("aria-disabled"))) {
                break;
            }
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", nextButton);
            nextButton.click();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 3. Get the rightmost movie card in "Top selling"
        List<WebElement> movieCards = topSellingSection.findElements(
                By.xpath(".//ytd-grid-movie-renderer | .//yt-lockup-view-model"));
        Assert.assertFalse(movieCards.isEmpty(), "No movie cards found in the 'Top selling' section.");

        WebElement rightmostMovie = movieCards.get(movieCards.size() - 1);
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", rightmostMovie);

        // 4. Soft Assert whether the movie is marked "A" for Mature
        List<WebElement> badgeElements = rightmostMovie.findElements(
                By.xpath(".//div[contains(@class,'badge-style-type-simple')]/p | " +
                        ".//badge-shape[contains(@class,'ytBadgeShapeMedia')] | " +
                        ".//badge-shape//div[contains(@class,'badge-shape-wiz__text')]"));
        String maturityRating = "";
        for (WebElement badge : badgeElements) {
            String text = getVisibleText(badge);
            if (!text.isEmpty()) {
                maturityRating = text;
                break;
            }
        }
        System.out.println("Rightmost Movie Maturity Rating: " + maturityRating);
        softAssert.assertEquals(maturityRating, "A",
                "Expected movie maturity rating to be 'A' (Mature), but found: '" + maturityRating + "'");

        // 5. Soft Assert whether the movie category exists (e.g., Comedy, Animation, Drama)
        List<WebElement> metadataElements = rightmostMovie.findElements(
                By.xpath(".//span[contains(@class,'grid-movie-renderer-metadata')] | " +
                        ".//div[contains(@class,'yt-content-metadata-view-model__metadata-text')]"));
        String rawMetadata = metadataElements.isEmpty() ? "" : getVisibleText(metadataElements.get(0));
        System.out.println("Raw Movie Metadata: " + rawMetadata);

        String category = rawMetadata.replaceFirst("\\s+\\S+\\s+\\d{4}$", "").trim();

        System.out.println("Extracted Movie Category: " + category);
        softAssert.assertFalse(category.isEmpty(),
                "Movie category is missing from the movie metadata.");

        softAssert.assertAll();
        System.out.println("End Test Case: testCase02");
    }

    @Test(enabled = true)
    public void testCase03() {
        System.out.println("Start Test Case: testCase03");
        driver.get("https://www.youtube.com/");
        SoftAssert softAssert = new SoftAssert();

        By musicLink = By.xpath("//a[contains(@href,'/channel/UC-9-kyTW8ZkZNDHQJ6FgpwQ') "
                + "or normalize-space(.)='Music']");
        openGuideItem(musicLink, "https://www.youtube.com/channel/UC-9-kyTW8ZkZNDHQJ6FgpwQ");

        By playlistCards = By.xpath(".//yt-lockup-view-model | .//ytd-rich-item-renderer"
                + " | .//ytd-compact-station-renderer | .//ytd-playlist-renderer | .//ytd-grid-playlist-renderer");
        WebElement firstSection = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT_SEC)).until(webDriver -> {
            for (WebElement section : webDriver.findElements(By.xpath("//ytd-rich-section-renderer"))) {
                if (!section.findElements(playlistCards).isEmpty()) {
                    return section;
                }
            }
            return null;
        });

        List<WebElement> nextButtons = firstSection.findElements(By.xpath(".//button[@aria-label='Next']"));
        for (int i = 0; i < 30 && !nextButtons.isEmpty() && nextButtons.get(0).isDisplayed()
                && !"true".equals(nextButtons.get(0).getAttribute("aria-disabled"))
                && nextButtons.get(0).getAttribute("disabled") == null; i++) {
            nextButtons.get(0).click();
            Wrappers.sleepQuietly(500L);
            nextButtons = firstSection.findElements(By.xpath(".//button[@aria-label='Next']"));
        }

        List<WebElement> visiblePlaylists = firstSection.findElements(playlistCards);
        Assert.assertFalse(visiblePlaylists.isEmpty(), "No playlists found in the 1st Music section.");
        WebElement rightmostPlaylist = visiblePlaylists.get(visiblePlaylists.size() - 1);

        List<WebElement> playlistTitles = rightmostPlaylist.findElements(By.xpath(".//h3"));
        String playlistName = playlistTitles.isEmpty() ? "" : getVisibleText(playlistTitles.get(0));
        System.out.println("Rightmost Playlist Name: " + playlistName);

        List<WebElement> trackLabels = rightmostPlaylist.findElements(
                By.xpath(".//div[contains(@class,'badge-shape-wiz__text')]"
                        + " | .//a[contains(@class,'ytLockupViewModelContentImage')]"));
        String cardText = getVisibleText(rightmostPlaylist);
        String trackText = trackLabels.isEmpty() ? cardText : getVisibleText(trackLabels.get(0));
        trackText = trackText.replaceAll("(?is).*?([0-9][0-9,.]*\\+?\\s*(?:tracks?|songs?)).*", "$1");
        int trackCount = (int) Wrappers.parseMetricCount(trackText);
        System.out.println("Track Count: " + trackCount);

        softAssert.assertTrue(trackCount > 0, "Could not read the playlist track count: " + trackText);
        softAssert.assertTrue(trackCount <= 50, "Expected track count <= 50, but found: " + trackCount);
        softAssert.assertAll();
        System.out.println("End Test Case: testCase03");
    }

    @Test(enabled = true)
    public void testCase04() {
        System.out.println("Start Test Case: testCase04");
        driver.get("https://www.youtube.com/");

        By newsLink = By.xpath("//a[normalize-space(.)='News']");
        ensureGuideExpanded(newsLink);
        By showMore = By.xpath("//button[normalize-space(.)='Show more' "
                + "or .//a[normalize-space(.)='Show more']]");
        if (!hasVisibleElement(newsLink) && hasVisibleElement(showMore)) {
            clickGuideItem(showMore);
        }
        openGuideItem(newsLink, "https://www.youtube.com/channel/UCYfdidRxbB8Qhf0Nx7ioOYw");

        WebElement latestNewsSection = Wrappers.waitForVisibility(driver,
                By.xpath("//span[contains(text(),'Latest news posts')]/ancestor::ytd-rich-section-renderer"),
                DEFAULT_WAIT_SEC);

        List<WebElement> posts = latestNewsSection.findElements(By.xpath(".//ytd-post-renderer"));
        Assert.assertTrue(posts.size() >= 3, "Expected at least 3 Latest News Posts, found: " + posts.size());
        long totalLikes = 0L;

        for (int i = 0; i < 3; i++) {
            WebElement post = posts.get(i);
            String title = getVisibleText(post.findElement(By.xpath(".//a[@id='author-text']")));
            String body = getVisibleText(post.findElement(By.xpath(".//div[@id='post-text']")));

            List<WebElement> voteCountEls = post.findElements(By.xpath(".//span[@id='vote-count-middle']"));
            long likes = voteCountEls.isEmpty() ? 0L : Wrappers.parseMetricCount(getVisibleText(voteCountEls.get(0)));
            totalLikes += likes;

            System.out.println("=== News Post " + (i + 1) + " ===");
            System.out.println("Title: " + title);
            System.out.println("Body: " + body);
            System.out.println("Likes: " + likes);
        }

        System.out.println("Total Likes Across Top 3 News Posts: " + totalLikes);
        System.out.println("End Test Case: testCase04");
    }

    // Rename @DataProvider name if ExcelDataProvider uses a different provider name
    @Test(enabled = true, dataProvider = "excelData")
    public void testCase05(String searchQuery) {
        System.out.println("Start Test Case: testCase05 | Query: " + searchQuery);
        driver.get("https://www.youtube.com/");

        Wrappers.enterTextAndSubmit(driver, By.xpath("//input[@name='search_query']"), searchQuery, DEFAULT_WAIT_SEC);

        final long targetViews = 100_000_000L; // 10 Cr
        final int maxScrollAttempts = 120;
        final int maxUnchangedResultScrolls = 12;
        long totalViews = 0L;
        int unchangedResultScrolls = 0;
        Set<String> observedVideoIds = new HashSet<>();
        Set<String> countedVideoIds = new HashSet<>();
        By videoCards = By.xpath("//ytd-video-renderer | //yt-lockup-view-model");

        int scrollAttempts = 0;
        while (totalViews < targetViews && scrollAttempts < maxScrollAttempts) {
            List<WebElement> videos = Wrappers.waitForPresenceOfAll(driver, videoCards, DEFAULT_WAIT_SEC);

            for (WebElement video : videos) {
                String videoId = getVideoId(video);
                if (videoId.isEmpty()) {
                    continue;
                }
                observedVideoIds.add(videoId);
                if (countedVideoIds.contains(videoId)) {
                    continue;
                }

                List<WebElement> viewSpans = video.findElements(
                        By.xpath(".//div[@id='metadata-line']/span[1]"
                                + " | .//span[contains(@class,'yt-content-metadata-view-model-wiz__metadata-text')]"));
                long views = 0L;
                for (WebElement viewSpan : viewSpans) {
                    views = Wrappers.parseMetricCount(getVisibleText(viewSpan));
                    if (views > 0L) {
                        break;
                    }
                }
                if (views > 0L) {
                    countedVideoIds.add(videoId);
                    totalViews += views;
                }

                if (totalViews >= targetViews) {
                    break;
                }
            }

            if (totalViews < targetViews) {
                int previousVideoCount = observedVideoIds.size();
                if (!videos.isEmpty()) {
                    Wrappers.scrollIntoView(driver, videos.get(videos.size() - 1));
                }
                Wrappers.scrollByPixels(driver, 1000);
                Wrappers.scrollToBottom(driver);
                Wrappers.sleepQuietly(1000L);
                scrollAttempts++;
                for (WebElement video : driver.findElements(videoCards)) {
                    String videoId = getVideoId(video);
                    if (!videoId.isEmpty()) {
                        observedVideoIds.add(videoId);
                    }
                }
                if (observedVideoIds.size() <= previousVideoCount) {
                    unchangedResultScrolls++;
                    if (unchangedResultScrolls >= maxUnchangedResultScrolls) {
                        throw new AssertionError("Search results stopped loading before reaching 10 Cr views for: "
                                + searchQuery + " (total views: " + totalViews + ")");
                    }
                } else {
                    unchangedResultScrolls = 0;
                }
            }
        }

        Assert.assertTrue(totalViews >= targetViews, "Could not reach 10 Cr views for search query: "
                + searchQuery + " (total views: " + totalViews + ")");
        System.out.println("Reached 10 Cr views (" + totalViews + ") for search query: " + searchQuery);
        System.out.println("End Test Case: testCase05");
    }

    private void ensureGuideExpanded(By target) {
        if (!hasVisibleElement(target)) {
            WebElement guideButton = Wrappers.waitForVisibility(
                    driver, By.xpath("//button[@aria-label='Guide']"), DEFAULT_WAIT_SEC);
            if (!"true".equals(guideButton.getAttribute("aria-pressed"))) {
                guideButton.click();
            }
        }
    }

    private void clickGuideItem(By locator) {
        ensureGuideExpanded(locator);
        WebElement element = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT_SEC)).until(webDriver -> {
            for (WebElement candidate : webDriver.findElements(locator)) {
                if (candidate.isDisplayed() && candidate.isEnabled()) {
                    return candidate;
                }
            }
            return null;
        });
        Wrappers.scrollIntoView(driver, element);
        element.click();
    }

    private void openGuideItem(By locator, String fallbackUrl) {
        try {
            clickGuideItem(locator);
        } catch (TimeoutException e) {
            System.out.println("Guide item unavailable; opening its YouTube page directly: " + fallbackUrl);
            driver.get(fallbackUrl);
        }
    }

    private boolean hasVisibleElement(By locator) {
        for (WebElement element : driver.findElements(locator)) {
            if (element.isDisplayed()) {
                return true;
            }
        }
        return false;
    }

    private String getVisibleText(WebElement element) {
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("textContent");
        }
        return text == null ? "" : text.trim();
    }

    private String getVideoId(WebElement video) {
        String videoId = video.getAttribute("video-id");
        if (videoId != null && !videoId.trim().isEmpty()) {
            return videoId.trim();
        }

        List<WebElement> links = video.findElements(
                By.xpath(".//a[contains(@href,'/watch') or contains(@href,'/shorts/') or contains(@href,'youtu.be/')]"));
        for (WebElement link : links) {
            String href = link.getAttribute("href");
            if (href == null || href.trim().isEmpty()) {
                continue;
            }
            Matcher matcher = VIDEO_ID_PATTERN.matcher(href);
            return matcher.find() ? matcher.group(1) : href;
        }
        return "";
    }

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
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();
    }
}