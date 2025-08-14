package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TransactionEntityCriteriaTest {

    @Test
    void newTransactionEntityCriteriaHasAllFiltersNullTest() {
        var transactionEntityCriteria = new TransactionEntityCriteria();
        assertThat(transactionEntityCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void transactionEntityCriteriaFluentMethodsCreatesFiltersTest() {
        var transactionEntityCriteria = new TransactionEntityCriteria();

        setAllFilters(transactionEntityCriteria);

        assertThat(transactionEntityCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void transactionEntityCriteriaCopyCreatesNullFilterTest() {
        var transactionEntityCriteria = new TransactionEntityCriteria();
        var copy = transactionEntityCriteria.copy();

        assertThat(transactionEntityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(transactionEntityCriteria)
        );
    }

    @Test
    void transactionEntityCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var transactionEntityCriteria = new TransactionEntityCriteria();
        setAllFilters(transactionEntityCriteria);

        var copy = transactionEntityCriteria.copy();

        assertThat(transactionEntityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(transactionEntityCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var transactionEntityCriteria = new TransactionEntityCriteria();

        assertThat(transactionEntityCriteria).hasToString("TransactionEntityCriteria{}");
    }

    private static void setAllFilters(TransactionEntityCriteria transactionEntityCriteria) {
        transactionEntityCriteria.id();
        transactionEntityCriteria.amount();
        transactionEntityCriteria.date();
        transactionEntityCriteria.description();
        transactionEntityCriteria.type();
        transactionEntityCriteria.accountId();
        transactionEntityCriteria.categoryId();
        transactionEntityCriteria.distinct();
    }

    private static Condition<TransactionEntityCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getAmount()) &&
                condition.apply(criteria.getDate()) &&
                condition.apply(criteria.getDescription()) &&
                condition.apply(criteria.getType()) &&
                condition.apply(criteria.getAccountId()) &&
                condition.apply(criteria.getCategoryId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TransactionEntityCriteria> copyFiltersAre(
        TransactionEntityCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getAmount(), copy.getAmount()) &&
                condition.apply(criteria.getDate(), copy.getDate()) &&
                condition.apply(criteria.getDescription(), copy.getDescription()) &&
                condition.apply(criteria.getType(), copy.getType()) &&
                condition.apply(criteria.getAccountId(), copy.getAccountId()) &&
                condition.apply(criteria.getCategoryId(), copy.getCategoryId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
