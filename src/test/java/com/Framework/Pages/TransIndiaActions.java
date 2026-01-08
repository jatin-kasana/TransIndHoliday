
package com.Framework.Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Action helpers for Trans India Holidays site:
 * - applyFilter(filterName, option)
 * - hoverOverMenu(menuName, subItem)
 *
 * These are implemented here in a separate file as requested.
 */
public class TransIndiaActions {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public TransIndiaActions(WebDriver driver) {
        this.driver = driver;
        this.wait  = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    /**
     * Apply a filter by its visible name and select the given option.
     * Example:
     *   applyFilter("Destination", "India")
     *   applyFilter("Theme", "Luxury")
     *   applyFilter("Duration", "7-10 Days")
     *
     * This tries to locate a filter header element by visible text,
     * expand it if necessary, then click the desired option within its container.
     */
    public void applyFilter(String filterName, String option) {
        waitForPageReady();

        // Locate a filter header element by visible text (label/button/heading/link)
        By filterHeaderBy = By.xpath(String.format(
            "//*[normalize-space()='%s' and (self::label or self::span or self::a or self::button or self::h1 or self::h2 or self::h3)]",
            filterName
        ));
        WebElement filterHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(filterHeaderBy));
        scrollIntoViewCenter(filterHeader);

        // Try to expand/open the filter (if clickable)
        try {
            if (filterHeader.isDisplayed() && filterHeader.isEnabled()) {
                filterHeader.click();
            }
        } catch (Exception ignored) {
            // Not clickable? Some filters open on hover—try a small hover
            new Actions(driver).moveToElement(filterHeader).pause(Duration.ofMillis(150)).perform();
        }

        // Find the nearest filter container ancestor and then the option element by visible text
        WebElement container;
        try {
            container = filterHeader.findElement(By.xpath("./ancestor::*[self::section or self::div][1]"));
        } catch (Exception e) {
            // Fall back to searching the whole page if container logic fails
            container = driver.findElement(By.xpath("//body"));
        }

        By optionBy = By.xpath(String.format(
            ".//*[normalize-space()='%s' and (self::label or self::span or self::a or self::button or self::div)]",
            option
        ));
        WebElement optionEl = wait.until(ExpectedConditions.elementToBeClickable(
            // Search within container if possible
            container.equals(driver.findElement(By.xpath("//body"))) ? optionBy : By.xpath(containerXpath(container) + "/" + optionBy.toString().replace(".//", ""))
        ));

        scrollIntoViewCenter(optionEl);

        // Click with fallback to JS in case of interception
        try {
            optionEl.click();
        } catch (Exception e) {
            jsClick(optionEl);
        }

        // Wait for potential results update (spinners/overlays)
        waitForNoOverlays();
        waitForPageStable();
    }

    /**
     * Hover over a top-level menu and click a sub-item by visible text.
     * Example:
     *   hoverOverMenu("Destinations", "India")
     *   hoverOverMenu("Packages", "Luxury Tours")
     */
    public void hoverOverMenu(String menuName, String subItem) {
        waitForPageReady();

        // Find the top-level menu item within nav
        By menuBy = By.xpath(String.format(
            "//nav//*[normalize-space()='%s' and (self::a or self::span or self::button)]",
            menuName
        ));
        WebElement menuEl = wait.until(ExpectedConditions.visibilityOfElementLocated(menuBy));
        scrollIntoViewCenter(menuEl);

        // Hover to open submenu
        new Actions(driver)
            .moveToElement(menuEl)
            .pause(Duration.ofMillis(250))
            .perform();

        // Locate the submenu item (visible text) within nav and click
        By subItemBy = By.xpath(String.format(
            "//nav//*[normalize-space()='%s' and (self::a or self::span or self::button)]",
            subItem
        ));
        WebElement subEl = wait.until(ExpectedConditions.elementToBeClickable(subItemBy));
        scrollIntoViewCenter(subEl);

        try {
            subEl.click();
        } catch (Exception e) {
            jsClick(subEl);
        }

        waitForPageStable();
    }

    // ----------------- Utilities -----------------

    private void scrollIntoViewCenter(WebElement el) {
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({behavior:'instant',block:'center',inline:'center'});", el
        );
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void waitForPageReady() {
        wait.until(d -> "complete".equals(
            ((JavascriptExecutor) d).executeScript("return document.readyState"))
        );
    }

    private void waitForNoOverlays() {
        // Common overlay/backdrop/spinner selectors—adjust if needed
        By[] overlays = new By[]{
            By.cssSelector(".modal-backdrop.show"),
            By.cssSelector(".modal-backdrop"),
            By.cssSelector(".loader, .loading, .spinner"),
            By.cssSelector(".toast, .notification")
        };
        for (By sel : overlays) {
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(sel));
            } catch (TimeoutException ignored) {}
        }
    }

    private void waitForPageStable() {
        try {
            long y1 = getScrollY();
            Thread.sleep(150);
            long y2 = getScrollY();
            if (y1 != y2) Thread.sleep(150);
        } catch (InterruptedException ignored) {}
    }

    private long getScrollY() {
        Object y = ((JavascriptExecutor) driver).executeScript("return window.scrollY || window.pageYOffset;");
        return (y instanceof Number) ? ((Number) y).longValue() : 0L;
    }

    // Helper to build an XPath to the container element
    private String containerXpath(WebElement container) {
        // Use JS to get a unique CSS path if needed, but here we can return a simple XPath via id or class
        String id = container.getAttribute("id");
        if (id != null && !id.isBlank()) {
            return "//*[@id='" + id + "']";
        }
        String cls = container.getAttribute("class");
        if (cls != null && !cls.isBlank()) {
            // Use the first class to avoid complex matching
            String firstClass = cls.trim().split("\\s+")[0];
            return "//*[contains(@class,'" + firstClass + "')]";
        }
        // Fallback to body
        return "/html/body";
    }
}
