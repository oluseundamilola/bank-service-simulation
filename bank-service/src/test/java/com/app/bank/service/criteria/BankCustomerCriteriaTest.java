package com.app.bank.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class BankCustomerCriteriaTest {

    @Test
    void newBankCustomerCriteriaHasAllFiltersNullTest() {
        var bankCustomerCriteria = new BankCustomerCriteria();
        assertThat(bankCustomerCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void bankCustomerCriteriaFluentMethodsCreatesFiltersTest() {
        var bankCustomerCriteria = new BankCustomerCriteria();

        setAllFilters(bankCustomerCriteria);

        assertThat(bankCustomerCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void bankCustomerCriteriaCopyCreatesNullFilterTest() {
        var bankCustomerCriteria = new BankCustomerCriteria();
        var copy = bankCustomerCriteria.copy();

        assertThat(bankCustomerCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(bankCustomerCriteria)
        );
    }

    @Test
    void bankCustomerCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var bankCustomerCriteria = new BankCustomerCriteria();
        setAllFilters(bankCustomerCriteria);

        var copy = bankCustomerCriteria.copy();

        assertThat(bankCustomerCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(bankCustomerCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var bankCustomerCriteria = new BankCustomerCriteria();

        assertThat(bankCustomerCriteria).hasToString("BankCustomerCriteria{}");
    }

    private static void setAllFilters(BankCustomerCriteria bankCustomerCriteria) {
        bankCustomerCriteria.id();
        bankCustomerCriteria.firstName();
        bankCustomerCriteria.lastName();
        bankCustomerCriteria.email();
        bankCustomerCriteria.phoneNumber();
        bankCustomerCriteria.dateOfBirth();
        bankCustomerCriteria.createdAt();
        bankCustomerCriteria.bankAccountId();
        bankCustomerCriteria.distinct();
    }

    private static Condition<BankCustomerCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getFirstName()) &&
                condition.apply(criteria.getLastName()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getPhoneNumber()) &&
                condition.apply(criteria.getDateOfBirth()) &&
                condition.apply(criteria.getCreatedAt()) &&
                condition.apply(criteria.getBankAccountId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<BankCustomerCriteria> copyFiltersAre(
        BankCustomerCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getFirstName(), copy.getFirstName()) &&
                condition.apply(criteria.getLastName(), copy.getLastName()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getPhoneNumber(), copy.getPhoneNumber()) &&
                condition.apply(criteria.getDateOfBirth(), copy.getDateOfBirth()) &&
                condition.apply(criteria.getCreatedAt(), copy.getCreatedAt()) &&
                condition.apply(criteria.getBankAccountId(), copy.getBankAccountId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
