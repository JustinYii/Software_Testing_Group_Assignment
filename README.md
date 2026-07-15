# ShopEase: Software Testing Group Assignment

**Course:** UECS2354 Software Testing  
**Institution:** Universiti Tunku Abdul Rahman (UTAR)  
**Term:** June 2026  

---

## 📋 Project Overview

This is a group assignment demonstrating comprehensive software testing practices applied to **ShopEase**, a simplified e-commerce order management system for a Melaka-based milk tea business. The project showcases the complete software testing lifecycle: Test Planning, Test Design, and Test Implementation.

### Team Members

- Eric Gan Wei Hong (2400219)
- Kau Yong Jun (2205053)
- Chong Wei Xu (2500549)
- Justin Yii Zhu Yong (2303545)
- Charles Tiong Jung Zhi (2305101)

---

## 🎯 System Features

ShopEase supports both registered members and guest checkouts with the following capabilities:

- ✅ **Address Validation** – Melaka-only delivery verification
- 💰 **Item Pricing** – Member/non-member rates with promotional discounts
- 📦 **Order Management** – Handling fees, delivery charges by area, total price calculation
- 💳 **Payment Processing** – Payment method validation and transaction handling (mocked)

---

## 🏗️ Class Design

The application follows a clean domain model:

| Class | Responsibility |
|-------|-----------------|
| **Address** | Validates and stores delivery address details |
| **Item** | Stores pricing, category, promotional status; computes unit price |
| **Member** | Registered customer with address and phone number |
| **Order** | Core module coordinating items, delivery, fees, payment (Member & Guest flows) |
| **Payment** | Handles payment method validation and transaction processing |

See the UML class diagram in the project report for detailed relationships.

---

## 🧪 Testing Approach

### Testing Techniques Applied

| Part | Focus | Techniques |
|------|-------|-----------|
| **A** | Test Plan | Objectives, scope, test basis, entry/exit criteria |
| **B** | Test Design | Equivalence Partitioning (EP), Boundary Value Analysis (BVA), Decision Table |
| **C** | Test Implementation | Unit tests, integration tests, test data management |

### Key Testing Methods

1. **Equivalence Partitioning (EP)**  
   Valid/invalid input classes (null/empty fields, invalid states)

2. **Boundary Value Analysis (BVA)**  
   Edge cases (postal code range, phone number length, item quantity, payment amount)

3. **Decision Table Testing**  
   `calculateTotal()` logic combining member status, item cost thresholds, and delivery area

4. **Test Doubles (Mocks/Stubs)**  
   Mockito used to isolate Order from Member, Address, Item, and Payment

5. **Parameterized Testing**  
   JUnitParams with both inline and external file-based test data (.txt files)

6. **Integration Testing**  
   End-to-end order flows in `ShopEaseIntegrationTest.java` covering success, failure, and recalculation scenarios

---

## 📁 Project Structure

```
Software_Testing_Group_Assignment/
├── src/
│   ├── main/
│   │   ├── Address.java
│   │   ├── Item.java
│   │   ├── Member.java
│   │   ├── Order.java
│   │   └── Payment.java
│   └── test/
│       ├── AddressTest.java
│       ├── ItemTest.java
│       ├── MemberTest.java
│       ├── OrderTest.java
│       ├── PaymentTest.java
│       ├── ShopEaseIntegrationTest.java
│       └── TestSuite.java
├── testdata/
│   ├── AddressTestData.txt
│   ├── ItemTestData.txt
│   ├── MemberTestData.txt
│   ├── OrderTestData.txt
│   ├── DeliveryRateTestData.txt
│   └── PaymentTestData.txt
├── docs/
│   └── Group_Assignment_Report.pdf
├── UECS2354_GroupAssignment_TestPlan.pdf
└── UECS2354_GroupAssignment_DecisionTable_TestCase.xlsx
```

---

## 🛠️ Tech Stack

- **Java** – Application logic and testing framework
- **JUnit 4/5** – Unit and integration testing framework
- **JUnitParams** – Parameterized and data-driven testing
- **Mockito** – Mocking and test doubles

---

## 🚀 How to Run Tests

### Using Maven

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AddressTest

# Run with detailed output
mvn test -X
```

### Using IDE

Run test classes directly from your IDE (IntelliJ IDEA, Eclipse, VS Code):
- Right-click on test class → **Run**
- Or right-click on `TestSuite.java` to run the full suite

### Command Line

```bash
# Run full test suite
java -cp <classpath> org.junit.runner.JUnitCore src.test.TestSuite
```

---

## 📊 Test Coverage

The project includes:

- **Unit Tests** – Individual class testing (Address, Item, Member, Payment)
- **Order Module Tests** – Core business logic with mocked dependencies
- **Integration Tests** – End-to-end workflows with all components combined
- **Data-Driven Tests** – External test data files for comprehensive scenario coverage

---

## ⚙️ Key Assumptions

- The Order module processes one order at a time (no concurrent handling)
- If one item from the test appendix passes validation, other items are assumed to behave equivalently (exhaustive testing is impractical)
- Payment gateway is mocked for testing purposes
- All tests run independently and can be executed in any order

---

## 📚 Documentation

- **Test Plan** – `UECS2354_GroupAssignment_TestPlan.pdf`
- **Decision Table & Test Cases** – `UECS2354_GroupAssignment_DecisionTable_TestCase.xlsx`
- **Cover Page** – `UECS2354_Group_Assignment_Cover_Page.pdf`
- **Detailed Report** – See project report PDF in docs folder

---

## 📝 Notes

This project is an academic assignment focused on demonstrating proper software testing methodologies and best practices. It serves as a learning resource for test planning, design, and implementation techniques.

---

**Last Updated:** July 2026  
**Status:** Complete
