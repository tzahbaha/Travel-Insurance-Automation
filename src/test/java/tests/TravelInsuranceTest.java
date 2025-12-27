package tests;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.testng.Assert;


public class TravelInsuranceTest {
    @Test
    public void clickOnFirstPurchase(){
        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver,Duration.ofSeconds(23));

        try {
            driver.get("https://digital.harel-group.co.il/travel-policy");

            By firstPurchaseBtn = By.cssSelector("button[data-hrl-bo='purchase-for-new-customer']");
            wait.until(ExpectedConditions.elementToBeClickable(firstPurchaseBtn)).click();

            By africaBtn = By.cssSelector("[data-hrl-bo='africa']");
            wait.until(ExpectedConditions.elementToBeClickable(africaBtn)).click();

            By nextBtn = By.cssSelector("button[data-hrl-bo='wizard-next-button']");
            wait.until(ExpectedConditions.elementToBeClickable(nextBtn)).click();


            LocalDate departure = LocalDate.now().plusDays(7);
            LocalDate ret = departure.plusDays(30);
            By returnDay = By.cssSelector("button[data-hrl-bo='"+ ret + "']");
            By nextMonthBtn = By.cssSelector("button[data-hrl-bo='arrow-forward']");
            selectDepartureFromCalendar(departure, wait);

            boolean returnVisible = driver.findElements(returnDay).stream().anyMatch(WebElement::isDisplayed);
            if (!returnVisible) {
                WebElement arrow = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(nextMonthBtn))
                        .stream()
                        .filter(WebElement::isDisplayed)
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("arrow-forward button not visible"));

                arrow.click();

                wait.until(d ->
                        d.findElements(returnDay).stream()
                                .anyMatch(WebElement::isDisplayed));
            }
            WebElement dayToClick = driver.findElements(returnDay).stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .orElseThrow();
            dayToClick.click();

            long expectedDays = ChronoUnit.DAYS.between(departure, ret) + 1;

            WebElement totalDaysEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("span[data-hrl-bo='total-days']")
            ));

            wait.until(d -> {
                String t = totalDaysEl.getText();
                return t != null && !t.trim().isEmpty() && !"null".equalsIgnoreCase(t.trim());
            });

            String totalDaysText = totalDaysEl.getText();
            int actualDays = Integer.parseInt(totalDaysText.replaceAll("\\D+", ""));
            Assert.assertEquals((long) actualDays, expectedDays,
                    "Total days mismatch. text='" + totalDaysText + "', departure=" + departure + ", ret=" + ret);
            System.out.println(totalDaysText);


            By forwardBtn = By.cssSelector("button[data-hrl-bo='wizard-next-button']");
            wait.until(ExpectedConditions.elementToBeClickable(forwardBtn)).click();

            By malePic = By.cssSelector("[data-hrl-bo='male_0']");
            wait.until(ExpectedConditions.visibilityOfElementLocated(malePic)).isDisplayed();

        } finally {
            driver.quit();
        }
    }
    private void selectDepartureFromCalendar(LocalDate date ,WebDriverWait wait) {
        String value = date.toString();
        By day = By.cssSelector("[data-hrl-bo='" + value + "']");
        wait.until(ExpectedConditions.elementToBeClickable(day)).click();
    }

}