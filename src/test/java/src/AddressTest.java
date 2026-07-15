package src;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import junitparams.JUnitParamsRunner;
import junitparams.FileParameters;
import junitparams.Parameters;

@RunWith(JUnitParamsRunner.class)
public class AddressTest {

	// -----------------------------------------------------------------------
	// Covers: TC_A_#13, TC_A_#14
	// Approach: Equivalence Partitioning (EP) & Boundary Value Analysis (BVA)
	// Testing valid string inputs and boundary postal codes (10000 and 99999).
	// -----------------------------------------------------------------------
	@Test
	@FileParameters("AddressTestData.txt")
	public void testAddressPostalCodeValid_BVA(String state, String district, String area, int postalCode,
			String street, String unit) {
		// BVA: boundary values for postal code — should be accepted
		Address address = new Address(state, district, area, postalCode, street, unit);
		assertNotNull("Address should be created with valid postal code boundary", address);
		
		assertEquals("State should be set from constructor", state, address.getState());
		assertEquals("District should be set from constructor", district, address.getDistrict());
		assertEquals("Area should be set from constructor", area, address.getArea());
		assertEquals("Postal code should be set from constructor", postalCode, address.getPostalCode());
		assertEquals("Street should be set from constructor", street, address.getStreetName());
		assertEquals("Unit should be set from constructor", unit, address.getUnitHouseNumber());
	}

	// -----------------------------------------------------------------------
	// Covers: TC_A_#1 to TC_A_#6, TC_A_#9 to TC_A_#12
	// Approach: Equivalence Partitioning (EP)
	// Testing invalid partitions: nulls, empty strings, and whitespace.
	// -----------------------------------------------------------------------
	private Object[] getInvalidAddressParamsEP() {
		return new Object[] { 
				new Object[] { null, "Dist", 	"Area", 50000, "Street", "Unit 1" }, // null state
				new Object[] { " ", "Dist", 	"Area",	50000, "Street", "Unit 1" }, // empty state
				new Object[] { "State", null, 	"Area",	50000, "Street", "Unit 1" }, // blank state
				new Object[] { "State", " ", 	"Area",	50000, "Street", "Unit 1" }, // empty district
				new Object[] { "State", "Dist", null, 	50000, "Street", "Unit 1" }, // null area
				new Object[] { "State", "Dist", " ", 	50000, "Street", "Unit 1" }, // empty area
				new Object[] { "State", "Dist", "Area", 50000, null, 	 "Unit 1" }, // null street
				new Object[] { "State", "Dist", "Area", 50000, " ", 	 "Unit 1" }, // empty street
				new Object[] { "State", "Dist", "Area", 50000, "Street", null }, // null unit
				new Object[] { "State", "Dist", "Area", 50000, "Street", " " } // empty unit
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getInvalidAddressParamsEP")
	public void testAddressInvalid_EP(String state, String district, String area, int postalCode, String street,
			String unit) {
		// EP: invalid partition — any mandatory field null or empty must throw
		new Address(state, district, area, postalCode, street, unit);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_A_#7, TC_A_#8
	// Approach: Boundary Value Analysis (BVA)
	// Testing values just outside valid postal code range (9999 and 100000).
	// -----------------------------------------------------------------------
	private Object[] getPostalCodeInvalidBVA() {
		return new Object[] { 
				new Object[] { "State", "Dist", "Area", 9999, "Street", "Unit 1" }, // just below
				new Object[] { "State", "Dist", "Area", 100000, "Street", "Unit 2" } // just above
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getPostalCodeInvalidBVA")
	public void testAddressPostalCodeInvalid_BVA(String state, String district, String area, int postalCode,
			String street, String unit) {
		// BVA: values just outside boundary must throw
		new Address(state, district, area, postalCode, street, unit);
	}
}
