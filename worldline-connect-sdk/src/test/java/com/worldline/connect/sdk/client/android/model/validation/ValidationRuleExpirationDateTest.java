/*
 * Copyright (c) 2022 Worldline Global Collect B.V
 */

package com.worldline.connect.sdk.client.android.model.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

public class ValidationRuleExpirationDateTest {

    @SuppressWarnings("deprecation")
    private final ValidationRuleExpirationDate testValidationRule = new ValidationRuleExpirationDate();

    private final Date simulatedNow = new GregorianCalendar(2018, 8, 24, 5, 53, 33).getTime();
    private final Date simulatedFutureLimit = new GregorianCalendar(2033, 11, 24, 5, 53, 33).getTime();

    private final Date simulatedNowOnEdge = new GregorianCalendar(2018, 0, 1, 0, 0, 0).getTime();
    private final Date getSimulatedFutureLimitOnEdge = new GregorianCalendar(2033, 11, 1, 0, 0, 0).getTime();

    private final Locale defaultLocale = Locale.ROOT;

    @Test
    public void testObtainDateNormal() throws ParseException {
        Date toBeValidated = testValidationRule.obtainEnteredDateFromUnmaskedValue("0311");

        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.setTime(toBeValidated);

        assertEquals(Calendar.MARCH, calendar.get(Calendar.MONTH));
        assertEquals(2011, calendar.get(Calendar.YEAR));
    }

    @Test
    public void testValidNormal() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");

        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInvalidWhitespace() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("04 21");

        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInvalidSpecialCharacters() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("04-21");

        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInvalidNormalLower() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0316");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInvalidNormalUpper() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0956");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testValidCloseToLower() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0818");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInValidCloseToLowerMonth() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0718");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInValidCloseToLowerYear() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testValidCloseToUpper() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("1233");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInValidCloseToUpperMonth() throws ParseException {
        // This test makes no sense, since only the year is validated for the upper bound.
        // That makes this test equal to the previous one.
        testValidCloseToUpper();
    }

    @Test
    public void testInValidCloseToUpperYear() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testValidOnEdgeLower() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0118");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNowOnEdge, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void random() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0226");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNowOnEdge, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testInValidOnEdgeLower() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("1217");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNowOnEdge, simulatedFutureLimit, testEnteredDate));
    }

    @Test
    public void testValidOnEdgeUpper() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("1233");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testEnteredDate));
    }

    @Test
    public void testInValidOnEdgeUpper() throws ParseException {
        Date testEnteredDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testEnteredDate));
    }

    @Test
    public void testBuddhistCalendar() throws ParseException {
        Locale thaiLocale = Locale.of("th", "TH");
        Locale.setDefault(thaiLocale);

        // Valid date
        Date testValidDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testValidDate));

        // Invalid date - past
        Date testInvalidPastDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidPastDate));

        // Invalid date - future
        Date testInvalidFutureDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidFutureDate));

        // Reset Locale to default
        Locale.setDefault(defaultLocale);
    }

    @Test
    public void testIslamicCalendar() throws ParseException {
        Locale islamicLocale = Locale.of("ar", "SA");
        Locale.setDefault(islamicLocale);

        // Valid date
        Date testValidDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testValidDate));

        // Invalid date - past
        Date testInvalidPastDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidPastDate));

        // Invalid date - future
        Date testInvalidFutureDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidFutureDate));

        // Reset Locale to default
        Locale.setDefault(defaultLocale);
    }

    @Test
    public void testJapaneseCalendar() throws ParseException {
        Locale japaneseLocale = Locale.of("ja", "JP");
        Locale.setDefault(japaneseLocale);

        // Valid date
        Date testValidDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testValidDate));

        // Invalid date - past
        Date testInvalidPastDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidPastDate));

        // Invalid date - future
        Date testInvalidFutureDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidFutureDate));

        // Reset Locale to default
        Locale.setDefault(defaultLocale);
    }

    @Test
    public void testHebrewCalendar() throws ParseException {
        Locale hebrewLocale = Locale.of("iw", "IL");
        Locale.setDefault(hebrewLocale);

        // Valid date
        Date testValidDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testValidDate));

        // Invalid date - past
        Date testInvalidPastDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidPastDate));

        // Invalid date - future
        Date testInvalidFutureDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidFutureDate));

        // Reset Locale to default
        Locale.setDefault(defaultLocale);
    }

    @Test
    public void testPersianCalendar() throws ParseException {
        Locale persianLocale = Locale.of("fa", "IR");
        Locale.setDefault(persianLocale);

        // Valid date
        Date testValidDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testValidDate));

        // Invalid date - past
        Date testInvalidPastDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidPastDate));

        // Invalid date - future
        Date testInvalidFutureDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidFutureDate));

        // Reset Locale to default
        Locale.setDefault(defaultLocale);
    }

    @Test
    public void testChineseCalendar() throws ParseException {
        Locale chineseLocale = Locale.of("zh", "CN");
        Locale.setDefault(chineseLocale);

        // Valid date
        Date testValidDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0421");
        assertTrue(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testValidDate));

        // Invalid date - past
        Date testInvalidPastDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0817");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidPastDate));

        // Invalid date - future
        Date testInvalidFutureDate = testValidationRule.obtainEnteredDateFromUnmaskedValue("0134");
        assertFalse(testValidationRule.validateDateIsBetween(simulatedNow, getSimulatedFutureLimitOnEdge, testInvalidFutureDate));

        // Reset Locale to default
        Locale.setDefault(defaultLocale);
    }
}
