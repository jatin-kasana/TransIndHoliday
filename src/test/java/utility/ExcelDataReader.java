//package utility;
//
//import java.io.File;
//import java.io.FileInputStream;
//
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//public class ExcelDataReader {
//XSSFWorkbook wb;
//	
//	public ExcelDataReader() {
//		
//	
//		File src = new File("C:\\Selenium-Programs\\TransIndHoliday\\TestData\\CoforgeTestData.xlsx");
//		try {
//			
//			FileInputStream fis = new FileInputStream(src);
//			wb = new XSSFWorkbook(fis);
//			
//		}catch(Exception e) {
//			System.out.println("Unable to Open File "+e.getMessage());
//		}
//	
//	}
//	
//	public String getStringData(int sheetIndex , int row , int column) {
//		return wb.getSheetAt(sheetIndex).getRow(row).getCell(column).getStringCellValue();
//	}
//	
//	
//	public String getStringData(String sheetName , int row , int column) {
//		return wb.getSheet(sheetName).getRow(row).getCell(column).getStringCellValue();
//	}
//	
//	public double getNumericData(String sheetName , int row , int column) {
//		return wb.getSheet(sheetName).getRow(row).getCell(column).getNumericCellValue();
//	}
// 
//	
//	
//}





package utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Excel reader that safely returns strings for ANY cell type using DataFormatter.
 * - Supports sheetName and sheetIndex overloads as in your original class.
 * - Evaluates formulas via FormulaEvaluator.
 * - Avoids IllegalStateException when reading numeric/date/boolean/formula cells.
 */
public class ExcelDataReader {

    private final XSSFWorkbook wb;
    private final DataFormatter formatter;
    private final FormulaEvaluator evaluator;

    // Update path if needed
    private static final String EXCEL_PATH =
            "C:\\Selenium-Programs\\TransIndHoliday\\TestData\\CoforgeTestData.xlsx";

    public ExcelDataReader() {
        XSSFWorkbook workbook;
        try (InputStream fis = new FileInputStream(new File(EXCEL_PATH))) {
            workbook = new XSSFWorkbook(fis);
        } catch (Exception e) {
            throw new RuntimeException("Unable to open Excel file: " + EXCEL_PATH + " | " + e.getMessage(), e);
        }
        this.wb = workbook;
        this.formatter = new DataFormatter(); // returns values as shown in Excel
        this.evaluator = wb.getCreationHelper().createFormulaEvaluator();
    }

    /** Returns cell as String for sheet index. */
    public String getStringData(int sheetIndex , int row , int column) {
        Sheet sheet = wb.getSheetAt(sheetIndex);
        return getCellAsString(sheet, row, column);
    }

    /** Returns cell as String for sheet name. */
    public String getStringData(String sheetName , int row , int column) {
        Sheet sheet = wb.getSheet(sheetName);
        if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);
        return getCellAsString(sheet, row, column);
    }

    /** Returns numeric value; if cell is non-numeric, tries to parse the displayed string. */
    public double getNumericData(String sheetName , int row , int column) {
        Sheet sheet = wb.getSheet(sheetName);
        if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);
        String val = getCellAsString(sheet, row, column);
        if (val == null || val.isEmpty()) return 0d;
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            String digits = val.replaceAll("[^0-9.]", "");
            if (digits.isEmpty()) return 0d;
            try {
                return Double.parseDouble(digits);
            } catch (NumberFormatException ex) {
                return 0d;
            }
        }
    }

    /** Close workbook when done. */
    public void close() {
        try { wb.close(); } catch (Exception ignored) {}
    }

    // ---------- Internal helper ----------

    private String getCellAsString(Sheet sheet, int rowIndex, int colIndex) {
        if (sheet == null) return "";
        Row row = sheet.getRow(rowIndex);
        if (row == null) return "";
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";

        // DataFormatter + evaluator gives a string exactly like Excel shows it (and resolves formulas).
        String text = formatter.formatCellValue(cell, evaluator);
        return (text == null) ? "" : text.trim();
    }
}


