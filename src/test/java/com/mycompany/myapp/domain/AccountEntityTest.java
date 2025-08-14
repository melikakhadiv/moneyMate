package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AccountEntityTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AccountEntityTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AccountEntity.class);
        AccountEntity accountEntity1 = getAccountEntitySample1();
        AccountEntity accountEntity2 = new AccountEntity();
        assertThat(accountEntity1).isNotEqualTo(accountEntity2);

        accountEntity2.setId(accountEntity1.getId());
        assertThat(accountEntity1).isEqualTo(accountEntity2);

        accountEntity2 = getAccountEntitySample2();
        assertThat(accountEntity1).isNotEqualTo(accountEntity2);
    }
}
