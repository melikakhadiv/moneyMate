package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.enumeration.AccountType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.AccountEntity} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AccountEntityDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    @NotNull
    private AccountType type;

    @NotNull
    private BigDecimal balance;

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

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AccountEntityDTO)) {
            return false;
        }

        AccountEntityDTO accountEntityDTO = (AccountEntityDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, accountEntityDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AccountEntityDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", type='" + getType() + "'" +
            ", balance=" + getBalance() +
            "}";
    }
}
