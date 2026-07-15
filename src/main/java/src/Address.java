package src;

public class Address {
	private String state;
	private String district;
	private String area;
	private int postalCode;
	private String streetName;
	private String unitHouseNumber;

	// ---------- Getters ----------
	public String getState()         { return state; }
	public String getDistrict()      { return district; }
	public String getArea()          { return area; }
	public int    getPostalCode()    { return postalCode; }
	public String getStreetName()    { return streetName; }
	public String getUnitHouseNumber(){ return unitHouseNumber; }

	/** Returns a single formatted address string. */
	public String getFullAddress() {
		return unitHouseNumber + ", " + streetName + ", "
				+ postalCode + " " + area + ", " + district + ", " + state;
	}

	public Address(String state, String district, String area,
	               int postalCode, String streetName, String unitHouseNumber) {

		if (state == null || state.trim().isEmpty()) {
			throw new IllegalArgumentException("State cannot be null or empty!");
		}
		if (district == null || district.trim().isEmpty()) {
			throw new IllegalArgumentException("District cannot be null or empty!");
		}
		if (area == null || area.trim().isEmpty()) {
			throw new IllegalArgumentException("Area cannot be null or empty!");
		}
		if (postalCode < 10000 || postalCode > 99999) {
			throw new IllegalArgumentException("Postal code must be a 5-digit number!");
		}
		if (streetName == null || streetName.trim().isEmpty()) {
			throw new IllegalArgumentException("Street name cannot be null or empty!");
		}
		if (unitHouseNumber == null || unitHouseNumber.trim().isEmpty()) {
			throw new IllegalArgumentException("Unit/House number cannot be null or empty!");
		}

		this.state           = state;
		this.district        = district;
		this.area            = area;
		this.postalCode      = postalCode;
		this.streetName      = streetName;
		this.unitHouseNumber = unitHouseNumber;
	}
}
