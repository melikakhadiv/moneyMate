package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.TransactionType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.TransactionEntity} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransactionEntityDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private Instant date;

    private String description;

    @NotNull
    private TransactionType type;

    private AccountEntityDTO account;

    private CategoryEntityDTO category;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getDate() {
        return date;
    }

    public void setDate(Instant date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public AccountEntityDTO getAccount() {
        return account;
    }

    public void setAccount(AccountEntityDTO account) {
        this.account = account;
    }

    public CategoryEntityDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryEntityDTO category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransactionEntityDTO)) {
            return false;
        }

        TransactionEntityDTO transactionEntityDTO = (TransactionEntityDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, transactionEntityDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransactionEntityDTO{" +
            "id=" + getId() +
            ", amount=" + getAmount() +
            ", date='" + getDate() + "'" +
            ", description='" + getDescription() + "'" +
            ", type='" + getType() + "'" +
            ", account=" + getAccount() +
            ", category=" + getCategory() +
            "}";
    }
}
