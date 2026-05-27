package com.example.demo1.patron_strategy;

import com.example.demo1.modelo.EmpleadoNomina;
import java.util.List;

public class SumaSimpleStrategy implements CalculoSalarioStrategy {

    @Override
    public double calcular(List<EmpleadoNomina> empleados, String descripcion) {
        double total = 0;
        for (EmpleadoNomina emp : empleados) {
            total += emp.getSalario();
        }
        return total;
    }

    @Override
    public String getNombre() {
        return "Suma simple";
    }
}
