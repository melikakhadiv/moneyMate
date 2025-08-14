package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AccountEntityTestSamples.*;
import static com.mycompany.myapp.domain.CategoryEntityTestSamples.*;
import static com.mycompany.myapp.domain.TransactionEntityTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TransactionEntityTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TransactionEntity.class);
        TransactionEntity transactionEntity1 = getTransactionEntitySample1();
        TransactionEntity transactionEntity2 = new TransactionEntity();
        assertThat(transactionEntity1).isNotEqualTo(transactionEntity2);

        transactionEntity2.setId(transactionEntity1.getId());
        assertThat(transactionEntity1).isEqualTo(transactionEntity2);

        transactionEntity2 = getTransactionEntitySample2();
        assertThat(transactionEntity1).isNotEqualTo(transactionEntity2);
    }

    @Test
    void accountTest() {
        TransactionEntity transactionEntity = getTransactionEntityRandomSampleGenerator();
        AccountEntity accountEntityBack = getAccountEntityRandomSampleGenerator();

        transactionEntity.setAccount(accountEntityBack);
        assertThat(transactionEntity.getAccount()).isEqualTo(accountEntityBack);

        transactionEntity.account(null);
        assertThat(transactionEntity.getAccount()).isNull();
    }

    @Test
    void categoryTest() {
        TransactionEntity transactionEntity = getTransactionEntityRandomSampleGenerator();
        CategoryEntity categoryEntityBack = getCategoryEntityRandomSampleGenerator();

        transactionEntity.setCategory(categoryEntityBack);
        assertThat(transactionEntity.getCategory()).isEqualTo(categoryEntityBack);

        transactionEntity.category(null);
        assertThat(transactionEntity.getCategory()).isNull();
    }
}
