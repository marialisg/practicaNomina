package com.example.demo1.modelo;

// modelo: representa un empleado en la nomina, sin dependencia de JavaFX
public class EmpleadoNomina {
    private int idEmpleado;
    private String nombre;
    private double salario;
    private String descripcion;

    public EmpleadoNomina(int idEmpleado, String nombre, double salario, String descripcion) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.salario = salario;
        this.descripcion = descripcion;
    }

    public int getIdEmpleado()       { return idEmpleado; }
    public String getNombre()        { return nombre; }
    public double getSalario()       { return salario; }
    public String getDescripcion()   { return descripcion; }
}
