package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.asserts.SoftAssert;

import java.time.Duration;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */
    WebDriverWait wait;
 
   public   String getMessage(ChromeDriver driver,WebElement element) {
         try{
            
         return element.getText();
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return null;
        }
    
    
   }
 
   public void clickOn(ChromeDriver driver, WebElement element) {
    try{
           element.click();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
   }
   
   public String getTitlePlaylistOnTopMostRight(ChromeDriver driver) {
        try{
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement playlistTitle=wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@class='ytAttributedStringHost ytAttributedStringWhiteSpacePreWrap'][normalize-space()='Grand Theft Auto Series']")));
            return playlistTitle.getText();
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return null;
        }
    
   }
  
}
