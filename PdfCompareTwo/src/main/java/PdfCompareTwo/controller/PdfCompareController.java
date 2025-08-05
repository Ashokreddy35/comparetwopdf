package PdfCompareTwo.controller;


import PdfCompareTwo.model.ExcelFile;
import PdfCompareTwo.service.PdfCompareService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/compare")
public class PdfCompareController {

    private final PdfCompareService pdfCompareService;

    public PdfCompareController(PdfCompareService pdfCompareService) {
        this.pdfCompareService = pdfCompareService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> compareAndUpload(
            @RequestParam("wordPdf") MultipartFile wordPdf,
            @RequestParam("dataPdf") MultipartFile dataPdf) {

        ExcelFile file = pdfCompareService.comparePdfsAndSaveExcel(wordPdf, dataPdf);
        return ResponseEntity.ok("Excel file saved with ID: " + file.getId());
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadExcel(@PathVariable Long id) {
        ExcelFile file = pdfCompareService.getExcelFileById(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file.getFileData());
    }
}

