package demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import demo.wrappers.Wrappers;

public class TestCases {
    private WebDriver driver;
    private Wrappers wp;

    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in
     * instructions
     */

    @Test(enabled = true)
    public void testCase01() throws InterruptedException {
        wp.visitUrlnVarify("https://www.scrapethissite.com/pages/");
        WebElement eleHockeyTeam = driver.findElement(
                By.xpath("//div[@id='pages']/section//h3/a[contains(text(),'Hockey Teams:')]"));
        eleHockeyTeam.click();
        wp.waitForPageLoadComplete();

        ArrayList<HashMap<String, Object>> records = new ArrayList<>();
        for (int x = 1; x <= 4; x++) {
            wp.clickElement(By.xpath("//ul[@class=\"pagination\"]/li/a[@href=\"/pages/forms/?page_num=" + x + "\"]"));
            Thread.sleep(3000);
            List<WebElement> rows = driver.findElements(By.xpath("//tr[@class=\"team\"]"));
            for (WebElement row : rows) {
                String teamName = row.findElement(By.xpath("./td[@class=\"name\"]")).getText();
                int year1 = Integer.parseInt(row.findElement(By.xpath("./td[@class=\"year\"]")).getText());
                double winPercentage = Double
                        .parseDouble(row.findElement(By.xpath("./td[contains(@class,\"pct\")]")).getText());

                // Epoch
                long epoch = System.currentTimeMillis() / 1000;
                String epochTime = String.valueOf(epoch);
                if (winPercentage < 0.4) {
                    HashMap<String, Object> dataMap = new HashMap<>();
                    dataMap.put("epochTime", epochTime);
                    dataMap.put("teamName", teamName);
                    dataMap.put("year", year1);
                    dataMap.put("winPercentage", winPercentage);
                    records.add(dataMap);
                }
            }
            if (x < 4) {
                WebElement nextPageElement = driver.findElement(By.xpath("//a[@aria-label=\"Next\"]"));
                nextPageElement.click();
                Thread.sleep(5000);
            }
        }

        // Print the HashMap List
        for (HashMap<String, Object> data : records) {
            System.out.println("Epoch time for scrap: " + data.get("epochTime") + ", Team Name: "
                    + data.get("teamName") + ", Year: " + data.get("year") + ", Win %: " + data.get("winPercentage"));
        }

        wp.JsonConverter("hockey-team-data", records);
    }

    @Test(enabled = true)
    public void testCase02() throws InterruptedException {
        wp.visitUrlnVarify("https://www.scrapethissite.com/pages/");
        WebElement movieLink = driver.findElement(
                By.xpath("//div[@id='pages']/section//h3/a[contains(text(),'Oscar Winning Films:')]"));
        movieLink.click();
        wp.waitForPageLoadComplete();
        wp.scrape("2015", driver);
        wp.scrape("2014", driver);
        wp.scrape("2013", driver);
        wp.scrape("2012", driver);
        wp.scrape("2011", driver);
        wp.scrape("2010", driver);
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
        wp = new Wrappers(driver);
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();

    }
}