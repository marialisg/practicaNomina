package com.example.demo1.Controllers;

import com.example.demo1.Basededatos.Conexion;
import com.example.demo1.modelo.EmpleadoNomina;
import com.example.demo1.patron_strategy.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

import javax.swing.JOptionPane;
import java.awt.Desktop;
import java.io.File;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class CONTROLLER_NominaMG {
    @FXML private DatePicker fechaNomina;
    @FXML private ComboBox<String> cmbPeriodo;
    @FXML private ComboBox<String> cmbMes;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtDescripcion;

    @FXML private Label lblNombre;
    @FXML private Label lblTelefono;
    @FXML private Label lblHorario;
    @FXML private Label lblSalario;

    // tabla temporal
    @FXML private TableView<NominaRow> tablaEmpleados;
    @FXML private TableColumn<NominaRow, String> colIdEmpleado;
    @FXML private TableColumn<NominaRow, String> colNombre;
    @FXML private TableColumn<NominaRow, String> colSalario;
    @FXML private TableColumn<NominaRow, String> colDescripcion;

    @FXML private Label lblTotalSueldo;

    // datos temporale

    private ObservableList<NominaRow> listaEmpleados = FXCollections.observableArrayList();

    private int tempIdEmpleado;
    private String tempNombre;
    private String tempTelefono;
    private String tempHorario;
    private double tempSalario;

    private int idNominaGenerada = -1;

    // patron Strategy: si mañana cambia el calculo, solo cambias esta linea
    private CalculoSalarioStrategy estrategiaActual = new SumaSimpleStrategy();

    @FXML
    public void initialize() {
        cmbPeriodo.setItems(FXCollections.observableArrayList(
                "Primera 15na", "Segunda 15na"
        ));
        cmbMes.setItems(FXCollections.observableArrayList(
                "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        ));

        // tabla de empleados a pagar
        colIdEmpleado.setCellValueFactory(c -> c.getValue().idEmpleado);
        colNombre.setCellValueFactory(c -> c.getValue().nombre);
        colSalario.setCellValueFactory(c -> c.getValue().salario);
        colDescripcion.setCellValueFactory(c -> c.getValue().descripcion);

        lblTotalSueldo.setText("$0.00");
    }


    @FXML
    public void fnBuscar() {
        String nombre = txtBuscar.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Escribe un nombre para buscar.");
            return;
        }

        String sql = "SELECT p.id_persona, p.nombre, p.tel, e.id_empleado, e.horario, e.salario " +
                     "FROM tbl_persona p " +
                     "JOIN tbl_empleado e ON p.id_persona = e.id_persona " +
                     "WHERE p.nombre LIKE ?";

        try (Connection con = Conexion.establecerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                tempIdEmpleado = rs.getInt("id_empleado");
                tempNombre     = rs.getString("nombre");
                tempTelefono   = rs.getString("tel") != null ? rs.getString("tel") : "";
                tempHorario    = rs.getString("horario") != null ? rs.getString("horario") : "";
                tempSalario    = rs.getDouble("salario");

                lblNombre.setText(tempNombre);
                lblTelefono.setText(tempTelefono);
                lblHorario.setText(tempHorario);
                lblSalario.setText(String.format("%.2f", tempSalario));
            } else {
                JOptionPane.showMessageDialog(null, "No se encontro ningun empleado con ese nombre.");
                limpiarInfoEmpleado();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al buscar: " + e.getMessage());
        }
    }


    @FXML
    public void fnAgregar() {
        if (tempNombre == null || tempNombre.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Primero busque un empleado.");
            return;
        }

        for (NominaRow row : listaEmpleados) {
            if (row.idEmpleado.get().equals(String.valueOf(tempIdEmpleado))) {
                JOptionPane.showMessageDialog(null, "Ese empleado ya esta en la lista.");
                return;
            }
        }

        String desc = txtDescripcion.getText().trim();
        EmpleadoNomina emp = new EmpleadoNomina(tempIdEmpleado, tempNombre, tempSalario, desc);
        listaEmpleados.add(new NominaRow(emp));
        actualizarTablaYTotal();

        limpiarInfoEmpleado();
        txtBuscar.clear();
    }

    @FXML
    public void fnCargarTodos() {
        String sql = "SELECT e.id_empleado, p.nombre, e.salario " +
                     "FROM tbl_empleado e " +
                     "JOIN tbl_persona p ON p.id_persona = e.id_persona " +
                     "ORDER BY p.nombre";

        try (Connection con = Conexion.establecerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            listaEmpleados.clear();
            String desc = txtDescripcion.getText().trim();

            while (rs.next()) {
                int idEmp = rs.getInt("id_empleado");
                String nom = rs.getString("nombre");
                double sal = rs.getDouble("salario");
                EmpleadoNomina emp = new EmpleadoNomina(idEmp, nom, sal, desc);
                listaEmpleados.add(new NominaRow(emp));
            }

            actualizarTablaYTotal();
            JOptionPane.showMessageDialog(null, "Se cargaron " + listaEmpleados.size() + " empleados.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar empleados: " + e.getMessage());
        }
    }


    @FXML
    public void fnEliminar() {
        NominaRow seleccionado = tablaEmpleados.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(null, "Seleccione un empleado de la tabla para eliminar.");
            return;
        }

        listaEmpleados.remove(seleccionado);
        actualizarTablaYTotal();
    }


    @FXML
    public void fnGuardar() {
        LocalDate fechaLocal = fechaNomina.getValue();
        String periodo = cmbPeriodo.getValue();
        String descripcion = txtDescripcion.getText().trim();

        if (fechaLocal == null) {
            JOptionPane.showMessageDialog(null, "La fecha es obligatoria.");
            return;
        }
        if (periodo == null) {
            JOptionPane.showMessageDialog(null, "Seleccione un periodo.");
            return;
        }
        if (cmbMes.getValue() == null) {
            JOptionPane.showMessageDialog(null, "Seleccione un mes.");
            return;
        }
        if (listaEmpleados.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Agregue al menos un empleado a la nomina.");
            return;
        }

        double total = estrategiaActual.calcular(
            listaEmpleados.stream().map(NominaRow::getEmpleado).toList(), descripcion
        );

        String sqlNomina  = "INSERT INTO nomina (fecha_nomina, periodo, mes, total_sueldo) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_nomina (id_nomina, id_empleado, sueldo, descripcion) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.establecerConexion()) {
            con.setAutoCommit(false);

            try (PreparedStatement psNomina = con.prepareStatement(sqlNomina, Statement.RETURN_GENERATED_KEYS)) {

                psNomina.setDate(1, Date.valueOf(fechaLocal));
                psNomina.setString(2, periodo);
                psNomina.setString(3, cmbMes.getValue());
                psNomina.setDouble(4, total);
                psNomina.executeUpdate();

                ResultSet rs = psNomina.getGeneratedKeys();
                if (!rs.next()) {
                    throw new SQLException("No se pudo obtener el ID de la nomina.");
                }
                int idNomina = rs.getInt(1);
                idNominaGenerada = idNomina;

                try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle)) {
                    for (NominaRow row : listaEmpleados) {
                        EmpleadoNomina emp = row.getEmpleado();
                        psDetalle.setInt(1, idNomina);
                        psDetalle.setInt(2, emp.getIdEmpleado());
                        psDetalle.setDouble(3, emp.getSalario());
                        psDetalle.setString(4, descripcion);
                        psDetalle.addBatch();
                    }
                    psDetalle.executeBatch();
                }

                con.commit();

                // la pregunta del reporte
                int respuesta = JOptionPane.showConfirmDialog(null,
                    "Nomina guardada correctamente (ID: " + idNomina + ").\nDesea generar el reporte ahora?",
                    "Nomina guardada", JOptionPane.YES_NO_OPTION);
                if (respuesta == JOptionPane.YES_OPTION) {
                    fnGenerarReporte();
                }

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al guardar: " + e.getMessage());
        }
    }

    // generar reporte

    @FXML
    public void fnGenerarReporte() {
        if (idNominaGenerada == -1) {
            JOptionPane.showMessageDialog(null, "Seleccione una nomina de la lista o guarde una nueva.");
            return;
        }

        FileChooser fc = new FileChooser();
        fc.setTitle("Guardar Reporte PDF");
        fc.setInitialFileName("Reporte_Nomina_" + idNominaGenerada + ".pdf");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PDF (*.pdf)", "*.pdf")
        );
        File destino = fc.showSaveDialog(new Stage());
        if (destino == null) return;

        // Generar el PDF en segundo plano para no congelar la pantalla
        File destinoFinal = destino;
        new Thread(() -> {
            try {
                InputStream jrxmlStream = getClass().getResourceAsStream(
                    "/com/example/demo1/reportes/Reporte_Nomina.jrxml"
                );
                if (jrxmlStream == null) {
                    JOptionPane.showMessageDialog(null,
                        "No se encontro el archivo Reporte_Nomina.jrxml en el classpath.");
                    return;
                }

                JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

                Map<String, Object> params = new HashMap<>();
                params.put("id_nomina", idNominaGenerada);
                params.put("REPORT_LOCALE", new java.util.Locale("es", "DO"));

                try (Connection con = Conexion.establecerConexion()) {
                    JasperPrint jasperPrint = JasperFillManager.fillReport(
                        jasperReport, params, con
                    );

                    JRPdfExporter exporter = new JRPdfExporter();
                    exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    exporter.setExporterOutput(
                        new SimpleOutputStreamExporterOutput(destinoFinal)
                    );
                    exporter.exportReport();
                }

                // Abrir y notificar desde el hilo de JavaFX
                javafx.application.Platform.runLater(() -> {
                    try {
                        if (Desktop.isDesktopSupported()) {
                            Desktop.getDesktop().open(destinoFinal);
                        }
                    } catch (Exception ignored) {}
                    JOptionPane.showMessageDialog(null,
                        "PDF generado correctamente:\n" + destinoFinal.getAbsolutePath());
                });

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                    "Error al generar el PDF:\n" + ex.getMessage());
            }
        }).start();
    }


    @FXML
    public void fnLimpiar() {
        fechaNomina.setValue(null);
        cmbPeriodo.setValue(null);
        cmbMes.setValue(null);
        txtBuscar.clear();
        txtDescripcion.clear();
        limpiarInfoEmpleado();
        listaEmpleados.clear();
        actualizarTablaYTotal();
    }

    // metodos

    private void actualizarTablaYTotal() {
        tablaEmpleados.setItems(listaEmpleados);

        double total = estrategiaActual.calcular(
            listaEmpleados.stream().map(NominaRow::getEmpleado).toList(),
            txtDescripcion.getText().trim()
        );
        lblTotalSueldo.setText(String.format("$%.2f", total));
    }

    private void limpiarInfoEmpleado() {
        lblNombre.setText("-");
        lblTelefono.setText("-");
        lblHorario.setText("-");
        lblSalario.setText("-");
        tempNombre = null;
    }

    // empleados a pagar

    public static class NominaRow {
        public final SimpleStringProperty idEmpleado;
        public final SimpleStringProperty nombre;
        public final SimpleStringProperty salario;
        public final SimpleStringProperty descripcion;
        private final EmpleadoNomina empleado;  // modelo subyacente

        public NominaRow(EmpleadoNomina empleado) {
            this.empleado = empleado;
            this.idEmpleado  = new SimpleStringProperty(String.valueOf(empleado.getIdEmpleado()));
            this.nombre      = new SimpleStringProperty(empleado.getNombre());
            this.salario     = new SimpleStringProperty(String.format("%.2f", empleado.getSalario()));
            this.descripcion = new SimpleStringProperty(empleado.getDescripcion());
        }

        public EmpleadoNomina getEmpleado() { return empleado; }
    }

}
