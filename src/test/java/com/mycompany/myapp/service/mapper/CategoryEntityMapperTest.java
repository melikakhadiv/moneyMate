package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.CategoryEntityAsserts.*;
import static com.mycompany.myapp.domain.CategoryEntityTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CategoryEntityMapperTest {

    private CategoryEntityMapper categoryEntityMapper;

    @BeforeEach
    void setUp() {
        categoryEntityMapper = new CategoryEntityMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCategoryEntitySample1();
        var actual = categoryEntityMapper.toEntity(categoryEntityMapper.toDto(expected));
        assertCategoryEntityAllPropertiesEquals(expected, actual);
    }
}
