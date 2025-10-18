import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.chart.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.text.SimpleDateFormat;

/**
 * Main JavaFX application for the CRM system
 * Provides a tabbed interface for managing clients, projects, and invoices
 */
public class Main extends Application {
    private CRMManager crmManager;
    private TabPane tabPane;

    // Dashboard components
    private Label totalRevenueLabel;
    private Label pendingRevenueLabel;
    private Label activeProjectsLabel;
    private Label activeClientsLabel;
    private PieChart invoiceStatusChart;
    private BarChart<Number, String> projectHoursChart;
    private TableView<Invoice> dashboardPendingInvoicesTable;

    // Calendar component
    private InvoiceCalendar invoiceCalendar;

    @Override
    public void start(Stage primaryStage) {
        // Initialize CRM Manager and load data from file (or sample data if no file exists)
        crmManager = new CRMManager();
        crmManager.loadData();

        // Close database connection on application close
        primaryStage.setOnCloseRequest(event -> {
            crmManager.closeDatabase();
            System.out.println("Application closed. Database connection closed.");
        });

        // Create main layout
        BorderPane mainLayout = new BorderPane();

        // Create menu bar
        MenuBar menuBar = createMenuBar();
        mainLayout.setTop(menuBar);

        // Create tab pane
        tabPane = new TabPane();

        // Create tabs
        // Wrap dashboard in ScrollPane to enable scrolling
        ScrollPane dashboardScroll = new ScrollPane(createDashboard());
        dashboardScroll.setFitToWidth(true);
        dashboardScroll.setStyle("-fx-background-color: transparent;");

        Tab dashboardTab = new Tab("Dashboard", dashboardScroll);
        Tab invoicesTab = new Tab("Invoices", createInvoicesView());
        Tab projectsTab = new Tab("Projects", createProjectsView());
        Tab clientsTab = new Tab("Clients", createClientsView());

        // Make tabs non-closable
        dashboardTab.setClosable(false);
        invoicesTab.setClosable(false);
        projectsTab.setClosable(false);
        clientsTab.setClosable(false);

        tabPane.getTabs().addAll(dashboardTab, invoicesTab, projectsTab, clientsTab);
        mainLayout.setCenter(tabPane);

        // Create scene
        Scene scene = new Scene(mainLayout, 1200, 800);

        primaryStage.setTitle("Business CRM System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Creates the menu bar
     */
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().add(exitItem);

        Menu dataMenu = new Menu("Data");
        MenuItem refreshItem = new MenuItem("Refresh Data");
        refreshItem.setOnAction(e -> refreshAllViews());
        dataMenu.getItems().add(refreshItem);

        menuBar.getMenus().addAll(fileMenu, dataMenu);
        return menuBar;
    }

    /**
     * Creates the dashboard view
     * Displays:
     * - Four colored statistic cards showing key metrics (revenue, projects,
     * clients)
     * - Pending invoices table with quick action buttons
     * - Pie chart showing paid vs pending invoice distribution
     * - Horizontal bar chart showing project hours breakdown (total, paid, pending)
     */
    private VBox createDashboard() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(20));

        // Dashboard title at the top
        Label titleLabel = new Label("Dashboard Overview");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Statistics cards row - displays four key metrics in colored cards
        HBox statsBox = new HBox(15);
        statsBox.setAlignment(Pos.CENTER);

        // Labels that will display the metric values
        totalRevenueLabel = new Label();
        pendingRevenueLabel = new Label();
        activeProjectsLabel = new Label();
        activeClientsLabel = new Label();

        // Create four stat cards with custom colors:
        // Green (#3A9679) for total revenue - shows hours from paid invoices
        VBox revenueCard = createStatCard("Total Revenue (Hours)", totalRevenueLabel, "#3A9679");
        // Red (#E16262) for pending revenue - shows hours from unpaid invoices
        VBox pendingCard = createStatCard("Pending Revenue (Hours)", pendingRevenueLabel, "#E16262");
        // Blue (#11144C) for active projects - shows count of projects with status
        // "Active"
        VBox projectsCard = createStatCard("Active Projects", activeProjectsLabel, "#11144C");
        // Orange (#FABC60) for active clients - shows count of clients with status
        // "Active"
        VBox clientsCard = createStatCard("Active Clients", activeClientsLabel, "#FABC60");

        statsBox.getChildren().addAll(revenueCard, pendingCard, projectsCard, clientsCard);

        // Charts section - displays visual representations of data
        HBox chartsBox = new HBox(20);

        // Invoice Status Pie Chart - shows distribution of paid vs pending invoices
        // Slices colored: Green (#3A9679) for paid, Red (#E16262) for pending
        invoiceStatusChart = new PieChart();
        invoiceStatusChart.setTitle("Invoice Status");

