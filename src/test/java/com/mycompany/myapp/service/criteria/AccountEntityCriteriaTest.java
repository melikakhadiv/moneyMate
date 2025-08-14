package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AccountEntityCriteriaTest {

    @Test
    void newAccountEntityCriteriaHasAllFiltersNullTest() {
        var accountEntityCriteria = new AccountEntityCriteria();
        assertThat(accountEntityCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void accountEntityCriteriaFluentMethodsCreatesFiltersTest() {
        var accountEntityCriteria = new AccountEntityCriteria();

        setAllFilters(accountEntityCriteria);

        assertThat(accountEntityCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void accountEntityCriteriaCopyCreatesNullFilterTest() {
        var accountEntityCriteria = new AccountEntityCriteria();
        var copy = accountEntityCriteria.copy();

        assertThat(accountEntityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(accountEntityCriteria)
        );
    }

    @Test
    void accountEntityCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var accountEntityCriteria = new AccountEntityCriteria();
        setAllFilters(accountEntityCriteria);

        var copy = accountEntityCriteria.copy();

        assertThat(accountEntityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(accountEntityCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var accountEntityCriteria = new AccountEntityCriteria();

        assertThat(accountEntityCriteria).hasToString("AccountEntityCriteria{}");
    }

    private static void setAllFilters(AccountEntityCriteria accountEntityCriteria) {
        accountEntityCriteria.id();
        accountEntityCriteria.name();
        accountEntityCriteria.type();
        accountEntityCriteria.balance();
        accountEntityCriteria.distinct();
    }

    private static Condition<AccountEntityCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getType()) &&
                condition.apply(criteria.getBalance()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AccountEntityCriteria> copyFiltersAre(
        AccountEntityCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getType(), copy.getType()) &&
                condition.apply(criteria.getBalance(), copy.getBalance()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
