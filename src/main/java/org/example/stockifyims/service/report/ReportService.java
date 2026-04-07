package org.example.stockifyims.service.report;

public interface ReportService {

    byte[] generatePurchaseReport(long id) throws Exception;

    byte[] generateSalesReport(long id) throws Exception;
}
