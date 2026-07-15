package src;

import java.util.HashMap;
import java.util.Map;

public class Order {
	private String orderId;
	private Member member;
	private String guestName;
	private Address deliveryAddress;
	private Map<Item, Integer> itemsOrdered;
	private double totalItemCost;
	private double deliveryCharges;
	private double handlingFee;
	private double totalPrice;
	private String orderStatus;
	private boolean isTotalCalculated = false;

	// ---------- Getters ----------
	public String             getOrderId()        { return orderId; }
	public Member             getMember()         { return member; }
	public String             getGuestName()      { return guestName; }
	public Address            getDeliveryAddress(){ return deliveryAddress; }
	public Map<Item, Integer> getItemsOrdered()   { return itemsOrdered; }
	public double             getTotalItemCost()  { return totalItemCost; }
	public double             getDeliveryCharges(){ return deliveryCharges; }
	public double             getHandlingFee()    { return handlingFee; }
	public double             getTotalPrice()     { return totalPrice; }
	public String             getOrderStatus()    { return orderStatus; }
	public boolean            getIsTotalCalculated()   { return isTotalCalculated; }

	// -----------------------------------------------------------------------
	// Constructor for Members
	// -----------------------------------------------------------------------
	public Order(String orderId, Member member) {
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new IllegalArgumentException("Order ID cannot be null or empty!");
		}
		if (member == null || member.getAddress() == null) {
			throw new IllegalArgumentException("Member and Member's address cannot be null!");
		}
		if (!member.getAddress().getState().equalsIgnoreCase("Melaka")) {
			throw new IllegalArgumentException("Delivery is only available within Melaka!");
		}

		this.orderId         = orderId;
		this.member          = member;
		this.deliveryAddress = member.getAddress();
		this.itemsOrdered    = new HashMap<>();
		this.orderStatus     = "Pending";
		this.isTotalCalculated = false;
	}

	// -----------------------------------------------------------------------
	// Constructor for Guests
	// -----------------------------------------------------------------------
	public Order(String orderId, String guestName, Address deliveryAddress) {
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new IllegalArgumentException("Order ID cannot be null or empty!");
		}
		if (guestName == null || guestName.trim().isEmpty()) {
			throw new IllegalArgumentException("Guest name cannot be null or empty!");
		}
		if (deliveryAddress == null) {
			throw new IllegalArgumentException("Delivery address cannot be null!");
		}
		if (!deliveryAddress.getState().equalsIgnoreCase("Melaka")) {
			throw new IllegalArgumentException("Delivery is only available within Melaka!");
		}

		this.orderId         = orderId;
		this.guestName       = guestName;
		this.deliveryAddress = deliveryAddress;
		this.itemsOrdered    = new HashMap<>();
		this.orderStatus     = "Pending";
		this.isTotalCalculated = false;
	}

	// -----------------------------------------------------------------------
	// Item management
	// -----------------------------------------------------------------------
	public void addItem(Item item, int quantity) {
		if (item == null) {
			throw new IllegalArgumentException("Item cannot be null!");
		}
		if (quantity <= 0) {
			throw new IllegalArgumentException("Quantity must be greater than zero!");
		}
		itemsOrdered.put(item, itemsOrdered.getOrDefault(item, 0) + quantity);
		this.isTotalCalculated = false;
	}

	// -----------------------------------------------------------------------
	// Price calculation
	// -----------------------------------------------------------------------
	public void calculateTotal() {
		if (itemsOrdered == null || itemsOrdered.isEmpty()) {
			throw new IllegalStateException("Cannot calculate total for an empty order!");
		}
		if (deliveryAddress == null || !deliveryAddress.getState().equalsIgnoreCase("Melaka")) {
			throw new IllegalArgumentException("Delivery is available only within Melaka!");
		}

		// Step 1: sum item costs (member vs non-member, promo discount included via getPrice)
		totalItemCost = 0.0;
		boolean isMember = (member != null);
		for (Map.Entry<Item, Integer> entry : itemsOrdered.entrySet()) {
			totalItemCost += entry.getKey().getPrice(isMember) * entry.getValue();
		}

		// Step 2: handling fee if total item cost < RM50
		handlingFee = (totalItemCost < 50.0) ? 3.0 : 0.0;

		// Step 3: delivery charge from Appendix B
		deliveryCharges = getDeliveryRate(deliveryAddress.getArea());

		// Step 4: total price = item cost + handling fee + delivery
		totalPrice = totalItemCost + handlingFee + deliveryCharges;
		this.isTotalCalculated = true;
	}

	// -----------------------------------------------------------------------
	// Payment
	// -----------------------------------------------------------------------
	public void makePayment(Payment payment) {
		if (payment == null) {
			throw new IllegalArgumentException("Payment cannot be null!");
		}
		if (!isTotalCalculated) {
			throw new IllegalArgumentException("Total order must be calculated before payment!");
		}
		boolean success = payment.processPayment(totalPrice);
		this.orderStatus = success ? "Confirmed" : "Pending Payment";
	}

	// -----------------------------------------------------------------------
	// Delivery rate lookup — Appendix B (all 10 Melaka areas)
	// -----------------------------------------------------------------------
	public double getDeliveryRate(String area) {
		if (area == null || area.trim().isEmpty()) {
			throw new IllegalArgumentException("Delivery area cannot be null or empty!");
		}
		switch (area.trim().toLowerCase()) {
			case "alor gajah":    return 2.50;
			case "ayer keroh":    return 5.00;
			case "bandar hilir":  return 5.00;
			case "batu berendam": return 3.50;
			case "bemban":        return 4.00;
			case "jasin":         return 4.00;
			case "kuala linggi":  return 3.00;
			case "masjid tanah":  return 2.50;
			case "melaka tengah": return 5.00;
			case "lubok china":   return 3.00;
			default:
				throw new IllegalArgumentException("Invalid delivery area in Melaka: " + area);
		}
	}
}
