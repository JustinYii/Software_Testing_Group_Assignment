package src;

public class Payment {
	private String  paymentMethod;
	private double  totalPrice;
	private boolean isSuccessful;

	// ---------- Getters ----------
	public String  getPaymentMethod() { return paymentMethod; }
	public double  getTotalPrice()    { return totalPrice; }
	public boolean isSuccessful()     { return isSuccessful; }

	public Payment(String paymentMethod) {
		if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
			throw new IllegalArgumentException("Payment method cannot be null or empty!");
		}
		String clean = paymentMethod.trim().toLowerCase();
		if (!clean.equals("credit card") && !clean.equals("online banking")) {
			throw new IllegalArgumentException("Invalid payment method!");
		}
		this.paymentMethod = paymentMethod;
		this.isSuccessful  = false;
		this.totalPrice    = 0.0;
	}

	/**
	 * Processes the payment for the given amount.
	 *
	 * NOTE: In a real system this would call an external gateway.
	 * In tests this method is mocked via Mockito so the result
	 * can be controlled (success or failure).
	 */
	public boolean processPayment(double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Payment amount must be greater than 0!");
		}
		// Default stub behaviour — assume success.
		// Unit tests override this using Mockito.mock(Payment.class).
		this.totalPrice   = amount;
		this.isSuccessful = true;
		return isSuccessful;
	}
}
