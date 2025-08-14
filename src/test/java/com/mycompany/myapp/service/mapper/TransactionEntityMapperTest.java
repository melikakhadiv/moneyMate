package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.TransactionEntityAsserts.*;
import static com.mycompany.myapp.domain.TransactionEntityTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransactionEntityMapperTest {

    private TransactionEntityMapper transactionEntityMapper;

    @BeforeEach
    void setUp() {
        transactionEntityMapper = new TransactionEntityMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTransactionEntitySample1();
        var actual = transactionEntityMapper.toEntity(transactionEntityMapper.toDto(expected));
        assertTransactionEntityAllPropertiesEquals(expected, actual);
    }
}
