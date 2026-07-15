package src;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

@RunWith(value = Suite.class)
@SuiteClasses(value = {
	AddressTest.class,
	ItemTest.class,
	MemberTest.class,
	OrderTest.class,
	PaymentTest.class,
	ShopEaseIntegrationTest.class,
})
public class TestSuite {
}
