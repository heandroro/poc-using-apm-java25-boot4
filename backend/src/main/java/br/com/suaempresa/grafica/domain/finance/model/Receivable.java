package br.com.suaempresa.grafica.domain.finance.model;

import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public final class Receivable {

    private final UUID id;
    private final UUID orderId;
    private final int installmentNumber;
    private final ReceivableStatus status;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final OffsetDateTime paidAt;
    private final Money amount;
    private final Money paidAmount;
    private final String paymentMethod;
    private final String notes;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    private Receivable(
            UUID id,
            UUID orderId,
            int installmentNumber,
            ReceivableStatus status,
            LocalDate issueDate,
            LocalDate dueDate,
            OffsetDateTime paidAt,
            Money amount,
            Money paidAmount,
            String paymentMethod,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        if (installmentNumber <= 0) {
            throw new IllegalArgumentException("installmentNumber must be greater than zero");
        }
        this.installmentNumber = installmentNumber;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.issueDate = Objects.requireNonNull(issueDate, "issueDate must not be null");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate must not be null");
        if (dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("dueDate must not be before issueDate");
        }
        this.paidAt = paidAt;
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        this.paidAmount = Objects.requireNonNull(paidAmount, "paidAmount must not be null");
        if (paidAmount.amount().compareTo(amount.amount()) > 0) {
            throw new IllegalArgumentException("paidAmount must not exceed amount");
        }
        this.paymentMethod = normalize(paymentMethod);
        this.notes = normalize(notes);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Receivable create(
            UUID id,
            UUID orderId,
            int installmentNumber,
            LocalDate issueDate,
            LocalDate dueDate,
            Money amount,
            String notes,
            OffsetDateTime now) {
        return new Receivable(
                id,
                orderId,
                installmentNumber,
                ReceivableStatus.PENDING,
                issueDate,
                dueDate,
                null,
                amount,
                Money.zero(),
                null,
                notes,
                now,
                now);
    }

    public static Receivable restore(
            UUID id,
            UUID orderId,
            int installmentNumber,
            ReceivableStatus status,
            LocalDate issueDate,
            LocalDate dueDate,
            OffsetDateTime paidAt,
            Money amount,
            Money paidAmount,
            String paymentMethod,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new Receivable(
                id,
                orderId,
                installmentNumber,
                status,
                issueDate,
                dueDate,
                paidAt,
                amount,
                paidAmount,
                paymentMethod,
                notes,
                createdAt,
                updatedAt);
    }

    public Receivable registerPayment(Money payment, OffsetDateTime paymentTimestamp, String method, String paymentNotes, OffsetDateTime now) {
        Objects.requireNonNull(payment, "payment must not be null");
        Objects.requireNonNull(now, "now must not be null");
        if (!payment.isPositive()) {
            throw new IllegalArgumentException("payment must be greater than zero");
        }
        if (status == ReceivableStatus.PAID || status == ReceivableStatus.CANCELLED) {
            throw new IllegalStateException("receivable cannot receive payment in current status");
        }

        var updatedPaidAmount = paidAmount.add(payment);
        if (updatedPaidAmount.amount().compareTo(amount.amount()) > 0) {
            throw new IllegalStateException("payment exceeds receivable amount");
        }

        var newStatus = updatedPaidAmount.amount().compareTo(amount.amount()) == 0
                ? ReceivableStatus.PAID
                : ReceivableStatus.PARTIALLY_PAID;

        return new Receivable(
                id,
                orderId,
                installmentNumber,
                newStatus,
                issueDate,
                dueDate,
                paymentTimestamp,
                amount,
                updatedPaidAmount,
                method,
                mergeNotes(paymentNotes),
                createdAt,
                now);
    }

    public Receivable cancel(OffsetDateTime now) {
        Objects.requireNonNull(now, "now must not be null");
        if (status != ReceivableStatus.PENDING) {
            throw new IllegalStateException("only pending receivables can be cancelled");
        }
        return new Receivable(
                id,
                orderId,
                installmentNumber,
                ReceivableStatus.CANCELLED,
                issueDate,
                dueDate,
                paidAt,
                amount,
                paidAmount,
                paymentMethod,
                notes,
                createdAt,
                now);
    }

    public UUID id() {
        return id;
    }

    public UUID orderId() {
        return orderId;
    }

    public int installmentNumber() {
        return installmentNumber;
    }

    public ReceivableStatus status() {
        return status;
    }

    public LocalDate issueDate() {
        return issueDate;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public OffsetDateTime paidAt() {
        return paidAt;
    }

    public Money amount() {
        return amount;
    }

    public Money paidAmount() {
        return paidAmount;
    }

    public Money outstandingAmount() {
        return amount.subtract(paidAmount);
    }

    public String paymentMethod() {
        return paymentMethod;
    }

    public String notes() {
        return notes;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String mergeNotes(String paymentNotes) {
        var normalizedPaymentNotes = normalize(paymentNotes);
        if (normalizedPaymentNotes == null) {
            return notes;
        }
        return normalizedPaymentNotes;
    }
}