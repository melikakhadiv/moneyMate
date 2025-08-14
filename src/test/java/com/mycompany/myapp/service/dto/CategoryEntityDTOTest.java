package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CategoryEntityDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CategoryEntityDTO.class);
        CategoryEntityDTO categoryEntityDTO1 = new CategoryEntityDTO();
        categoryEntityDTO1.setId(1L);
        CategoryEntityDTO categoryEntityDTO2 = new CategoryEntityDTO();
        assertThat(categoryEntityDTO1).isNotEqualTo(categoryEntityDTO2);
        categoryEntityDTO2.setId(categoryEntityDTO1.getId());
        assertThat(categoryEntityDTO1).isEqualTo(categoryEntityDTO2);
        categoryEntityDTO2.setId(2L);
        assertThat(categoryEntityDTO1).isNotEqualTo(categoryEntityDTO2);
        categoryEntityDTO1.setId(null);
        assertThat(categoryEntityDTO1).isNotEqualTo(categoryEntityDTO2);
    }
}
