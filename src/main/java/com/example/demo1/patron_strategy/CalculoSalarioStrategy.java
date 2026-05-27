package com.example.demo1.patron_strategy;

import com.example.demo1.modelo.EmpleadoNomina;
import java.util.List;

// patron Strategy: permite cambiar la forma de calcular el total sin tocar el controlador
public interface CalculoSalarioStrategy {
    double calcular(List<EmpleadoNomina> empleados, String descripcion);
    String getNombre();
}
