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
public class MemberTest {

	// Test double: Address is mocked to isolate the Member class from Address logic
	private Address mockAddress;

	@Before
	public void setUp() {
		// Mock: isolate Member from real Address — unit test should only test Member
		mockAddress = mock(Address.class);
		when(mockAddress.getState()).thenReturn("Melaka");
	}

	// -----------------------------------------------------------------------
	// Covers: TC_M_#8, TC_M_#9, TC_M_#10
	// Approach: Equivalence Partitioning (EP) & Boundary Value Analysis (BVA)
	// Testing valid name partitions and valid phone digit boundaries [10, 11].
	// -----------------------------------------------------------------------
	@Test
	@FileParameters("MemberTestData.txt")
	public void testMemberValid_EP_FileParam(String name, String phoneNumber) {
		// EP: valid partition — member created, mock address used for isolation
		Member member = new Member(name, mockAddress, phoneNumber);
		assertNotNull("Member should be created successfully", member);
		assertEquals("Member name should match", name, member.getName());
		assertEquals("Member should store the exact Address object passed in", mockAddress, member.getAddress());
		assertEquals("Member phone should match", phoneNumber, member.getPhoneNumber());
	}

	// -----------------------------------------------------------------------
	// Covers: TC_M_#1 to TC_M_#4, TC_M_#7
	// Approach: Equivalence Partitioning (EP)
	// Testing invalid partitions for name (null/empty) and phone (wrong prefix).
	// -----------------------------------------------------------------------
	private Object[] getInvalidMemberParamsEP() {
		return new Object[] {
			new Object[] {null,  "0123456789"},   // null name
			new Object[] {" ",    "0123456789"},   // empty name
			new Object[] {"John Doe", null},            // null phone
			new Object[] {"John Doe", " "},              // empty phone
			new Object[] {"John Doe", "0223456789"},    // wrong Malaysian prefix (not "01x")
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getInvalidMemberParamsEP")
	public void testMemberInvalid_EP(String name, String phoneNumber) {
		// EP: invalid partition — any bad argument must throw
		new Member(name, mockAddress, phoneNumber);
	}

	// -----------------------------------------------------------------------
	// Covers: TC_M_#8, TC_M_#9
	// Approach: Boundary Value Analysis (BVA)
	// Testing exact boundary limits for phone number length (10 digits, 11 digits).
	// -----------------------------------------------------------------------
	private Object[] getPhoneValidBVA() {
		return new Object[] {
			new Object[] {"John Doe", "0123456789"},    // 10 digits — lower bound
			new Object[] {"John Doe", "01234567890"}    // 11 digits — upper bound
		};
	}

	@Test
	@Parameters(method = "getPhoneValidBVA")
	public void testMemberPhoneValid_BVA(String name, String phoneNumber) {
		// BVA: phone at exact boundary values must be accepted
		Member member = new Member(name, mockAddress, phoneNumber);
		assertNotNull("Member should be created with valid phone length", member);
		assertEquals("Member name should match", name, member.getName());
		assertEquals("Member should store the exact Address object passed in", mockAddress, member.getAddress());
		assertEquals("Member phone should match input", phoneNumber, member.getPhoneNumber());
	}

	// -----------------------------------------------------------------------
	// Covers: TC_M_#5, TC_M_#6
	// Approach: Boundary Value Analysis (BVA)
	// Testing values just outside valid phone length bounds (9 digits, 12 digits).
	// -----------------------------------------------------------------------
	private Object[] getPhoneInvalidBVA() {
		return new Object[] {
			new Object[] {"John Doe", "012345678"},      // 9 digits — just below lower bound
			new Object[] {"John Doe", "012345678901"}    // 12 digits — just above upper bound
		};
	}

	@Test(expected = IllegalArgumentException.class)
	@Parameters(method = "getPhoneInvalidBVA")
	public void testMemberPhoneInvalid_BVA(String name, String phoneNumber) {
		// BVA: phone length just outside boundary must throw
		new Member(name, mockAddress, phoneNumber);
	}
}
