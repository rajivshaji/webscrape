package demo.wrappers;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.fasterxml.jackson.databind.ObjectMapper;

public class Wrappers {
    private WebDriver driver;
    private JavascriptExecutor js;
    private WebDriverWait wait;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void clickElement(By locator) {
        WebElement ele = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        js.executeScript("arguments[0].scrollIntoView(true);", ele);
        ele.click();
    }

    public void waitForPageLoadComplete() {
        wait.until(
                driver -> ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete"));
    }

    public void visitUrlnVarify(String url) {
        driver.get(url);
        Assert.assertEquals(driver.getCurrentUrl(), url, "Unverified URL");
        System.out.println("Verified Url: " + url);
        Assert.assertEquals(js.executeScript("return document.readyState"), "complete", "Page not fully loaded");
    }

    public String getTextObj(WebElement ele) {
        return ele.getText();
    }

    // Convert ArrayList to Json
    public void JsonConverter(String jsonfileName, ArrayList<HashMap<String, Object>> ArrayList) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String userDir = System.getProperty("user.dir");
            File jsonFile = new File(userDir + "/src/test/resources/" + jsonfileName + ".json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, ArrayList);
            System.out.println("JSON data written to: " + jsonFile.getAbsolutePath());
            Assert.assertTrue(jsonFile.length() != 0);
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    public void scrape(String year, WebDriver driver) {
        try {
            WebElement yearLink = driver.findElement(By.id(year));
            String yearLinkedText = yearLink.getText();
            yearLink.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table[@class=\"table\"]")));
            ArrayList<HashMap<String, Object>> movieList = new ArrayList<>();
            List<WebElement> filmRows = driver.findElements(By.xpath("//tr[@class=\"film\"]"));
            int count = 1;
            for (WebElement filmRow : filmRows) {
                String filmTitle = filmRow.findElement(By.xpath("./td[contains(@class,\"title\")]")).getText();
                String nomination = filmRow.findElement(By.xpath("./td[contains(@class,\"nominations\")]")).getText();
                String awards = filmRow.findElement(By.xpath("./td[contains(@class,\"awards\")]")).getText();
                boolean isWinningFlag = (count == 1);

                long epoch = System.currentTimeMillis() / 1000;

                HashMap<String, Object> movieMap = new HashMap<>();
                movieMap.put("epochTime", epoch);
                movieMap.put("year", yearLinkedText);
                movieMap.put("title", filmTitle);
                movieMap.put("nomination", nomination);
                movieMap.put("awards", awards);
                movieMap.put("isWinner", isWinningFlag);
                movieList.add(movieMap);
                count++;
            }
            for (HashMap<String, Object> movieData : movieList) {
                System.out.println(
                        "Epoch Time: " + movieData.get("epochTime") + ", File title: " + movieData.get("title")
                                + ", Nomination: " + movieData.get("nomination")
                                + ", Awards: " + movieData.get("awards")
                                + ", Best Picture: " + movieData.get("isWinner"));
            }
            JsonConverter("award-win-data-" + year, movieList);
        } catch (Exception e2) {
            System.out.println("Web Scrape for Movie list failed.. ");
            e2.printStackTrace();
        }
    }

}
