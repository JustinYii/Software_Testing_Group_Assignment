package src;

public class Member {
	private String  name;
	private Address address;
	private String  phoneNumber;

	// ---------- Getters ----------
	public String  getName()        { return name; }
	public Address getAddress()     { return address; }
	public String  getPhoneNumber() { return phoneNumber; }

	public Member(String name, Address address, String phoneNumber) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Member name cannot be null or empty!");
		}
		if (address == null) {
			throw new IllegalArgumentException("Address cannot be null!");
		}
		if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
			throw new IllegalArgumentException("Phone number cannot be null or empty!");
		}
		String cleanPhone = phoneNumber.replaceAll("[^0-9]", "");
		if (cleanPhone.length() < 10 || cleanPhone.length() > 11) {
			throw new IllegalArgumentException("Phone number must be 10-11 digits!");
		}
		if (!cleanPhone.startsWith("01")) {
			throw new IllegalArgumentException("Invalid Malaysian mobile number!");
		}

		this.name        = name;
		this.address     = address;
		this.phoneNumber = phoneNumber;
	}
}
