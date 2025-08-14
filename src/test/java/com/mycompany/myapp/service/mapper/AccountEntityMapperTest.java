package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.AccountEntityAsserts.*;
import static com.mycompany.myapp.domain.AccountEntityTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountEntityMapperTest {

    private AccountEntityMapper accountEntityMapper;

    @BeforeEach
    void setUp() {
        accountEntityMapper = new AccountEntityMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAccountEntitySample1();
        var actual = accountEntityMapper.toEntity(accountEntityMapper.toDto(expected));
        assertAccountEntityAllPropertiesEquals(expected, actual);
    }
}
