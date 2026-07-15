package src;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ShopEaseIntegrationTest {

    private Address validAddress;
    private Member activeMember;

    // --- SETUP ---
    @Before
    public void setUp() {
        // Initializes shared objects used across multiple tests
        validAddress = new Address("Melaka", "Melaka Tengah", "ayer keroh", 75450, "Jalan MITC", "No 1");
        activeMember = new Member("Kau Yong Jun", validAddress, "0123456789");
    }

    // --- TEST 1: The Main "Happy Path" ---
    // Covers Table 1 (Rule 1), Table 2 (Rules 1 & 2), Table 3 (Rule 1)
    @Test
    public void testEndToEndSuccessfulOrderFlow_OrderOver50() {
        Order order = new Order("ORD-001", activeMember);
        assertEquals("Order should start in Pending state", "Pending", order.getOrderStatus()); 

        // Add standard and promotional items (Valid Quantity > 0)
        Item standardItem = new Item("I01", "Keyboard", "Tech", 40.00, 40.00, false);
        Item promoItem = new Item("I02", "Mouse", "Tech", 100.00, 100.00, true);
        order.addItem(standardItem, 1);
        order.addItem(promoItem, 1); 

        order.calculateTotal();
        
        // Assertions: 40 + 95 (Promo) = 135 item cost. 135 + 5 (Delivery) + 0 (Fee) = 140.00
        assertEquals("Handling fee waived > 50", 0.00, order.getHandlingFee(), 0.001);
        assertEquals("Total includes items, promo, and RM 5 delivery", 140.00, order.getTotalPrice(), 0.001);

        // Mock External API Success
        Payment mockPayment = mock(Payment.class);
        when(mockPayment.getPaymentMethod()).thenReturn("online banking");
        when(mockPayment.processPayment(anyDouble())).thenReturn(true); 

        order.makePayment(mockPayment);

        assertEquals("Order status must update to Confirmed", "Confirmed", order.getOrderStatus());
        verify(mockPayment, times(1)).processPayment(140.00);
    }

    // --- TEST 2: The "Small Order" Branch ---
    // Covers Table 3 (Rule 2)
    @Test
    public void testSmallOrderAppliesHandlingFeeCorrectly() {
        Order order = new Order("ORD-002", activeMember);

        // Add a single, cheap item
        Item cheapItem = new Item("I03", "Mousepad", "Accessories", 10.00, 10.00, false);
        order.addItem(cheapItem, 1); 

        order.calculateTotal();
        
        // Assertions: 10 (Item) + 5 (Delivery) + 3 (Handling fee < 50) = 18.00
        assertEquals("Handling fee of RM 3.00 must be applied", 3.00, order.getHandlingFee(), 0.001);
        assertEquals("Grand total must include the handling fee", 18.00, order.getTotalPrice(), 0.001);

        // Mock External API Success
        Payment mockPayment = mock(Payment.class);
        when(mockPayment.getPaymentMethod()).thenReturn("credit card");
        when(mockPayment.processPayment(anyDouble())).thenReturn(true); 

        order.makePayment(mockPayment);

        assertEquals("Confirmed", order.getOrderStatus());
        verify(mockPayment, times(1)).processPayment(18.00);
    }

    // --- TEST 3: The "External Failure" Branch ---
    // Covers Table 3 (Rule 3 & 4)
    @Test
    public void testFailedPaymentHaultsOrderConfirmation() {
        Order order = new Order("ORD-003", activeMember);
        Item standardItem = new Item("I04", "USB Drive", "Tech", 20.00, 20.00, false);
        order.addItem(standardItem, 1);
        order.calculateTotal();

        // Mock External API Failure (e.g., Declined Card)
        Payment mockPayment = mock(Payment.class);
        when(mockPayment.getPaymentMethod()).thenReturn("credit card");
        when(mockPayment.processPayment(anyDouble()))
            .thenThrow(new IllegalArgumentException("External API Error: Card Declined"));

        try {
            order.makePayment(mockPayment); 
            fail("Expected the mock's exception to bubble up.");
        } catch (IllegalArgumentException e) {
            assertEquals("Order must remain Pending when external payment fails", "Pending", order.getOrderStatus());
        }
    }

    // --- TEST 4: The "Recalculation" Flow (State Coordination) ---
    // Proves that the Order component correctly tracks state changes and interacts
    // with Items multiple times, recalculating dynamic fees (handling/delivery) based on the new state.
    @Test
    public void testOrderRecalculatesCorrectlyWhenItemsAreAddedPostCalculation() {
        Order order = new Order("ORD-004", activeMember);
        
        // Step 1: Add initial item (< RM 50) and calculate
        Item initialItem = new Item("I04", "Mouse", "Tech", 40.00, 45.00, false);
        order.addItem(initialItem, 1);
        order.calculateTotal();
        
        // Assert Step 1: 40 (Item) + 5 (Delivery) + 3 (Handling) = 48.00
        assertEquals("Handling fee should apply for subtotal < 50", 3.00, order.getHandlingFee(), 0.001);
        assertEquals("Initial total should be 48.00", 48.00, order.getTotalPrice(), 0.001);

        // Step 2: The user changes their mind and adds a second item
        Item secondItem = new Item("I05", "Keyboard", "Tech", 20.00, 25.00, false);
        order.addItem(secondItem, 1); // This should internally reset the calculation state
        
        // Step 3: Recalculate
        order.calculateTotal();

        // Assert Step 2: New subtotal is 60.00 (>= 50). Handling fee must drop to 0.
        // Total: 60 (Items) + 5 (Delivery) + 0 (Handling) = 65.00
        assertEquals("Handling fee must be removed after recalculation > 50", 0.00, order.getHandlingFee(), 0.001);
        assertEquals("New total must reflect the combined items without handling fee", 65.00, order.getTotalPrice(), 0.001);

        // Step 4: Finalize with Payment
        Payment mockPayment = mock(Payment.class);
        when(mockPayment.getPaymentMethod()).thenReturn("credit card");
        when(mockPayment.processPayment(65.00)).thenReturn(true); 

        order.makePayment(mockPayment);
        assertEquals("Confirmed", order.getOrderStatus());
    }

    // --- TEST 5: The "Guest to Confirmed" Flow (Alternative Component Path) ---
    // Proves the Order component correctly interacts with the Address component 
    // for a Guest, and coordinates with the Item component to enforce Non-Member pricing.
    @Test
    public void testGuestCheckoutFlowEnforcesNonMemberPricingAndCorrectDelivery() {
        // Step 1: Initialize Guest Order with a different Address tier
        Address guestAddress = new Address("Melaka", "Alor Gajah", "alor gajah", 78000, "Main St", "10");
        Order guestOrder = new Order("ORD-005", "John Doe", guestAddress);

        // Step 2: Add an item with distinct Member vs Non-Member prices
        // Member Price = 80.00, Non-Member Price = 100.00
        Item premiumItem = new Item("I06", "Headphones", "Audio", 80.00, 100.00, false);
        guestOrder.addItem(premiumItem, 1);

        // Step 3: Calculate Total
        guestOrder.calculateTotal();

        // Assert Step 3:
        // Item Cost must use Non-Member price (100.00)
        // Delivery to Alor Gajah is 2.50 (not 5.00 like Ayer Keroh)
        // Handling fee is 0.00 (since 100 > 50)
        // Total = 100.00 + 2.50 + 0 = 102.50
        assertEquals("Guest order must use non-member item pricing", 100.00, guestOrder.getTotalItemCost(), 0.001);
        assertEquals("Delivery charge must accurately pull from the guest's address tier", 2.50, guestOrder.getDeliveryCharges(), 0.001);
        assertEquals("Total should be exactly 102.50", 102.50, guestOrder.getTotalPrice(), 0.001);

        // Step 4: Successful Payment
        Payment mockPayment = mock(Payment.class);
        when(mockPayment.getPaymentMethod()).thenReturn("online banking");
        when(mockPayment.processPayment(102.50)).thenReturn(true); 

        guestOrder.makePayment(mockPayment);
        
        assertEquals("Confirmed", guestOrder.getOrderStatus());
        verify(mockPayment, times(1)).processPayment(102.50);
    }
}