        // Project Hours Bar Chart (Horizontal) - shows hours breakdown per project
        // Three bars per project: Total (Blue), Paid (Green), Pending (Red)
        // Horizontal orientation makes project names easier to read
        NumberAxis xAxis = new NumberAxis();
        CategoryAxis yAxis = new CategoryAxis();
        projectHoursChart = new BarChart<>(xAxis, yAxis);
        projectHoursChart.setTitle("Project Hours Overview");
        xAxis.setLabel("Hours");
        yAxis.setLabel("Project");

        chartsBox.getChildren().addAll(invoiceStatusChart, projectHoursChart);

        // Pending Invoices Section - displays invoices requiring payment
        // Provides quick access to mark invoices as paid
        VBox pendingInvoicesSection = new VBox(10);
        Label pendingInvoicesTitle = new Label("Pending Invoices - Action Required");
        pendingInvoicesTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #E16262;");

        // Create pending invoices table
        // Displays all invoices with status "Pending" that need to be marked as paid
        // Columns: ID, Project Name, Client Name, End Date, Hours Worked, Action Button
        dashboardPendingInvoicesTable = new TableView<>();
        dashboardPendingInvoicesTable.setMaxHeight(250);
        dashboardPendingInvoicesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Invoice ID column - displays the unique invoice identifier
        TableColumn<Invoice, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()));
        idCol.setPrefWidth(50);

        // Project column - displays the name of the project this invoice belongs to
        // Looks up project by ID from the invoice's projectId field
        TableColumn<Invoice, String> projectCol = new TableColumn<>("Project");
        projectCol.setCellValueFactory(cellData -> {
            Project project = crmManager.getProjectById(cellData.getValue().getProjectId());
            return new javafx.beans.property.SimpleStringProperty(
                    project != null ? project.getProjectName() : "Unknown");
        });
        projectCol.setPrefWidth(200);

        // Client column - displays the client name associated with the project
        // Gets the first client from the project's client list
        TableColumn<Invoice, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(cellData -> {
            Project project = crmManager.getProjectById(cellData.getValue().getProjectId());
            if (project != null && !project.getClients().isEmpty()) {
                Client client = project.getClients().get(0);
                return new javafx.beans.property.SimpleStringProperty(
                        client.getFirstName() + " " + client.getLastName());
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });
        clientCol.setPrefWidth(150);

        // End Date column - displays the billing period end date formatted as
        // MM/dd/yyyy
        TableColumn<Invoice, String> endDateCol = new TableColumn<>("End Date");
        endDateCol.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            String dateStr = cellData.getValue().getEndDate() != null ? sdf.format(cellData.getValue().getEndDate())
                    : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        endDateCol.setPrefWidth(100);

        // Hours column - displays total worked hours across all tasks in this invoice
        TableColumn<Invoice, Number> hoursCol = new TableColumn<>("Hours");
        hoursCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getWorkedHours()));
        hoursCol.setPrefWidth(80);

        // Action column - provides "Mark Paid" button to quickly change invoice status
        // Button styled in green (#3A9679) with white text
        TableColumn<Invoice, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(120);
        actionCol.setCellFactory(param -> new TableCell<Invoice, Void>() {
            private final Button markPaidBtn = new Button("Mark Paid");

            {
                markPaidBtn.setStyle("-fx-background-color: #3A9679; -fx-text-fill: white;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Invoice invoice = getTableView().getItems().get(getIndex());
                    markPaidBtn.setOnAction(event -> {
                        crmManager.markInvoicePaid(invoice);
                        updateDashboard();
                    });
                    setGraphic(markPaidBtn);
                }
            }
        });

        dashboardPendingInvoicesTable.getColumns().addAll(idCol, projectCol, clientCol, endDateCol, hoursCol,
                actionCol);

        pendingInvoicesSection.getChildren().addAll(pendingInvoicesTitle, dashboardPendingInvoicesTable);

        // Create calendar section
        invoiceCalendar = new InvoiceCalendar(crmManager);

        dashboard.getChildren().addAll(titleLabel, statsBox, invoiceCalendar, pendingInvoicesSection, chartsBox);

        // Update dashboard data
        updateDashboard();

        return dashboard;
    }

    /**
     * Creates a statistics card
     */
    private VBox createStatCard(String title, Label valueLabel, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 5;");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(250);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        valueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    /**
     * Updates dashboard with current data
     */
    private void updateDashboard() {
        totalRevenueLabel.setText(String.format("%.1f", crmManager.getTotalRevenue()));
        pendingRevenueLabel.setText(String.format("%.1f", crmManager.getTotalPendingRevenue()));
        activeProjectsLabel.setText(String.valueOf(crmManager.getActiveProjectCount()));
        activeClientsLabel.setText(String.valueOf(crmManager.getActiveClientCount()));

        // Update pie chart
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                new PieChart.Data("Paid (" + crmManager.getPaidInvoices().size() + ")",
                        crmManager.getPaidInvoices().size()),
                new PieChart.Data("Pending (" + crmManager.getPendingInvoices().size() + ")",
                        crmManager.getPendingInvoices().size()));
        invoiceStatusChart.setData(pieData);

        // Style pie chart slices and legend
        javafx.application.Platform.runLater(() -> {
            int index = 0;
            for (PieChart.Data data : invoiceStatusChart.getData()) {
                String color = "";
                if (data.getName().startsWith("Pending")) {
                    color = "#E16262";
                } else if (data.getName().startsWith("Paid")) {
                    color = "#3A9679";
                }

                // Style the pie slice
                data.getNode().setStyle("-fx-pie-color: " + color + ";");

                // Style the legend symbol
                final String finalColor = color;
                for (javafx.scene.Node n : invoiceStatusChart.lookupAll(".chart-legend-item")) {
                    if (n instanceof javafx.scene.control.Label) {
                        javafx.scene.control.Label label = (javafx.scene.control.Label) n;
                        if (label.getText().equals(data.getName())) {
                            javafx.scene.Node symbol = label.getGraphic();
                            if (symbol != null) {
                                symbol.setStyle("-fx-background-color: " + finalColor + ";");
                            }
                        }
                    }
                }
                index++;
            }
        });

        // Update bar chart (horizontal - swapped axes)
        XYChart.Series<Number, String> totalSeries = new XYChart.Series<>();
        totalSeries.setName("Total Hours");

        XYChart.Series<Number, String> paidSeries = new XYChart.Series<>();
        paidSeries.setName("Paid Hours");

        XYChart.Series<Number, String> pendingSeries = new XYChart.Series<>();
        pendingSeries.setName("Pending Hours");

        for (Project project : crmManager.getAllProjects()) {
            // For horizontal bar chart: value first, then category
            double pendingHours = project.getTotalHours() - project.getPaidHours();

            XYChart.Data<Number, String> totalData = new XYChart.Data<>(project.getTotalHours(),
                    project.getProjectName());
            XYChart.Data<Number, String> paidData = new XYChart.Data<>(project.getPaidHours(),
                    project.getProjectName());
            XYChart.Data<Number, String> pendingData = new XYChart.Data<>(pendingHours, project.getProjectName());

            totalSeries.getData().add(totalData);
            paidSeries.getData().add(paidData);
            pendingSeries.getData().add(pendingData);
        }

        projectHoursChart.getData().clear();
        projectHoursChart.getData().addAll(totalSeries, paidSeries, pendingSeries);

        // Apply custom CSS for bar chart colors
        javafx.application.Platform.runLater(() -> {
            int seriesIndex = 0;
            for (XYChart.Series<Number, String> series : projectHoursChart.getData()) {
                for (javafx.scene.Node node : projectHoursChart.lookupAll(".series" + seriesIndex)) {
                    if (series.getName().equals("Total Hours")) {
                        node.setStyle("-fx-background-color: #11144C;");
                    } else if (series.getName().equals("Paid Hours")) {
                        node.setStyle("-fx-background-color: #3A9679;");
                    } else if (series.getName().equals("Pending Hours")) {
                        node.setStyle("-fx-background-color: #E16262;");
                    }
                }
                seriesIndex++;
            }
        });

        // Add data labels showing the total values on each bar
        for (XYChart.Series<Number, String> series : projectHoursChart.getData()) {
            for (XYChart.Data<Number, String> data : series.getData()) {
                data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) {
                        Label label = new Label(String.format("%.0f", data.getXValue()));
                        label.setStyle("-fx-font-size: 10px; -fx-text-fill: black;");
                        javafx.scene.layout.StackPane stackPane = (javafx.scene.layout.StackPane) newNode;
                        stackPane.getChildren().add(label);
                    }
                });
            }
        }

        // Update pending invoices table on dashboard
        if (dashboardPendingInvoicesTable != null) {
            ObservableList<Invoice> pendingInvoices = FXCollections
                    .observableArrayList(crmManager.getPendingInvoices());
            dashboardPendingInvoicesTable.setItems(pendingInvoices);
        }
    }

    /**
     * Creates the invoices view with table and controls
     * Displays:
     * - All invoices in a table with filtering options (All/Paid/Pending)
     * - Columns: ID, Project, Start Date, End Date, Hours, Tasks Count, Status,
     * Actions
     * - Action buttons: View Details, Mark Paid/Mark Pending toggle
     * - Add Invoice button (green) to create new invoices
     */
    private VBox createInvoicesView() {
        VBox invoicesView = new VBox(15);
        invoicesView.setPadding(new Insets(20));

        // Header section with title and action buttons
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Invoice Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Add Invoice button - opens dialog to create new invoice with tasks
        // Styled in green (#3A9679) to match revenue theme
        Button addInvoiceBtn = new Button("+ New Invoice");
        addInvoiceBtn.setStyle("-fx-background-color: #3A9679; -fx-text-fill: white;");

        // Refresh button - reloads table data
        Button refreshBtn = new Button("Refresh");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBox.getChildren().addAll(titleLabel, spacer, refreshBtn, addInvoiceBtn);

        // Filter controls - dropdown to filter invoices by status
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        Label filterLabel = new Label("Filter:");
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Paid", "Pending");
        statusFilter.setValue("All");

        filterBox.getChildren().addAll(filterLabel, statusFilter);

        // Create invoice table
        TableView<Invoice> invoiceTable = new TableView<>();
        invoiceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Set up add button action after table and filter are created
        addInvoiceBtn.setOnAction(e -> showAddInvoiceDialog(invoiceTable, statusFilter.getValue()));

        // Invoice ID column
        TableColumn<Invoice, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()));
        idCol.setPrefWidth(50);

        // Project Name column
        TableColumn<Invoice, String> projectCol = new TableColumn<>("Project");
        projectCol.setCellValueFactory(cellData -> {
            Project project = crmManager.getProjectById(cellData.getValue().getProjectId());
            return new javafx.beans.property.SimpleStringProperty(
                    project != null ? project.getProjectName() : "Unknown");
        });
        projectCol.setPrefWidth(150);

        // Start Date column
        TableColumn<Invoice, String> startDateCol = new TableColumn<>("Start Date");
        startDateCol.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            String dateStr = cellData.getValue().getStartDate() != null ? sdf.format(cellData.getValue().getStartDate())
                    : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        startDateCol.setPrefWidth(100);

        // End Date column
        TableColumn<Invoice, String> endDateCol = new TableColumn<>("End Date");
        endDateCol.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            String dateStr = cellData.getValue().getEndDate() != null ? sdf.format(cellData.getValue().getEndDate())
                    : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dateStr);
        });
        endDateCol.setPrefWidth(100);

        // Hours Worked column
        TableColumn<Invoice, Number> hoursCol = new TableColumn<>("Hours");
        hoursCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getWorkedHours()));
        hoursCol.setPrefWidth(80);

        // Tasks Count column
        TableColumn<Invoice, Number> tasksCol = new TableColumn<>("Tasks");
        tasksCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getTasks().size()));
        tasksCol.setPrefWidth(80);

        // Status column
        TableColumn<Invoice, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));
        statusCol.setPrefWidth(100);

        // Actions column
        TableColumn<Invoice, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(150);
        actionsCol.setCellFactory(param -> new TableCell<Invoice, Void>() {
            private final Button toggleBtn = new Button();
            private final Button viewBtn = new Button("View");

            {
                viewBtn.setOnAction(event -> {
                    Invoice invoice = getTableView().getItems().get(getIndex());
                    showInvoiceDetails(invoice);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Invoice invoice = getTableView().getItems().get(getIndex());

                    if ("Paid".equals(invoice.getStatus())) {
                        toggleBtn.setText("Mark Pending");
                        toggleBtn.setStyle("-fx-background-color: #E16262; -fx-text-fill: white;");
                        toggleBtn.setOnAction(event -> {
                            crmManager.markInvoicePending(invoice);
                            refreshInvoiceTable(invoiceTable, statusFilter.getValue());
                            updateDashboard();
                        });
                    } else {
                        toggleBtn.setText("Mark Paid");
                        toggleBtn.setStyle("-fx-background-color: #3A9679; -fx-text-fill: white;");
                        toggleBtn.setOnAction(event -> {
                            crmManager.markInvoicePaid(invoice);
                            refreshInvoiceTable(invoiceTable, statusFilter.getValue());
                            updateDashboard();
                        });
                    }

                    HBox buttons = new HBox(5, viewBtn, toggleBtn);
                    setGraphic(buttons);
                }
            }
        });

        invoiceTable.getColumns().addAll(idCol, projectCol, startDateCol, endDateCol,
                hoursCol, tasksCol, statusCol, actionsCol);

        // Populate table
        refreshInvoiceTable(invoiceTable, "All");

        // Set up filter action
        statusFilter.setOnAction(e -> refreshInvoiceTable(invoiceTable, statusFilter.getValue()));

        // Set up refresh button
        refreshBtn.setOnAction(e -> refreshInvoiceTable(invoiceTable, statusFilter.getValue()));

        invoicesView.getChildren().addAll(headerBox, filterBox, invoiceTable);
        VBox.setVgrow(invoiceTable, Priority.ALWAYS);

        return invoicesView;
    }

    /**
     * Refreshes the invoice table based on filter
     */
    private void refreshInvoiceTable(TableView<Invoice> table, String filter) {
        ObservableList<Invoice> invoices = FXCollections.observableArrayList();

        switch (filter) {
            case "Paid":
                invoices.addAll(crmManager.getPaidInvoices());
                break;
            case "Pending":
                invoices.addAll(crmManager.getPendingInvoices());
                break;
            default:
                invoices.addAll(crmManager.getAllInvoices());
                break;
        }

        table.setItems(invoices);
    }

    /**
     * Shows invoice details in a dialog
     */
    private void showInvoiceDetails(Invoice invoice) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Invoice Details");
        alert.setHeaderText("Invoice #" + invoice.getId());

        Project project = crmManager.getProjectById(invoice.getProjectId());
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

        StringBuilder details = new StringBuilder();
        details.append("Project: ").append(project != null ? project.getProjectName() : "Unknown").append("\n");
        details.append("Start Date: ")
                .append(invoice.getStartDate() != null ? sdf.format(invoice.getStartDate()) : "N/A").append("\n");
        details.append("End Date: ").append(invoice.getEndDate() != null ? sdf.format(invoice.getEndDate()) : "N/A")
                .append("\n");
        details.append("Status: ").append(invoice.getStatus()).append("\n");
        details.append("Total Hours: ").append(invoice.getWorkedHours()).append("\n\n");
        details.append("Tasks:\n");

        for (Task task : invoice.getTasks()) {
            details.append("  - ").append(task.getTitle())
                    .append(" (").append(task.getWorkedHours()).append(" hrs)\n");
        }

        alert.setContentText(details.toString());
        alert.showAndWait();
    }

    /**
     * Creates the projects view with table
     * Displays:
     * - All projects in a table showing progress and completion metrics
     * - Columns: ID, Project Name, Client(s), Status, Total Hours, Paid Hours,
     * Completion %, Actions
     * - Completion % calculated as (Paid Hours / Total Hours) * 100
     * - Add Project button (blue) to create new projects
     * - View Details shows project dates, clients, and notes
     */
    private VBox createProjectsView() {
        VBox projectsView = new VBox(15);
        projectsView.setPadding(new Insets(20));

        // Header section with title and action button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Project Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Add Project button - opens dialog to create new project
        // Styled in blue (#11144C) to match projects theme
        Button addProjectBtn = new Button("+ New Project");
        addProjectBtn.setStyle("-fx-background-color: #11144C; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBox.getChildren().addAll(titleLabel, spacer, addProjectBtn);

        // Create project table
        // Displays all projects with their progress metrics
        TableView<Project> projectTable = new TableView<>();
        projectTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Project ID column - unique identifier
        TableColumn<Project, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()));
        idCol.setPrefWidth(50);

        // Project Name column
        TableColumn<Project, String> nameCol = new TableColumn<>("Project Name");
        nameCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProjectName()));
        nameCol.setPrefWidth(200);

        // Client column
        TableColumn<Project, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(cellData -> {
            String clientNames = cellData.getValue().getClients().stream()
                    .map(c -> c.getFirstName() + " " + c.getLastName())
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("No client");
            return new javafx.beans.property.SimpleStringProperty(clientNames);
        });
        clientCol.setPrefWidth(150);

        // Status column
        TableColumn<Project, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));
        statusCol.setPrefWidth(100);

        // Total Hours column
        TableColumn<Project, Number> totalHoursCol = new TableColumn<>("Total Hours");
        totalHoursCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getTotalHours()));
        totalHoursCol.setPrefWidth(100);

        // Paid Hours column
        TableColumn<Project, Number> paidHoursCol = new TableColumn<>("Paid Hours");
        paidHoursCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPaidHours()));
        paidHoursCol.setPrefWidth(100);

        // Completion % column
        TableColumn<Project, String> completionCol = new TableColumn<>("Completion");
        completionCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.1f%%", cellData.getValue().getPercentageCompleted())));
        completionCol.setPrefWidth(100);

        // Actions column
        TableColumn<Project, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(100);
        actionsCol.setCellFactory(param -> new TableCell<Project, Void>() {
            private final Button viewBtn = new Button("View Details");

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Project project = getTableView().getItems().get(getIndex());
                    viewBtn.setOnAction(event -> showProjectDetails(project));
                    setGraphic(viewBtn);
                }
            }
        });

        projectTable.getColumns().addAll(idCol, nameCol, clientCol, statusCol,
                totalHoursCol, paidHoursCol, completionCol, actionsCol);

        // Populate table
        ObservableList<Project> projects = FXCollections.observableArrayList(crmManager.getAllProjects());
        projectTable.setItems(projects);

        // Set up add button action after table is created
        addProjectBtn.setOnAction(e -> showAddProjectDialog(projectTable));

        projectsView.getChildren().addAll(headerBox, projectTable);
        VBox.setVgrow(projectTable, Priority.ALWAYS);

        return projectsView;
    }

    /**
     * Shows project details in a dialog
     */
    private void showProjectDetails(Project project) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Project Details");
        alert.setHeaderText(project.getProjectName());

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

        StringBuilder details = new StringBuilder();
        details.append("Project ID: ").append(project.getId()).append("\n");
        details.append("Status: ").append(project.getStatus()).append("\n");
        details.append("Start Date: ")
                .append(project.getStartDate() != null ? sdf.format(project.getStartDate()) : "N/A").append("\n");
        details.append("End Date: ").append(project.getEndDate() != null ? sdf.format(project.getEndDate()) : "N/A")
                .append("\n");
        details.append("Total Hours: ").append(project.getTotalHours()).append("\n");
        details.append("Paid Hours: ").append(project.getPaidHours()).append("\n");
        details.append("Completion: ").append(String.format("%.1f%%", project.getPercentageCompleted())).append("\n\n");

        details.append("Clients:\n");
        for (Client client : project.getClients()) {
            details.append("  - ").append(client.getFirstName()).append(" ")
                    .append(client.getLastName()).append(" (").append(client.getCompanyName()).append(")\n");
        }

        details.append("\nNotes: ").append(project.getNotes().size()).append(" notes");

        alert.setContentText(details.toString());
        alert.showAndWait();
    }

    /**
     * Creates the clients view with table
     * Displays:
     * - All clients in a table with filtering options (All/Active/Prospect/Former)
     * - Columns: ID, Name, Company, Email, Status, Projects Count, Hourly Rate,
     * Actions
     * - Add Client button (orange) to create new clients
     * - View Details shows full client information and associated projects
     * - Filter dropdown to show clients by status
     */
    private VBox createClientsView() {
        VBox clientsView = new VBox(15);
        clientsView.setPadding(new Insets(20));

        // Header section with title and action button
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Client Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Add Client button - opens dialog to create new client
        // Styled in orange (#FABC60) to match clients theme
        Button addClientBtn = new Button("+ New Client");
        addClientBtn.setStyle("-fx-background-color: #FABC60; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBox.getChildren().addAll(titleLabel, spacer, addClientBtn);

        // Filter controls - dropdown to filter clients by status
        // Options: All, Active, Prospect, Former
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        Label filterLabel = new Label("Filter by Status:");
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Active", "Prospect", "Former");
        statusFilter.setValue("All");

        filterBox.getChildren().addAll(filterLabel, statusFilter);

        // Create client table
        // Displays client information and business metrics
        TableView<Client> clientTable = new TableView<>();
        clientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Client ID column - unique identifier
        TableColumn<Client, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()));
        idCol.setPrefWidth(50);

        // Name column
        TableColumn<Client, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getFirstName() + " " + cellData.getValue().getLastName()));
        nameCol.setPrefWidth(150);

        // Company column
        TableColumn<Client, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCompanyName()));
        companyCol.setPrefWidth(150);

        // Email column
        TableColumn<Client, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmailAddress()));
        emailCol.setPrefWidth(180);

        // Status column
        TableColumn<Client, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getClientStatus()));
        statusCol.setPrefWidth(100);

        // Projects Count column
        TableColumn<Client, Number> projectsCol = new TableColumn<>("Projects");
        projectsCol.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getProjects().size()));
        projectsCol.setPrefWidth(80);

        // Hourly Rate column
        TableColumn<Client, String> rateCol = new TableColumn<>("Hourly Rate");
        rateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                String.format("$%.2f", cellData.getValue().getHourlyRate())));
        rateCol.setPrefWidth(100);

        // Actions column
        TableColumn<Client, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(100);
        actionsCol.setCellFactory(param -> new TableCell<Client, Void>() {
            private final Button viewBtn = new Button("View Details");

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Client client = getTableView().getItems().get(getIndex());
                    viewBtn.setOnAction(event -> showClientDetails(client));
                    setGraphic(viewBtn);
                }
            }
        });

        clientTable.getColumns().addAll(idCol, nameCol, companyCol, emailCol,
                statusCol, projectsCol, rateCol, actionsCol);

        // Populate table
        refreshClientTable(clientTable, "All");

        // Set up filter action
        statusFilter.setOnAction(e -> refreshClientTable(clientTable, statusFilter.getValue()));

        // Set up add button action after table and filter are created
        addClientBtn.setOnAction(e -> showAddClientDialog(clientTable, statusFilter.getValue()));

        clientsView.getChildren().addAll(headerBox, filterBox, clientTable);
        VBox.setVgrow(clientTable, Priority.ALWAYS);

        return clientsView;
    }

    /**
     * Refreshes the client table based on filter
     */
    private void refreshClientTable(TableView<Client> table, String filter) {
        ObservableList<Client> clients = FXCollections.observableArrayList();

        if ("All".equals(filter)) {
            clients.addAll(crmManager.getAllClients());
        } else {
            for (Client client : crmManager.getAllClients()) {
                if (filter.equals(client.getClientStatus())) {
                    clients.add(client);
                }
            }
        }

        table.setItems(clients);
    }

    /**
     * Shows client details in a dialog
     */
    private void showClientDetails(Client client) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Client Details");
        alert.setHeaderText(client.getFirstName() + " " + client.getLastName());

        StringBuilder details = new StringBuilder();
        details.append("Client ID: ").append(client.getId()).append("\n");
        details.append("Company: ").append(client.getCompanyName()).append("\n");
        details.append("Address: ").append(client.getAddress()).append("\n");
        details.append("Email: ").append(client.getEmailAddress()).append("\n");
        details.append("Status: ").append(client.getClientStatus()).append("\n");
        details.append("Hourly Rate: $").append(String.format("%.2f", client.getHourlyRate())).append("\n");
        details.append("Hours Worked: ").append(client.getHoursWorked()).append("\n\n");

        details.append("Projects:\n");
        if (client.getProjects().isEmpty()) {
            details.append("  No projects assigned\n");
        } else {
            for (Project project : client.getProjects()) {
                details.append("  - ").append(project.getProjectName())
                        .append(" (").append(project.getStatus()).append(")\n");
            }
        }

        details.append("\nInvoices:\n");
        details.append("  Paid: ").append(client.getPaidInvoice().size()).append("\n");
        details.append("  Pending: ").append(client.getPendingInvoice().size());

        alert.setContentText(details.toString());
        alert.showAndWait();
    }

    /**
     * Refreshes all views
     */
    private void refreshAllViews() {
        updateDashboard();
        if (invoiceCalendar != null) {
            invoiceCalendar.refresh();
        }
    }

    /**
     * Shows dialog to add a new client
     * Form fields:
     * - First Name (required)
     * - Last Name (required)
     * - Email (required)
     * - Company Name
     * - Address
     * - Hourly Rate (numeric)
     * - Status dropdown (Active/Prospect/Former, defaults to Prospect)
     * After submission, adds client to CRMManager and refreshes the table
     */
    private void showAddClientDialog(TableView<Client> clientTable, String currentFilter) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle("Add New Client");
        dialog.setHeaderText("Enter client information");

        // Set button types - Add and Cancel
        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Create form using GridPane layout (labels left, inputs right)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField companyField = new TextField();
        companyField.setPromptText("Company Name");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        TextField hourlyRateField = new TextField();
        hourlyRateField.setPromptText("Hourly Rate");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Active", "Prospect", "Former");
        statusCombo.setValue("Prospect");

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Company:"), 0, 3);
        grid.add(companyField, 1, 3);
        grid.add(new Label("Address:"), 0, 4);
        grid.add(addressField, 1, 4);
        grid.add(new Label("Hourly Rate:"), 0, 5);
        grid.add(hourlyRateField, 1, 5);
        grid.add(new Label("Status:"), 0, 6);
        grid.add(statusCombo, 1, 6);

        dialog.getDialogPane().setContent(grid);

        // Convert result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Client client = new Client();
                client.setFirstName(firstNameField.getText());
                client.setLastName(lastNameField.getText());
                client.setEmailAddress(emailField.getText());
                client.setCompanyName(companyField.getText());
                client.setAddress(addressField.getText());
                client.setClientStatus(statusCombo.getValue());
                try {
                    client.setHourlyRate(Double.parseDouble(hourlyRateField.getText()));
                } catch (NumberFormatException e) {
                    client.setHourlyRate(0.0);
                }
                return client;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(client -> {
            crmManager.addClient(client);
            refreshClientTable(clientTable, currentFilter);
            updateDashboard();
        });
    }

    /**
     * Shows dialog to add a new project
     * Form fields:
     * - Project Name (required)
     * - Status dropdown (Active/Planning/Completed/On Hold, defaults to Planning)
     * - Total Hours (numeric, estimated hours for project)
     * - Client dropdown (populated from existing clients)
     * After submission, adds project to CRMManager, sets start date to current
     * date,
     * associates client with project, and refreshes the table
     */
    private void showAddProjectDialog(TableView<Project> projectTable) {
        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle("Add New Project");
        dialog.setHeaderText("Enter project information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Create form using GridPane layout
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Input fields
        TextField projectNameField = new TextField();
        projectNameField.setPromptText("Project Name");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Active", "Planning", "Completed", "On Hold");
        statusCombo.setValue("Planning");
        TextField totalHoursField = new TextField();
        totalHoursField.setPromptText("Total Hours");
        // Client dropdown populated from all existing clients in the system
        ComboBox<Client> clientCombo = new ComboBox<>();
        clientCombo.getItems().addAll(crmManager.getAllClients());
        clientCombo.setPromptText("Select Client");

        grid.add(new Label("Project Name:"), 0, 0);
        grid.add(projectNameField, 1, 0);
        grid.add(new Label("Status:"), 0, 1);
        grid.add(statusCombo, 1, 1);
        grid.add(new Label("Total Hours:"), 0, 2);
        grid.add(totalHoursField, 1, 2);
        grid.add(new Label("Client:"), 0, 3);
        grid.add(clientCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Project project = new Project(0, projectNameField.getText(), statusCombo.getValue());
                project.setStartDate(new java.util.Date());
                try {
                    project.setTotalHours(Double.parseDouble(totalHoursField.getText()));
                } catch (NumberFormatException e) {
                    project.setTotalHours(0.0);
                }
                if (clientCombo.getValue() != null) {
                    project.addClient(clientCombo.getValue());
                }
                return project;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(project -> {
            crmManager.addProject(project);
            projectTable.getItems().setAll(crmManager.getAllProjects());
            updateDashboard();
        });
    }

    /**
     * Shows dialog to add a new invoice
     * Form fields:
     * - Project dropdown (populated from existing projects)
     * - Status dropdown (Paid/Pending, defaults to Pending)
     * - Start Date (billing period start)
     * - End Date (billing period end)
     * - Task Title (name of work performed)
     * - Hours Worked (numeric, hours spent on task)
     * Creates invoice with one task, calculates total worked hours,
     * marks as paid if status is Paid, and refreshes the table
     */
    private void showAddInvoiceDialog(TableView<Invoice> invoiceTable, String currentFilter) {
        Dialog<Invoice> dialog = new Dialog<>();
        dialog.setTitle("Add New Invoice");
        dialog.setHeaderText("Enter invoice information");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<Project> projectCombo = new ComboBox<>();
        projectCombo.getItems().addAll(crmManager.getAllProjects());
        projectCombo.setPromptText("Select Project");
        // Set up cell factory to display project names
        projectCombo.setCellFactory(param -> new ListCell<Project>() {
            @Override
            protected void updateItem(Project item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getProjectName());
                }
            }
        });
        // Set button cell to display project name in the selected value
        projectCombo.setButtonCell(new ListCell<Project>() {
            @Override
            protected void updateItem(Project item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getProjectName());
                }
            }
        });
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Pending", "Paid", "Draft");
        statusCombo.setValue("Pending");

        // Date pickers for start and end dates
        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setValue(java.time.LocalDate.now()); // Default to today
        startDatePicker.setPromptText("Start Date");

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setValue(java.time.LocalDate.now()); // Default to today
        endDatePicker.setPromptText("End Date");

        TextField taskTitleField = new TextField();
        taskTitleField.setPromptText("Task Title");
        TextField hoursField = new TextField();
        hoursField.setPromptText("Hours Worked");

        grid.add(new Label("Project:"), 0, 0);
        grid.add(projectCombo, 1, 0);
        grid.add(new Label("Status:"), 0, 1);
        grid.add(statusCombo, 1, 1);
        grid.add(new Label("Start Date:"), 0, 2);
        grid.add(startDatePicker, 1, 2);
        grid.add(new Label("End Date:"), 0, 3);
        grid.add(endDatePicker, 1, 3);
        grid.add(new Label("Task Title:"), 0, 4);
        grid.add(taskTitleField, 1, 4);
        grid.add(new Label("Hours Worked:"), 0, 5);
        grid.add(hoursField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Invoice invoice = new Invoice();
                if (projectCombo.getValue() != null) {
                    invoice.setProjectId(projectCombo.getValue().getId());
                }
                invoice.setStatus(statusCombo.getValue());

                // Convert LocalDate to Date
                if (startDatePicker.getValue() != null) {
                    invoice.setStartDate(java.sql.Date.valueOf(startDatePicker.getValue()));
                } else {
                    invoice.setStartDate(new java.util.Date());
                }

                if (endDatePicker.getValue() != null) {
                    invoice.setEndDate(java.sql.Date.valueOf(endDatePicker.getValue()));
                } else {
                    invoice.setEndDate(new java.util.Date());
                }

                // Add task
                Task task = new Task();
                task.setTitle(taskTitleField.getText());
                try {
                    task.setWorkedHours(Double.parseDouble(hoursField.getText()));
                } catch (NumberFormatException e) {
                    task.setWorkedHours(0.0);
                }
                invoice.addTask(task);
                invoice.calculateWorkedHours();

                return invoice;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(invoice -> {
            crmManager.addInvoice(invoice);
            if ("Paid".equals(invoice.getStatus())) {
                crmManager.markInvoicePaid(invoice);
            }
            refreshInvoiceTable(invoiceTable, currentFilter);
            updateDashboard();
            // Refresh calendar to show new invoice
            if (invoiceCalendar != null) {
                invoiceCalendar.refresh();
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
