package com.example.proyectofinal;

import java.util.List;
import java.util.stream.Collectors;

public class TransactionManager {

    public static int calcularSaldo(List<BankTransaction> transacciones) {
        return transacciones.stream()
                .mapToInt(t -> t.isDeposito() ? t.getAmount() : -t.getAmount())
                .sum();
    }

    public static List<BankTransaction> filtrarPorTipo(List<BankTransaction> transacciones, String tipo) {
        return transacciones.stream()
                .filter(t -> t.getModo().equalsIgnoreCase(tipo))
                .collect(Collectors.toList());
    }

    public static List<BankTransaction> obtenerRecientes(List<BankTransaction> transacciones, int limite) {
        return transacciones.stream()
                .limit(limite)
                .collect(Collectors.toList());
    }

    public static int totalDepositos(List<BankTransaction> transacciones) {
        return transacciones.stream()
                .filter(BankTransaction::isDeposito)
                .mapToInt(BankTransaction::getAmount)
                .sum();
    }

    public static int totalRetiros(List<BankTransaction> transacciones) {
        return transacciones.stream()
                .filter(BankTransaction::isRetiro)
                .mapToInt(BankTransaction::getAmount)
                .sum();
    }
}