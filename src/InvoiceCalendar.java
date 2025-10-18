import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * A 2-week calendar view displaying invoices
 * - Green boxes for paid invoices
 * - Yellow boxes for draft invoices
 * - Orange boxes for pending invoices
 * - Red boxes for overdue invoices
 * - Shows invoice number and project name
 */
public class InvoiceCalendar extends VBox {
    private CRMManager crmManager;
    private GridPane calendarGrid;
    private Date startDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d");
    private SimpleDateFormat dayOfWeekFormat = new SimpleDateFormat("EEE");

    public InvoiceCalendar(CRMManager crmManager) {
        this.crmManager = crmManager;
        this.setSpacing(15);
        this.setPadding(new Insets(20));

        // Calculate start date (beginning of current week - Sunday)
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        this.startDate = cal.getTime();

        createCalendar();
    }

    private void createCalendar() {
        // Title
        Label titleLabel = new Label("Invoice Calendar - 2 Week View");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Create calendar grid
        calendarGrid = new GridPane();
        calendarGrid.setHgap(5);
        calendarGrid.setVgap(5);
        calendarGrid.setPadding(new Insets(10));

        // Day of week headers
        String[] daysOfWeek = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
        for (int col = 0; col < 7; col++) {
            Label dayHeader = new Label(daysOfWeek[col]);
            dayHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            dayHeader.setMaxWidth(Double.MAX_VALUE);
            dayHeader.setAlignment(Pos.CENTER);
            calendarGrid.add(dayHeader, col, 0);
        }

        // Create 2 weeks of calendar cells (2 rows of 7 days)
        for (int week = 0; week < 2; week++) {
            for (int day = 0; day < 7; day++) {
                int dayOffset = (week * 7) + day;
                VBox dayCell = createDayCell(dayOffset);
                calendarGrid.add(dayCell, day, week + 1);
            }
        }

        // Make columns expand equally
        for (int i = 0; i < 7; i++) {
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setHgrow(Priority.ALWAYS);
            colConstraints.setMinWidth(150);
            colConstraints.setPrefWidth(150);
            calendarGrid.getColumnConstraints().add(colConstraints);
        }

        // Make rows expand
        for (int i = 0; i < 3; i++) {
            RowConstraints rowConstraints = new RowConstraints();
            if (i > 0) { // Not the header row
                rowConstraints.setVgrow(Priority.ALWAYS);
                rowConstraints.setMinHeight(150);
            }
            calendarGrid.getRowConstraints().add(rowConstraints);
        }

        this.getChildren().addAll(titleLabel, calendarGrid);
        VBox.setVgrow(calendarGrid, Priority.ALWAYS);
    }

    private VBox createDayCell(int dayOffset) {
        VBox dayCell = new VBox(5);
        dayCell.setPadding(new Insets(5));
        dayCell.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-background-color: white;");
        dayCell.setMaxWidth(Double.MAX_VALUE);
        dayCell.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(dayCell, Priority.ALWAYS);

        // Calculate the date for this cell
        Calendar cal = Calendar.getInstance();
        cal.setTime(startDate);
        cal.add(Calendar.DAY_OF_MONTH, dayOffset);
        Date cellDate = cal.getTime();

        // Date label
        Label dateLabel = new Label(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));
        dateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        dayCell.getChildren().add(dateLabel);

        // Add invoices for this date
        List<Invoice> dayInvoices = getInvoicesForDate(cellDate);
        for (Invoice invoice : dayInvoices) {
            HBox invoiceBox = createInvoiceBox(invoice);
            dayCell.getChildren().add(invoiceBox);
        }

        return dayCell;
    }

    private HBox createInvoiceBox(Invoice invoice) {
        HBox invoiceBox = new HBox(5);
        invoiceBox.setPadding(new Insets(5));
        invoiceBox.setMaxWidth(Double.MAX_VALUE);

        // Determine color based on status
        String backgroundColor;
        if ("Paid".equals(invoice.getStatus())) {
            backgroundColor = "#E8F5E9"; // Light green background
            invoiceBox.setStyle("-fx-background-color: " + backgroundColor + "; " +
                              "-fx-border-color: #4CAF50; -fx-border-width: 1; " +
                              "-fx-background-radius: 3; -fx-border-radius: 3;");
        } else if ("Draft".equals(invoice.getStatus())) {
            backgroundColor = "#FFFDE7"; // Light yellow background for draft
            invoiceBox.setStyle("-fx-background-color: " + backgroundColor + "; " +
                              "-fx-border-color: #FDD835; -fx-border-width: 1; " +
                              "-fx-background-radius: 3; -fx-border-radius: 3;");
        } else {
            // Check if overdue (for Pending status)
            Date today = new Date();
            boolean isOverdue = invoice.getEndDate() != null && invoice.getEndDate().before(today);

            if (isOverdue) {
                backgroundColor = "#FFEBEE"; // Light red background for overdue
                invoiceBox.setStyle("-fx-background-color: " + backgroundColor + "; " +
                                  "-fx-border-color: #F44336; -fx-border-width: 1; " +
                                  "-fx-background-radius: 3; -fx-border-radius: 3;");
            } else {
                backgroundColor = "#FFF3E0"; // Light orange for pending
                invoiceBox.setStyle("-fx-background-color: " + backgroundColor + "; " +
                                  "-fx-border-color: #FF9800; -fx-border-width: 1; " +
                                  "-fx-background-radius: 3; -fx-border-radius: 3;");
            }
        }

        // Get project name
        Project project = crmManager.getProjectById(invoice.getProjectId());
        String projectName = project != null ? project.getProjectName() : "Unknown";

        // Create label with invoice number and project name
        Label invoiceLabel = new Label("#" + invoice.getId() + " " + projectName);
        invoiceLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #333333;");
        invoiceLabel.setWrapText(true);
        invoiceLabel.setMaxWidth(Double.MAX_VALUE);

        invoiceBox.getChildren().add(invoiceLabel);
        HBox.setHgrow(invoiceLabel, Priority.ALWAYS);

        return invoiceBox;
    }

    private List<Invoice> getInvoicesForDate(Date date) {
        List<Invoice> invoicesForDay = new ArrayList<>();

        Calendar cellCal = Calendar.getInstance();
        cellCal.setTime(date);
        cellCal.set(Calendar.HOUR_OF_DAY, 0);
        cellCal.set(Calendar.MINUTE, 0);
        cellCal.set(Calendar.SECOND, 0);
        cellCal.set(Calendar.MILLISECOND, 0);

        for (Invoice invoice : crmManager.getAllInvoices()) {
            // Check if invoice end date matches this date
            if (invoice.getEndDate() != null) {
                Calendar invCal = Calendar.getInstance();
                invCal.setTime(invoice.getEndDate());
                invCal.set(Calendar.HOUR_OF_DAY, 0);
                invCal.set(Calendar.MINUTE, 0);
                invCal.set(Calendar.SECOND, 0);
                invCal.set(Calendar.MILLISECOND, 0);

                if (cellCal.get(Calendar.YEAR) == invCal.get(Calendar.YEAR) &&
                    cellCal.get(Calendar.DAY_OF_YEAR) == invCal.get(Calendar.DAY_OF_YEAR)) {
                    invoicesForDay.add(invoice);
                }
            }
        }

        return invoicesForDay;
    }

    /**
     * Refresh the calendar to show updated invoice data
     */
    public void refresh() {
        this.getChildren().clear();
        createCalendar();
    }
}
