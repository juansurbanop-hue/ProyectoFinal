package com.example.proyectofinal;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BankTransaction {
    private String fecha;
    private String modo;
    private int amount;
    private String pin;
    private String cardNumber;


    public BankTransaction() {}

    public BankTransaction(String fecha, String modo, int amount) {
        this.fecha = fecha;
        this.modo = modo;
        this.amount = amount;
    }

    public BankTransaction(String fecha, String modo, int amount, String pin, String cardNumber) {
        this.fecha = fecha;
        this.modo = modo;
        this.amount = amount;
        this.pin = pin;
        this.cardNumber = cardNumber;
    }


    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getModo() {
        return modo;
    }

    public void setModo(String modo) {
        this.modo = modo;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }


    public boolean isDeposito() {
        return "Deposit".equalsIgnoreCase(modo);
    }

    public boolean isRetiro() {
        return "Withdraw".equalsIgnoreCase(modo);
    }

    public String getTipoTransaccion() {
        if (isDeposito()) return "Depósito";
        if (isRetiro()) return "Retiro";
        return modo;
    }

    public String getMontoFormateado() {
        return String.format("$ %,d", amount);
    }

    public String getFechaFormateada() {
        try {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime dateTime = LocalDateTime.parse(fecha, formatter);
            return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (Exception e) {

            return fecha;
        }
    }

    public String getIcono() {
        if (isDeposito()) return "";
        if (isRetiro()) return "";
        return "💳";
    }

    public String getColor() {
        if (isDeposito()) return "#27ae60";
        if (isRetiro()) return "#e74c3c";
        return "#3498db";
    }


    public String getDescripcion() {
        String tipo = isDeposito() ? "Depósito" : "Retiro";
        return String.format("%s de %s", tipo, getMontoFormateado());
    }

    @Override
    public String toString() {
        return String.format("BankTransaction{fecha='%s', modo='%s', amount=%d, pin='%s', cardNumber='%s'}",
                fecha, modo, amount, pin != null ? "***" : "null",
                cardNumber != null ? cardNumber.substring(0, 4) + "****" : "null");
    }

    // Método para crear transacción actual
    public static BankTransaction crearTransaccionActual(String modo, int amount, String pin, String cardNumber) {
        String fechaActual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new BankTransaction(fechaActual, modo, amount, pin, cardNumber);
    }

    // Método para validar transacción
    public boolean esValida() {
        return fecha != null && !fecha.isEmpty() &&
                modo != null && !modo.isEmpty() &&
                amount > 0 &&
                (isDeposito() || isRetiro());
    }
}