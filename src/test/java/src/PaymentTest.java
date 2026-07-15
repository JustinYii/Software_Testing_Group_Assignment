package src;

import org.junit.Test;
import org.junit.runner.RunWith;
import junitparams.JUnitParamsRunner;
import junitparams.FileParameters;
import junitparams.Parameters;
import static org.junit.Assert.*;

@RunWith(JUnitParamsRunner.class)
public class PaymentTest {

	

	// -----------------------------------------------------------------------
	// Covers: TC_P_#1 to TC_P_#4
	// Approach: Equivalence Partitioning (EP)
	// Testing unsupported payment strings, nulls, and empty inputs.
	// -----------------------------------------------------------------------
	private Object[] getInvalidPaymentMethodEP() {
		return new Object[] {
			new Object[] {null},
			new Object[] {""},
			new Object[] {" "},
			new Object[] {"cash"},
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getInvalidPaymentMethodEP")
	public void testPaymentConstructorInvalid_EP(String paymentMethod) {
		// EP: invalid partition — any unrecognised or null method must throw
		new Payment(paymentMethod);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_P_#5 to TC_P_#7
	// Approach: Equivalence Partitioning (EP)
	// Testing valid accepted payment methods including case-insensitivity.
	// -----------------------------------------------------------------------
	@Test
	@FileParameters("PaymentTestData.txt")
	public void testPaymentConstructorValid_EP_FileParam(String paymentMethod) {
		// EP: valid partition — any recognised method string (trimmed, any case) accepted
		Payment payment = new Payment(paymentMethod);
		assertNotNull("Payment should be created and not null", payment);
		assertEquals("Payment method should be set correctly",
			paymentMethod.trim().toLowerCase(), payment.getPaymentMethod().trim().toLowerCase());
		assertFalse("New payment should not be successful by default", payment.isSuccessful());
		assertEquals("Total price should be 0.0 by default", 0.0, payment.getTotalPrice(), 0.001);
	}
	
	// -----------------------------------------------------------------------
	// Covers: TC_PP_#1, TC_PP_#2 (processPayment Module)
	// Approach: Boundary Value Analysis (BVA)
	// Testing amount exactly at 0 boundary and negative values.
	// -----------------------------------------------------------------------
	private Object[] getAmountInvalidBVA() {
		return new Object[] {
			new Object[] {0.00},     // at lower bound — not accepted (must be > 0)
			new Object[] {-0.01},    // just below lower bound
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getAmountInvalidBVA")
	public void testProcessPaymentInvalid_BVA(double amount) {
		// BVA: amount at or below 0 must throw
		Payment payment = new Payment("credit card");
		payment.processPayment(amount);
	}
	
	// -----------------------------------------------------------------------
	// Covers: TC_PP_#3, TC_PP_#4 (processPayment Module)
	// Approach: Boundary Value Analysis (BVA) and Equivalence Partitioning (EP)
	// Testing amount just above 0 (0.01) and nominal positive values.
	// -----------------------------------------------------------------------
	private Object[] getAmountValidBVAEP() {
		return new Object[] {
			new Object[] {0.01},    // just above lower bound — minimum valid amount
			new Object[] {50.00},
		};
	}

	@Test
	@Parameters(method = "getAmountValidBVAEP")
	public void testProcessPaymentValidBVAEP(double amount) {
		// BVA: amount just above 0 and higher values should succeed
		Payment payment = new Payment("credit card");
		boolean result = payment.processPayment(amount);
		assertEquals("Total price should be set to the amount paid", amount, payment.getTotalPrice(), 0.001);
		assertTrue("Payment should be marked successful", payment.isSuccessful());
		assertTrue("Payment should succeed with positive amount", result);
	}
}
