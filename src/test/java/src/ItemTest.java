package src;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import junitparams.JUnitParamsRunner;
import junitparams.FileParameters;
import junitparams.Parameters;

@RunWith(JUnitParamsRunner.class)
public class ItemTest {

	// -----------------------------------------------------------------------
	// Covers: TC_GP_#1 to TC_GP_#4 (getPrice Module)
	// Approach: Equivalence Partitioning (EP)
	// Testing permutations of Member/Guest pricing and Promo/No-Promo flags.
	// -----------------------------------------------------------------------
	@Test
	@FileParameters("ItemTestData.txt")
	public void testGetPrice_EP_FileParam(
			String id, String name, String category,
			double memberPrice, double nonMemberPrice,
			boolean isPromotional, boolean isMember, double expectedPrice) {
		// EP: valid partition — item created and price matches expected
		Item item = new Item(id, name, category, memberPrice, nonMemberPrice, isPromotional);
		assertNotNull("Item should be created successfully", item);
		assertEquals("Price should match expected value",
				expectedPrice, item.getPrice(isMember), 0.001);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_I_#10 to TC_I_#12
	// Approach: Equivalence Partitioning (EP) & Boundary Value Analysis (BVA)
	// Testing valid partitions with minimum prices (0 and equal prices) and promotional flag variations.
	// -----------------------------------------------------------------------
	private Object[] getValidItemParamsEP() {
		return new Object[] {
			new Object[] {"1", "Wireless Mouse", "Electronics", 0, 0, true}, // absolute minimum prices
			new Object[] {"1", "Wireless Mouse", "Electronics", 45.0, 45.0, true}, // equal prices > 0
			new Object[] {"1", "Wireless Mouse", "Electronics", 0.0, 50.0, true}, // minimum member price
		};
	}

	@Test
	@Parameters(method = "getValidItemParamsEP")
	public void testItemValid_EP(
			String id, String name, String category,
			double memberPrice, double nonMemberPrice, boolean isPromotional) {
		 // EP: valid partition — item should be created successfully
		Item item = new Item(id, name, category, memberPrice, nonMemberPrice, isPromotional);

		// Basic creation checks
		assertNotNull("Item should be created successfully", item);

		// Constructor -> getter checks
		assertEquals("ID should be set from constructor", id, item.getId());
		assertEquals("Name should be set from constructor", name, item.getName());
		assertEquals("Category should be set from constructor", category, item.getCategory());
		assertEquals("Member price should be set from constructor", memberPrice, item.getMemberPrice(), 0.01);
		assertEquals("Non-member price should be set from constructor", nonMemberPrice, item.getNonMemberPrice(), 0.01);
		assertEquals("Promotional flag should be set from constructor", isPromotional, item.isPromotional());
	}
	
	// -----------------------------------------------------------------------
	// Covers: TC_I_#1 to TC_I_#9
	// Approach: Equivalence Partitioning (EP) & Boundary Value Analysis (BVA)
	// Testing invalid partitions (null/empty strings) and negative price boundaries.
	// -----------------------------------------------------------------------
	private Object[] getInvalidItemParamsEP() {
		return new Object[] {
			new Object[] {null, "Wireless Mouse", "Electronics", 45.0, 50.0, true},  // null id
			new Object[] {" ",   "Wireless Mouse", "Electronics", 45.0, 50.0, true},  // empty id
			new Object[] {"1",  null,              "Electronics", 45.0, 50.0, true},  // null name
			new Object[] {"1",  " ",                "Electronics", 45.0, 50.0, true},  // empty name
			new Object[] {"1",  "Wireless Mouse",  null,          45.0, 50.0, true},  // null category
			new Object[] {"1",  "Wireless Mouse",  " ",            45.0, 50.0, true},  // empty category
			new Object[] {"1",  "Wireless Mouse",  "Electronics", -0.01, 50.0, true},  // negative memberPrice
			new Object[] {"1",  "Wireless Mouse",  "Electronics", 45.0, -0.01, true},  // negative nonMemberPrice
			new Object[] {"1",  "Wireless Mouse",  "Electronics", 50.01, 50.0, true}   // member > nonMember
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getInvalidItemParamsEP")
	public void testItemInvalid_EP(
			String id, String name, String category,
			double memberPrice, double nonMemberPrice, boolean isPromotional) {
		// EP: invalid partition — any bad argument must throw IllegalArgumentException
		new Item(id, name, category, memberPrice, nonMemberPrice, isPromotional);
	}
}
