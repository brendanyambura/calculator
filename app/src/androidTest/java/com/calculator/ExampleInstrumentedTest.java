package com.calculator;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.calculator", appContext.getPackageName());
    }

    // Addition Test
    @Test
    public void testAddition() {
        int result = 10 + 5;
        assertEquals(15, result);
    }

    // Subtraction Test
    @Test
    public void testSubtraction() {
        int result = 10 - 5;
        assertEquals(5, result);
    }

    // Multiplication Test
    @Test
    public void testMultiplication() {
        int result = 10 * 5;
        assertEquals(50, result);
    }

    // Division Test
    @Test
    public void testDivision() {
        int result = 10 / 5;
        assertEquals(2, result);
    }

    // Modulus Test
    @Test
    public void testModulus() {
        int result = 10 % 3;
        assertEquals(1, result);
    }

    // Power Function Test
    @Test
    public void testPower() {
        double result = Math.pow(2, 3);
        assertEquals(8.0, result, 0.001);
    }

    // Square Root Test
    @Test
    public void testSquareRoot() {
        double result = Math.sqrt(25);
        assertEquals(5.0, result, 0.001);
    }

    // Maximum Value Test
    @Test
    public void testMaximum() {
        int result = Math.max(20, 15);
        assertEquals(20, result);
    }

    // Minimum Value Test
    @Test
    public void testMinimum() {
        int result = Math.min(20, 15);
        assertEquals(15, result);
    }
}
