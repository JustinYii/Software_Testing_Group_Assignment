package src;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import junitparams.JUnitParamsRunner;
import junitparams.FileParameters;
import junitparams.Parameters;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(JUnitParamsRunner.class)
public class OrderTest {

	// Test doubles: mock all dependencies to isolate Order class
	private Member mockMember;
	private Address mockAddress;
	private Item mockItem;
	private Payment mockPayment;

	@Before
	public void setUp() {
		// Mock Address — returns "Melaka" state and "ayer keroh" area
		mockAddress = mock(Address.class);
		when(mockAddress.getState()).thenReturn("Melaka");
		when(mockAddress.getArea()).thenReturn("ayer keroh");

		// Mock Member — delegates address to the mocked address
		mockMember = mock(Member.class);
		when(mockMember.getAddress()).thenReturn(mockAddress);

		// Mock Item — returns a fixed price so Order pricing logic is testable in
		// isolation
		mockItem = mock(Item.class);
		when(mockItem.getPrice(anyBoolean())).thenReturn(100.0);
		
		//Mock Payment
		mockPayment = mock(Payment.class);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_OM_#1, TC_OM_#2 (Order Member Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing invalid order IDs (null/empty) and null member constraints.
	// -----------------------------------------------------------------------
	private Object[] getInvalidOrderParamsEP() {
		return new Object[] { 
				new Object[] { null, mockMember }, // null orderId
				new Object[] { " ", mockMember }, // empty orderId
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getInvalidOrderParamsEP")
	public void testOrderConstructorInvalid_EP(String orderId, Member member) {
		// EP: invalid partition — bad orderId or null member must throw
		new Order(orderId, member);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_OM_#3 (Order Member Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing valid Order creation using a mocked Member object.
	// -----------------------------------------------------------------------
	private Object[] getOrderConstructorValid_EP() {
		return new Object[] { 
				new Object[] {"O-01"}, 
		};
	}
	
	@Test
	@Parameters(method = "getOrderConstructorValid_EP")
	public void testOrderConstructorValid_EP(String orderId) {
		// EP: invalid partition — bad orderId or null member must throw
		Order order = new Order(orderId, mockMember);
		assertNotNull("Order should be created and not null", order);
		assertEquals("Order ID should match input", orderId, order.getOrderId());
		assertEquals("Member should be set correctly", mockMember, order.getMember());
		assertEquals("Delivery address should be taken from member's address", mockAddress, order.getDeliveryAddress());
		assertNotNull("Items ordered map should be initialized", order.getItemsOrdered());
		assertEquals("Initial order status should be 'Pending'", "Pending", order.getOrderStatus());
		assertEquals("Total calculation flag should be false initially", false, order.getIsTotalCalculated());
	}

	// -----------------------------------------------------------------------
	// Covers: TC_OG_#1 to TC_OG_#4 (Order Guest Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing invalid order IDs (null/empty) and null/empty guest name constraints for Guest orders.
	// -----------------------------------------------------------------------
	private Object[] getOrderConstructorNonMemberInvalidEP() {
		return new Object[] { 
				new Object[] { null, "Guest" }, // null orderId
				new Object[] { " ", "Guest" }, // empty orderId
				new Object[] { "O-02", null }, // null guest name
				new Object[] { "O-02", " " }, // empty guest name
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getOrderConstructorNonMemberInvalidEP")
	public void testOrderConstructorNonMemberInvalidEP(String orderId, String guestName) {
		new Order(orderId, guestName, mockAddress);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_OG_#5 (Order Guest Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing valid Order creation for a Guest with a mocked Address object.
	// -----------------------------------------------------------------------
	private Object[] getOrderConstructorNonMemberValidEP() {
		return new Object[] { 
				new Object[] {"O-02", "Guest"}, 
		};
	} 
	
	@Test
	@Parameters(method = "getOrderConstructorNonMemberValidEP")
	public void testOrderConstructorNonMemberValidEP(String orderId, String guestName) {
		Order order = new Order(orderId, guestName, mockAddress);
		assertNotNull("Order should be created and not null", order);
		assertEquals("Order ID should match input", orderId, order.getOrderId());
		assertEquals("Guest should be set correctly", guestName, order.getGuestName());
		assertEquals("Delivery address should be taken from guest's address", mockAddress, order.getDeliveryAddress());
		assertNotNull("Items ordered map should be initialized", order.getItemsOrdered());
		assertEquals("Initial order status should be 'Pending'", "Pending", order.getOrderStatus());
		assertEquals("Total calculation flag should be false initially", false, order.getIsTotalCalculated());
	}

	// -----------------------------------------------------------------------
	// Covers: TC_AI_#1, TC_AI_#2 (addItem Module)
	// Approach: Boundary Value Analysis (BVA)
	// Testing invalid quantities (0 and negative) to ensure proper exception handling.
	// ----------------------------------------------------------------------
	private Object[] getAddItemInvalidBVA() {
		return new Object[] { 
				new Object[] { 0 }, // at zero — just below minimum
				new Object[] { -1 } // negative
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getAddItemInvalidBVA")
	public void testAddItemInvalid_BVA(int quantity) {
		// BVA: quantity at or below zero must throw
		Order order = new Order("O-100", mockMember);
		order.addItem(mockItem, quantity);
	}
	
	// -----------------------------------------------------------------------
	// Covers: TC_AI_#3, TC_AI_#4 (addItem Module)
	// Approach: Boundary Value Analysis (BVA)
	// Testing minimum valid quantity (1) and cumulative addition logic.
	// ----------------------------------------------------------------------
	private Object[] getAddItemValidBVA() {
		return new Object[] { 
				new Object[] { 1 }, // lower bound — minimum valid quantity
		};
	}

	@Test
	@Parameters(method = "getAddItemValidBVA")
	public void testAddItemValidBVA(int quantity) {
		// BVA: quantity at and just above lower bound must be accepted
		Order order = new Order("O-100", mockMember);
		order.addItem(mockItem, quantity);
		assertEquals("Item quantity should match added quantity", quantity, order.getItemsOrdered().get(mockItem).intValue());
		assertEquals("Total calculation flag should reset to false", order.getIsTotalCalculated(), false);
	}

	@Test
	@Parameters(method = "getAddItemValidBVA")
	public void testAddMultipleItemValidBVA(int quantity) {
		// BVA: quantity at and just above lower bound must be accepted
		Order order = new Order("O-100", mockMember);
		order.addItem(mockItem, quantity);
		order.addItem(mockItem, quantity);
		assertEquals("Item quantity should match added quantity", quantity*2, order.getItemsOrdered().get(mockItem).intValue());
		assertEquals("Total calculation flag should reset to false", order.getIsTotalCalculated(), false);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_CT_#1 to TC_CT_#20 (calculateTotal Module)
	// Approach: Boundary Value Analysis (BVA) & Decision Table Testing
	// Testing total price calculation across various combinations of member status, item cost, and delivery area using a decision table approach with external data.
	// ----------------------------------------------------------------------
	@Test
	@FileParameters("OrderTestData.txt")
	public void testCalculateTotal(boolean isMember, double itemCost, String area, double expectedTotal) {

		when(mockAddress.getArea()).thenReturn(area);
		when(mockItem.getPrice(isMember)).thenReturn(itemCost);
		
		Order order;
		if (isMember) {
			order = new Order("O-CALC", mockMember);
		} else {
			order = new Order("O-CALC", "Guest", mockAddress);
		}

		order.addItem(mockItem, 1);
		order.calculateTotal();

		assertEquals("Total price should match the decision table rule expected outcome", expectedTotal, order.getTotalPrice(), 0.001);
		assertEquals("Total calculation flag should set to true", order.getIsTotalCalculated(), true);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_MP_#2, TC_MP_#3 (makePayment Module)
	// Approach: Equivalence Partitioning (EP) & Test Doubles
	// Verifies state change when mocking external payment gateway responses.
	// -----------------------------------------------------------------------
	private Object[] getMakePaymentParams() {
		return new Object[] { 
				new Object[] { true, "Confirmed" }, // gateway success
				new Object[] { false, "Pending Payment" } // gateway failure
		};
	}

	@Test
	@Parameters(method = "getMakePaymentParams")
	public void testMakePayment_Mock(boolean paymentResult, String expectedStatus) {
		// Mock: Payment.processPayment() is mocked to return controlled result
		Order order = new Order("ORD-300", mockMember);
		order.addItem(mockItem, 1);
		order.calculateTotal();

		when(mockPayment.processPayment(anyDouble())).thenReturn(paymentResult);

		order.makePayment(mockPayment);

		assertEquals("Order status should reflect payment result", expectedStatus, order.getOrderStatus());

		// Verify processPayment was called exactly once with the correct total
		verify(mockPayment, times(1)).processPayment(order.getTotalPrice());
	}

	// -----------------------------------------------------------------------
	// Covers: TC_MP_#1 (makePayment Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing exception trigger when total is not calculated before payment.
	// -----------------------------------------------------------------------
	@Test(expected = IllegalArgumentException.class)
	public void testMakePaymentBeforeCalculate_ThrowsException() {
		// EP: invalid — calling makePayment before calculateTotal must throw
		Order order = new Order("ORD-400", mockMember);
		order.addItem(mockItem, 1);
		// Intentionally skip calculateTotal()
		order.makePayment(mockPayment);
	}
	
	// -----------------------------------------------------------------------
	// Covers: TC_GDR_#1 to TC_GDR_#3 (getDeliveryRate Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing invalid delivery areas to ensure proper exception handling for unknown or malformed area inputs.
	// -----------------------------------------------------------------------
	private Object[] getDeliveryRateInvalidArea() {
		return new Object[] { 
				new Object[] { null }, // null area
				new Object[] { " " }, // empty area
				new Object[] { "Epstein Island" }, // unknown area
		};
	}
	
	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getDeliveryRateInvalidArea")
	public void testGetDeliveryRateInvalidArea(String area) {
		Order order = new Order("ORD-500", mockMember);
		order.getDeliveryRate(area);
	}
	
	// -----------------------------------------------------------------------
	// Covers: TC_GDR_#4 to TC_GDR_#33 (getDeliveryRate Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing valid delivery areas using external data to verify correct delivery rate retrieval based on area input.
	// -----------------------------------------------------------------------
	@Test
	@FileParameters("DeliveryRateTestData.txt")
	public void testGetDeliveryRateValidArea(String area, double expectedResult) {
		Order order = new Order("ORD-500", mockMember);
		double actualResult = order.getDeliveryRate(area);
		
		assertEquals("Delivery rate should match expected value for area", actualResult, expectedResult, 0.001);
	}
}