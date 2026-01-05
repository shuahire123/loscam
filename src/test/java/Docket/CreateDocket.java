package Docket;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CreateDocket {

    WebDriver driver;
    WebDriverWait wait;
    JavascriptExecutor js;
    String docketNum;

    @BeforeClass
    public void setUp() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        js = (JavascriptExecutor) driver;

        // Navigate to application URL
        driver.get("https://v7dev.loscamonline.com");
        // enter User Name
        driver.findElement(By.xpath("(//input[@id='username'])[1]")).clear();
        driver.findElement(By.xpath("(//input[@id='username'])[1]")).sendKeys("npw.dev2@loscam.au");
        // Click on continue button
        driver.findElement(By.xpath("//button[normalize-space()='Continue']")).click();
        // Click on next
        driver.findElement(By.xpath("//input[@value='Next']")).click();
        // enter password
        driver.findElement(By.xpath("(//input[@id='input60'])[1]")).clear();
        driver.findElement(By.xpath("(//input[@id='input60'])[1]")).sendKeys("T9ya^8,M0R4v^,9");
        // click on verify button
        driver.findElement(By.xpath("(//input[@value='Verify'])[1]")).click();
        // validate that user on Home page
        String HomePageTxt = driver.findElement(By.xpath("//label[@class='transaction-Link']")).getText();
        Assert.assertEquals(HomePageTxt, "Transaction screens");
    }

    @Test
    public void createDocket() {

        // Wait for loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));

        // -------------------- Navigation --------------------

        driver.findElement(By.xpath("//a[@href='/transactionsScreens']")).click();

        driver.findElement(
                        By.xpath("//span[text()='DEV3 DC TO DC DISPATCH OFF']/parent::a"))
                .click();

        // Validate page title
        String pageTitleTxt = driver.findElement(
                        By.xpath("//span[normalize-space()='DEV3 DC TO DC DISPATCH OFF']"))
                .getText();
        Assert.assertEquals(pageTitleTxt, "DEV3 DC TO DC DISPATCH OFF");

        // -------------------- Manual Entry --------------------

        driver.findElement(By.xpath("//button[normalize-space()='Manual Entry']")).click();

        // -------------------- Reference Number --------------------

        driver.findElement(By.id("transaction_reference")).sendKeys("abc");

        // -------------------- Sending Account --------------------

        // Wait for loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));
        WebElement sendingAccount = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("(//div[@class='ng-input'])[1]")));

        js.executeScript("arguments[0].scrollIntoView({block:'center'});", sendingAccount);

        try {
            wait.until(ExpectedConditions.elementToBeClickable(sendingAccount)).click();
        } catch (ElementClickInterceptedException e) {
            js.executeScript("arguments[0].click();", sendingAccount);
        }

        List<WebElement> sendOptions = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.xpath("//div[@class='ng-dropdown-panel-items scroll-host']/descendant::div[@class='ng-option']")));

        for (WebElement acc : sendOptions) {
            if (acc.getText().trim()
                    .equals("DARFIELD FOUR SQUARE SUPERMARKET 245 - DARFIELD 244")) {
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", acc);
                acc.click();
                break;
            }
        }

        // -------------------- Receiving Account --------------------

        // Wait for loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));
        WebElement receivingAccount = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("transaction_receiving_account")));

        js.executeScript("arguments[0].scrollIntoView({block:'center'});", receivingAccount);

        try {
            receivingAccount.click();
        } catch (ElementClickInterceptedException e) {
            js.executeScript("arguments[0].click();", receivingAccount);
        }

        List<WebElement> receiveOptions = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.xpath("//div[@class='ng-dropdown-panel-items scroll-host']/descendant::div[@class='ng-option']")));

        for (WebElement acc : receiveOptions) {
            if (acc.getText().trim().equals("D3 AUSTRALIA PTY LTD - D3")) {
                acc.click();
                break;
            }
        }

        // -------------------- Quantity & Spaces --------------------

        driver.findElement(By.xpath("//input[@type='number']")).sendKeys("4");
        driver.findElement(By.id("transaction_spaces")).sendKeys("abc");

        // -------------------- Date Picker --------------------

        // Wait for loader
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));
        WebElement calOpenButton= driver.findElement(By.id("transaction_transaction_date"));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", calOpenButton);
        wait.until(ExpectedConditions.elementToBeClickable(calOpenButton)).click();
        WebElement yearButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//button[contains(@class,'owl-dt-control-period-button')]")));

        try {
            yearButton.click();
        } catch (ElementClickInterceptedException e) {
            js.executeScript("arguments[0].click();", yearButton);
        }

        int targetYear = 2060;

        while (true) {

            List<WebElement> years = driver.findElements(
                    By.xpath("//tbody[@class='owl-dt-calendar-body']//td"));

            int startYear = Integer.parseInt(years.get(0).getAttribute("aria-label"));
            int endYear = Integer.parseInt(
                    years.get(years.size() - 1).getAttribute("aria-label"));

            if (targetYear < startYear) {
                driver.findElement(
                        By.xpath("//button[contains(@aria-label,'Previous')]")).click();
            } else if (targetYear > endYear) {
                driver.findElement(
                        By.xpath("//button[contains(@aria-label,'Next')]")).click();
            } else {
                driver.findElement(
                        By.xpath("//td[@aria-label='" + targetYear + "']")).click();
                break;
            }
        }

        // Select month
        String expectedMonth = "Feb";
        List<WebElement> months = driver.findElements(
                By.xpath("//tbody[@class='owl-dt-calendar-body']//td/span"));

        for (WebElement month : months) {
            if (month.getText().equalsIgnoreCase(expectedMonth)) {
                month.click();
                break;
            }
        }

        // Select date
        String expectedDate = "15";
        List<WebElement> dates = driver.findElements(
                By.xpath("//span[@class='owl-dt-calendar-cell-content']"));

        for (WebElement date : dates) {
            if (date.getText().equals(expectedDate)) {
                date.click();
                break;
            }
        }

        // -------------------- Hire Profile --------------------
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));

        driver.findElement(By.xpath("(//div[@class='ng-input'])[3]")).click();

        List<WebElement> hireOptions = driver.findElements(
                By.xpath("//div[contains(@id,'a98516b6bab0')]"));

        for (WebElement option : hireOptions) {
            if (option.getText().trim().equals("1_Loscam_EOM")) {
                option.click();
                break;
            }
        }

        // -------------------- Email & Submit --------------------
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", driver.findElement(By.id("transaction_email")));
        driver.findElement(By.id("transaction_email"))
                .sendKeys("abc@gmail.com");
        WebElement SubmitBtn= driver.findElement(
                By.xpath("//input[contains(@class,'submit-btn button-primary')]"));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", SubmitBtn);
        SubmitBtn.click();


        // -------------------- Capture Docket Number --------------------
        docketNum = null;

        Wait<WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(8))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(StaleElementReferenceException.class);

        try {
            docketNum = wait.until(driver -> {
                String pageText = driver.findElement(By.tagName("body")).getText();

                Pattern pattern = Pattern.compile("Docket\\s(LO\\d+)\\screated successfully");
                Matcher matcher = pattern.matcher(pageText);

                if (matcher.find()) {
                    return matcher.group(1); // LO800018670
                }
                return null;
            });

            System.out.println("Captured Docket Number: " + docketNum);

        } catch (TimeoutException e) {
            throw new RuntimeException("Docket number not captured before redirect", e);
        }





    }
    @Test(dependsOnMethods = "createDocket")
    public void searchDocket()
    {	wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));
        //click on docket for search
        driver.findElement(By.xpath("//span[text()='DEV3 DC TO DC DISPATCH OFF']/parent::a")).click();
        //check filter options
        driver.findElement(By.xpath("//a[text()='Filters ']")).click();
        // Get all checkbox inputs whose id starts with 'filter'
        List<WebElement> checkboxes = driver.findElements(
                By.xpath("//input[@type='checkbox' and starts-with(@id,'filter')]")
        );

        System.out.println("===== Selected Filters =====");

        for (WebElement checkbox : checkboxes) {

            // Get id of checkbox
            String checkboxId = checkbox.getAttribute("id");

            // Find corresponding label using 'for' attribute
            WebElement label = driver.findElement(
                    By.xpath("//label[@for='" + checkboxId + "']")
            );

            if (checkbox.isSelected()) {
                System.out.println(label.getText().trim());
            }
        }

        System.out.println("===== Unselected Filters =====");

        for (WebElement checkbox : checkboxes) {

            String checkboxId = checkbox.getAttribute("id");
            WebElement label = driver.findElement(
                    By.xpath("//label[@for='" + checkboxId + "']")
            );

            if (!checkbox.isSelected()) {
                System.out.println(label.getText().trim());
            }
        }
        // close filter box
        driver.findElement(By.xpath("//span[contains(@class,'close-icon ng-star-inserted')]")).click();
        //enter docket number
        driver.findElement(By.xpath("//input[@id='search']")).sendKeys(docketNum);
        //check confirmed checkbox
        driver.findElement(By.xpath("//input[contains(@id,'confirmed')]")).click();
        //click on search button
        driver.findElement(By.xpath("//div[contains(@class,'form-grid-inner')]//a[contains(text(),'Search')]")).click();
        //check status
        String status=driver.findElement(By.xpath("//td[contains(@data-label,'Status:')]")).getText();
        Assert.assertEquals(status.trim(), "Confirmed");
        //click on next button
        driver.findElement(By.xpath("//button[contains(@value,'Next')]")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));
        //validate docket
        //sending account
        String sendingAccountTxt=driver.findElement(By.xpath("//ng-select[contains(@id,'transaction_sending_account')]/descendant::span[contains(@class,'ng-value-label ng-star-inserted')]")).getText();
        Assert.assertEquals(sendingAccountTxt.trim(), "DARFIELD FOUR SQUARE SUPERMARKET 245 - DARFIELD 244");
        //Receiving account
        String ReceivingAccountTxt=driver.findElement(By.xpath("//ng-select[contains(@id,'transaction_receiving_account')]/descendant::span[contains(@class,'ng-value-label ng-star-inserted')]")).getText();
        Assert.assertEquals(ReceivingAccountTxt.trim(), "D3 AUSTRALIA PTY LTD - D3");


    }

       /* @AfterClass
        public void tearDown() {
            if (driver != null) {
                driver.quit();
            }
        }*/
}
