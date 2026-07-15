# Software_Testing_Group_Assignment
Group assignment for UECS2354 Software Testing, Universiti Tunku Abdul Rahman (June 2026 Trimester).

This project applies structured software testing techniques — Test Planning, Test Design, and Test Implementation — to a simulated e-commerce order module ("ShopEase") for a Melaka-based milk tea / retail delivery system.

Team Members

NameStudent IDEric Gan Wei Hong2400219Kau Yong Jun2205053Chong Wei Xu2500549Justin Yii Zhu Yong2303545Charles Tiong Jung Zhi2305101

Project Overview

ShopEase is a simplified order management system supporting both registered members and guest checkouts, with:


Address validation (Melaka-only delivery)
Item pricing with member/non-member rates and promotional discounts
Order handling fees, delivery charges by area, and total price calculation
Payment processing via a mocked external gateway


Class Design

The application follows a simple domain model:


Address – validates and stores delivery address details
Item – stores pricing, category, and promotional status; computes unit price
Member – registered customer with address and phone number
Order – core module coordinating items, delivery, fees, and payment (supports both Member and Guest order flows)
Payment – handles payment method validation and (mocked) transaction processing


See docs/class-diagram.png (or Section 3 of the report) for the full UML class diagram.

Testing Approach

PartFocusTechniques UsedPart ATest PlanObjectives, scope, test basis, entry/exit criteriaPart BTest DesignEquivalence Partitioning (EP), Boundary Value Analysis (BVA), Decision TablePart CTest ImplementationJUnit 5 + JUnitParams, Mockito, file-parameterized tests, integration testing

Key testing techniques applied


Equivalence Partitioning (EP) – valid/invalid input classes (e.g. null/empty fields, invalid states)
Boundary Value Analysis (BVA) – edge cases (e.g. postal code range, phone number length, item quantity, payment amount)
Decision Table Testing – calculateTotal() logic combining member status, item cost thresholds, and delivery area
Test Doubles (Mocks/Stubs) – Mockito used to isolate Order from Member, Address, Item, and Payment
Parameterized Testing – JUnitParams with both inline and external file-based test data (.txt files)
Integration Testing – end-to-end order flows in ShopEaseIntegrationTest.java covering success, failure, and recalculation scenarios


Project Structure

src/
├── Address.java
├── Item.java
├── Member.java
├── Order.java
├── Payment.java
└── test/
    ├── AddressTest.java
    ├── ItemTest.java
    ├── MemberTest.java
    ├── OrderTest.java
    ├── PaymentTest.java
    ├── ShopEaseIntegrationTest.java
    └── TestSuite.java
testdata/
├── AddressTestData.txt
├── ItemTestData.txt
├── MemberTestData.txt
├── OrderTestData.txt
├── DeliveryRateTestData.txt
└── PaymentTestData.txt
docs/
└── Group_Assignment_Report.pdf

Tech Stack


Java (application logic)
JUnit 4/5 – test framework
JUnitParams – parameterized and file-based data-driven testing
Mockito – mocking and test doubles


How to Run Tests

bash# Using Maven
mvn test

# Or run the full suite directly
java -cp <classpath> org.junit.runner.JUnitCore src.TestSuite

Assumptions


The Order module processes one order at a time (no concurrent order handling).
If one item from the test appendix passes validation successfully, other items are assumed to behave equivalently — exhaustive testing of all items is impractical.
