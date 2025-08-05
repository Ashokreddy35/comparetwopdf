package PdfCompareTwo.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import PdfCompareTwo.model.ExcelFile;
import PdfCompareTwo.repository.ExcelFileRepository;

@Service
public class PdfCompareService {

    private final ExcelFileRepository excelFileRepository;

    public PdfCompareService(ExcelFileRepository excelFileRepository) {
        this.excelFileRepository = excelFileRepository;
    }

    public ExcelFile comparePdfsAndSaveExcel(MultipartFile wordPdf, MultipartFile dataPdf) {
        try {
            List<String> words = extractLinesFromPdf(wordPdf);
            String dataText = extractTextFromPdf(dataPdf);

            Map<String, Integer> wordCountMap = new LinkedHashMap<>();
            for (String word : words) {
                int count = countOccurrences(dataText, word);
                wordCountMap.put(word, count);
            }

            byte[] excelData = generateExcel(wordCountMap);

            ExcelFile excelFile = new ExcelFile();
            excelFile.setFileName("comparison_result.xlsx");
            excelFile.setFileData(excelData);
            return excelFileRepository.save(excelFile);

        } catch (Exception e) {
            throw new RuntimeException("Error processing PDF files or generating Excel: " + e.getMessage(), e);
        }
    }

    public ExcelFile getExcelFileById(Long id) {
        try {
            return excelFileRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Excel file not found with ID: " + id));
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving Excel file: " + e.getMessage(), e);
        }
    }

    private List<String> extractLinesFromPdf(MultipartFile pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream())) {
            String text = new PDFTextStripper().getText(document);
            return Arrays.stream(text.split("\\r?\\n"))
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .toList();
        }
    }

    private String extractTextFromPdf(MultipartFile pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile.getInputStream())) {
            return new PDFTextStripper().getText(document).toLowerCase();
        }
    }

    private int countOccurrences(String text, String word) {
        String lowerText = text.toLowerCase();
        String lowerWord = word.toLowerCase();
        int count = 0;
        int index = lowerText.indexOf(lowerWord);
        while (index != -1) {
            count++;
            index = lowerText.indexOf(lowerWord, index + lowerWord.length());
        }
        return count;
    }

    private byte[] generateExcel(Map<String, Integer> wordMap) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Comparison");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Word");
            header.createCell(1).setCellValue("Present");
            header.createCell(2).setCellValue("Count");

            int rowNum = 1;
            for (Map.Entry<String, Integer> entry : wordMap.entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(entry.getValue() > 0 ? "Yes" : "No");
                row.createCell(2).setCellValue(entry.getValue());
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}