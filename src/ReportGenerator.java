import net.sf.jasperreports.engine.*;
import java.sql.Connection;
import java.util.Map;

public class ReportGenerator {

    public void generateStudentListPdf(Map<String, Object> params) {
        try {
            Connection conn = DatabaseConnector.getConnection();
            String reportSrcFile = "src/reports/student_report.jrxml";
            // 1. Compile the JRXML file
            JasperReport jasperReport = JasperCompileManager.compileReport(reportSrcFile);
            // 2. Fill the report
            JasperPrint print = JasperFillManager.fillReport(jasperReport, params, conn);
            // 3. Export the report to PDF
            String destPdfFile = "src/reports/StudentList.pdf";
            JasperExportManager.exportReportToPdfFile(print, destPdfFile);
            System.out.println("Report generated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}