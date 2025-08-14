package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.TransactionType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.CategoryEntity} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CategoryEntityDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    @NotNull
    private TransactionType transactionType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CategoryEntityDTO)) {
            return false;
        }

        CategoryEntityDTO categoryEntityDTO = (CategoryEntityDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, categoryEntityDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CategoryEntityDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", transactionType='" + getTransactionType() + "'" +
            "}";
    }
}
