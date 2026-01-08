package com.Framework.TestCase;
import com.Framework.Pages.*;

import org.openqa.selenium.support.PageFactory;
import org.testng.annotations.Test;

import com.Framework.Pages.BaseClass;
import com.Framework.Pages.EnquiryPage;


import utility.ExcelDataReader;

public class TransEnqTest extends BaseClass{
	@Test (priority = 0)
	public void loginApp() throws Exception{
		ExcelDataReader excel = new ExcelDataReader();
		excel.getStringData("Sheet1", 0, 0);
		
		EnquiryPage enquiryPage = PageFactory.initElements(driver, EnquiryPage.class);

		String name       = excel.getStringData("Sheet1", 0, 0);
        String email      = excel.getStringData("Sheet1", 0, 1);
        String country    = excel.getStringData("Sheet1", 0, 2); 
        String category   = excel.getStringData("Sheet1", 0, 3); 
        String preferDate = excel.getStringData("Sheet1", 0, 4); 
        String adults     = excel.getStringData("Sheet1", 0, 5); 

        enquiryPage.EnquireNow(name, email, country, category, preferDate, adults);

	}
	
//	@Test (priority = 1)
//    public void filterPackagesTest() throws Exception {
//        TransIndiaActions enquiryPage = PageFactory.initElements(driver, TransIndiaActions.class);
//
//        String filterName = "Destination";   
//        String option     = "India";        
//
//        enquiryPage.applyFilter(filterName, option);
//    }
//	
//
//	@Test (priority = 2)
//    public void hoverMenuTest() throws Exception {
//		TransIndiaActions enquiryPage = PageFactory.initElements(driver, TransIndiaActions.class);
//
//        String menuName = "Destinations";    
//        String subItem  = "India";          
//
//        enquiryPage.hoverOverMenu(menuName, subItem);
//    }


}
