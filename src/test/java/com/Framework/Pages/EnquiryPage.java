package com.Framework.Pages;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class EnquiryPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public EnquiryPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    @FindBy(xpath = "//a[normalize-space()='Enquire Now']")
    private WebElement btnEnquireNow;

    @FindBy(id = "ERequest_Name")
    private WebElement txtName;

    @FindBy(id = "ERequest_EmailID")
    private WebElement txtEmail;

    @FindBy(id = "ERequest_Country")
    private WebElement ddlCountry;

    @FindBy(id = "ERequest_CategoryOfHotels")
    private WebElement ddlCategory;

    @FindBy(id = "ERequest_PreferDate")
    private WebElement txtPreferDate;

    @FindBy(id = "ERequest_Adults")
    private WebElement ddlAdults;

    @FindBy(id = "ERequest_Mobile")
    private WebElement txtMobile;

    @FindBy(name = "search_btn")
    private WebElement btnSubmit;

    private void openEnquiryForm() {
        wait.until(ExpectedConditions.elementToBeClickable(btnEnquireNow)).click();
        wait.until(ExpectedConditions.visibilityOf(txtName));
    }
    
    

    /**
     * Fill ALL fields and submit.
     */
    public void EnquireNow(String name, String email, String country, String category,
                           String preferDate, String adults) {

        openEnquiryForm();

        type(txtName, name);
        type(txtEmail, email);

        selectByVisibleText(ddlCountry, country);
        selectByVisibleText(ddlCategory, category);

        setDate(txtPreferDate, preferDate); // uses sendKeys, falls back to JS

        selectByVisibleText(ddlAdults, adults);
//        ((JavascriptExecutor)driver).executeScript("scroll(0,1200)");
//        
//        wait.until(ExpectedConditions.elementToBeClickable(btnSubmit)).click();
    }

    // ---------- helpers ----------
    private void type(WebElement el, String text) {
        wait.until(ExpectedConditions.elementToBeClickable(el));
        el.clear();
        el.sendKeys(text);
    }

    private void selectByVisibleText(WebElement dropdown, String visibleText) {
        wait.until(ExpectedConditions.visibilityOf(dropdown));
        Select select = new Select(dropdown);
        select.selectByVisibleText(visibleText);
    }

    private void setDate(WebElement dateInput, String dateValue) {
        try {
            type(dateInput, dateValue);
        } catch (Exception e) {
            try {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].value = arguments[1];", dateInput, dateValue);
            } catch (Exception ignored) {}
        }
    }
}

