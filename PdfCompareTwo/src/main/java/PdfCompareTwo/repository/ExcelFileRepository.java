package PdfCompareTwo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import PdfCompareTwo.model.ExcelFile;

public interface ExcelFileRepository extends JpaRepository<ExcelFile, Long> {
}

