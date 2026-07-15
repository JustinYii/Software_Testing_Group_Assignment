package src;

public class Item {
	private String  id;
	private String  name;
	private String  category;
	private double  memberPrice;
	private double  nonMemberPrice;
	private boolean isPromotional;

	// ---------- Getters ----------
	public String  getId()            { return id; }
	public String  getName()          { return name; }
	public String  getCategory()      { return category; }
	public double  getMemberPrice()   { return memberPrice; }
	public double  getNonMemberPrice(){ return nonMemberPrice; }
	public boolean isPromotional()    { return isPromotional; }

	/**
	 * Returns the unit price for this item:
	 *   - member price or non-member price based on isMember
	 *   - 5% promotional discount applied automatically if item is promotional
	 */
	public double getPrice(boolean isMember) {
		double basePrice = isMember ? memberPrice : nonMemberPrice;
		if (isPromotional) {
			return basePrice * 0.95;   // additional 5% discount for promo items
		}
		return basePrice;
	}

	public Item(String id, String name, String category,
	            double memberPrice, double nonMemberPrice, boolean isPromotional) {

		if (id == null || id.trim().isEmpty()) {
			throw new IllegalArgumentException("Item ID cannot be null or empty!");
		}
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Item name cannot be null or empty!");
		}
		if (category == null || category.trim().isEmpty()) {
			throw new IllegalArgumentException("Item category cannot be null or empty!");
		}
		if (memberPrice < 0 || nonMemberPrice < 0) {
			throw new IllegalArgumentException("Prices cannot be negative.");
		}
		if (memberPrice > nonMemberPrice) {
			throw new IllegalArgumentException("Member price cannot be higher than non-member price!");
		}

		this.id             = id;
		this.name           = name;
		this.category       = category;
		this.memberPrice    = memberPrice;
		this.nonMemberPrice = nonMemberPrice;
		this.isPromotional  = isPromotional;
	}
}
