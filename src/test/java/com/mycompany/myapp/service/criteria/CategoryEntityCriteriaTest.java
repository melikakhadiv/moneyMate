package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class CategoryEntityCriteriaTest {

    @Test
    void newCategoryEntityCriteriaHasAllFiltersNullTest() {
        var categoryEntityCriteria = new CategoryEntityCriteria();
        assertThat(categoryEntityCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void categoryEntityCriteriaFluentMethodsCreatesFiltersTest() {
        var categoryEntityCriteria = new CategoryEntityCriteria();

        setAllFilters(categoryEntityCriteria);

        assertThat(categoryEntityCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void categoryEntityCriteriaCopyCreatesNullFilterTest() {
        var categoryEntityCriteria = new CategoryEntityCriteria();
        var copy = categoryEntityCriteria.copy();

        assertThat(categoryEntityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(categoryEntityCriteria)
        );
    }

    @Test
    void categoryEntityCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var categoryEntityCriteria = new CategoryEntityCriteria();
        setAllFilters(categoryEntityCriteria);

        var copy = categoryEntityCriteria.copy();

        assertThat(categoryEntityCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(categoryEntityCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var categoryEntityCriteria = new CategoryEntityCriteria();

        assertThat(categoryEntityCriteria).hasToString("CategoryEntityCriteria{}");
    }

    private static void setAllFilters(CategoryEntityCriteria categoryEntityCriteria) {
        categoryEntityCriteria.id();
        categoryEntityCriteria.name();
        categoryEntityCriteria.transactionType();
        categoryEntityCriteria.distinct();
    }

    private static Condition<CategoryEntityCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getTransactionType()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<CategoryEntityCriteria> copyFiltersAre(
        CategoryEntityCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getTransactionType(), copy.getTransactionType()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
