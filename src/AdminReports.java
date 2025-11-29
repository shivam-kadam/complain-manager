import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.SimpleDateFormat;

import com.toedter.calendar.JDateChooser;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class AdminReports extends JFrame {
    private JComboBox<String> statusFilter;
    private JDateChooser fromDateChooser, toDateChooser;
    private JButton generateReportButton, backButton;
    private JLabel statusLabel;
    private int adminId;

    public AdminReports(int adminId) {
        this.adminId = adminId;

        // Theme colors
        Color primaryColor = new Color(0, 51, 102);
        Color buttonBlue = new Color(0, 102, 204);
        Color lightBg = new Color(240, 248, 255);
        Color softRed = new Color(255, 77, 77);

        getContentPane().setBackground(lightBg);
        setTitle("Admin Reports - PDF Generator");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel title = new JLabel("Generate Complaint Report (PDF)");
        title.setFont(new Font("Verdana", Font.BOLD, 20));
        title.setForeground(primaryColor);
        title.setBounds(100, 20, 400, 30);
        add(title);

        JLabel statusLbl = new JLabel("Status:");
        statusLbl.setBounds(80, 70, 60, 25);
        add(statusLbl);

        statusFilter = new JComboBox<>(new String[]{"All", "Pending", "In Progress", "Resolved", "Rejected"});
        statusFilter.setBounds(150, 70, 150, 25);
        add(statusFilter);

        JLabel fromLbl = new JLabel("From Date:");
        fromLbl.setBounds(80, 110, 80, 25);
        add(fromLbl);

        fromDateChooser = new JDateChooser();
        fromDateChooser.setBounds(150, 110, 150, 25);
        fromDateChooser.setDateFormatString("yyyy-MM-dd");
        add(fromDateChooser);

        JLabel toLbl = new JLabel("To Date:");
        toLbl.setBounds(320, 110, 60, 25);
        add(toLbl);

        toDateChooser = new JDateChooser();
        toDateChooser.setBounds(380, 110, 150, 25);
        toDateChooser.setDateFormatString("yyyy-MM-dd");
        add(toDateChooser);

        generateReportButton = new JButton("Generate PDF");
        generateReportButton.setBounds(150, 160, 180, 40);
        generateReportButton.setBackground(buttonBlue);
        generateReportButton.setForeground(Color.white);
        generateReportButton.setFocusPainted(false);
        add(generateReportButton);

        backButton = new JButton("Back");
        backButton.setBounds(350, 160, 100, 40);
        backButton.setBackground(softRed);
        backButton.setForeground(Color.white);
        backButton.setFocusPainted(false);
        add(backButton);

        statusLabel = new JLabel("", JLabel.CENTER);
        statusLabel.setBounds(50, 220, 500, 30);
        add(statusLabel);

        generateReportButton.addActionListener(e -> generatePDFReport());
        backButton.addActionListener(e -> {
            dispose();
            new AdminDashboard(adminId).setVisible(true);
        });

        setVisible(true);
    }

    private void generatePDFReport() {
        String status = (String) statusFilter.getSelectedItem();

        java.util.Date fromUtilDate = fromDateChooser.getDate();
        java.util.Date toUtilDate = toDateChooser.getDate();

        if ((fromUtilDate == null && toUtilDate != null) || (fromUtilDate != null && toUtilDate == null)) {
            statusLabel.setText("Please fill both From Date and To Date.");
            return;
        }

        if (fromUtilDate != null && toUtilDate != null && fromUtilDate.after(toUtilDate)) {
            statusLabel.setText("From Date cannot be after To Date.");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String fromDate = (fromUtilDate != null) ? sdf.format(fromUtilDate) : "";
        String toDate = (toUtilDate != null) ? sdf.format(toUtilDate) : "";

        StringBuilder query = new StringBuilder(
                "SELECT u.full_name AS user_name, c.title, c.status, " +
                        "IFNULL(a.full_name, 'Unassigned') AS assigned_to, c.date_submitted " +
                        "FROM complaints c " +
                        "LEFT JOIN users u ON c.user_id = u.user_id " +
                        "LEFT JOIN admins a ON c.assigned_to_admin = a.admin_id WHERE 1=1"
        );

        if (!"All".equals(status)) {
            query.append(" AND c.status = '").append(status).append("'");
        }

        if (!fromDate.isEmpty() && !toDate.isEmpty()) {
            query.append(" AND c.date_submitted BETWEEN '").append(fromDate).append("' AND '").append(toDate).append("'");
        }

        query.append(" ORDER BY c.date_submitted DESC");

        try (
                Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
                PreparedStatement pst = conn.prepareStatement(query.toString());
                ResultSet rs = pst.executeQuery()
        ) {
            Document document = new Document();
            String pdfName = "Complaint_Report_" + System.currentTimeMillis() + ".pdf";
            PdfWriter.getInstance(document, new FileOutputStream(pdfName));
            document.open();

            com.itextpdf.text.Font instituteFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20, com.itextpdf.text.Font.BOLD, BaseColor.BLUE);
            Paragraph instituteHeader = new Paragraph("Modern Institute of Business Studies", instituteFont);
            instituteHeader.setAlignment(Element.ALIGN_CENTER);
            instituteHeader.setSpacingAfter(10);
            document.add(instituteHeader);

            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD, BaseColor.DARK_GRAY);
            Paragraph heading = new Paragraph("Complaint Report", titleFont);
            heading.setAlignment(Element.ALIGN_CENTER);
            heading.setSpacingAfter(20);
            document.add(heading);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 3, 2, 3, 3});

            addTableHeader(table);
            addTableData(table, rs);

            document.add(table);
            document.close();

            statusLabel.setText("PDF generated successfully as " + pdfName);
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error generating PDF. Check console for details.");
        }
    }

    private void addTableHeader(PdfPTable table) {
        String[] headers = {"User Name", "Title", "Status", "Assigned To", "Date"};
        for (String headerTitle : headers) {
            PdfPCell header = new PdfPCell();
            header.setBackgroundColor(BaseColor.LIGHT_GRAY);
            header.setBorderWidth(1);
            header.setPhrase(new Phrase(headerTitle));
            table.addCell(header);
        }
    }

    private void addTableData(PdfPTable table, ResultSet rs) throws SQLException {
        while (rs.next()) {
            table.addCell(rs.getString("user_name"));
            table.addCell(rs.getString("title"));
            table.addCell(rs.getString("status"));
            table.addCell(rs.getString("assigned_to"));
            table.addCell(rs.getDate("date_submitted").toString());
        }
    }

    public static void main(String[] args) {
        new AdminReports(1);
    }
}
