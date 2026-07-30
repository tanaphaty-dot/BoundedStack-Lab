package LIB;                                                                                                                        //ธนภัทร ยามมา 6821601071

/**
 * คลาสสำหรับรันเคสตดสอบ (Test Runner) ของ BoundedStack ADT
 * ทดสอบทุกเงื่อนไข ขอบเขตข้อมูล ข้อผิดพลาด และการเปลี่ยนสถานะของระบบ
 */
public class TestRunner {
    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println("=== Starting BoundedStack Test ===\n");

        // Partition 1: Creator & Capacity การสร้างสแตกและค่าขอบเขตความจุ
        testValidCreation();
        testInvalidCreationZero();
        testInvalidCreationNegative();

        // Partition 2: Mutator - push() และการทดสอบ Exception ตรงจุดขอบเขต
        testPushSingleElement();
        testPushToFull();
        testPushOverCapacityThrowsException();
        testPushNullThrowsException();

        // Partition 3: Mutator/Observer - pop() และการทดสอบ Exception ตรงจุดขอบเขต
        testPopSingleElement();
        testPopToEmpty();
        testPopFromEmptyThrowsException();

        // Partition 4: Observer - peek() และการทดสอบ Exception ตรงจุดขอบเขต
        testPeekDoesNotRemove();
        testPeekEmptyThrowsException();

        // Partition 5: Producer - pushCopy() การแยกตัวเป็นอิสระ และการทดสอบ Exception
        testPushCopyReturnsNewInstanceAndPreservesOriginal();
        testPushCopyWhenFullThrowsException();  // เพิ่มเคสที่ตกหล่น

        // Partition 6: State Transitions - clear() และการเปลี่ยนสถานะของสแตก
        testClear();
        testCapacityOne();

        System.out.println("\n=======================================");
        System.out.printf("Test Summary: Total = %d | PASSED = %d | FAILED = %d\n",
                (passedCount + failedCount), passedCount, failedCount);
        System.out.println("=======================================");

        if (failedCount > 0) {
            System.exit(1);
        }
    }

    // ==========================================
    // ฟังก์ชันผู้ช่วยสำหรับตรวจสอบการทดสอบ 
    // ==========================================

    private static void assertEquals(Object expected, Object actual, String testName) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            System.out.println("[PASS] " + testName);
            passedCount++;
        } else {
            System.out.println("[FAIL] " + testName + " | Expected: " + expected + ", Got: " + actual);
            failedCount++;
        }
    }

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            System.out.println("[PASS] " + testName);
            passedCount++;
        } else {
            System.out.println("[FAIL] " + testName + " | Expected true, got false");
            failedCount++;
        }
    }

    // ==========================================
    // Partition 1: Creator & Capacity Boundaries
    // ==========================================

    private static void testValidCreation() {
        BoundedStack<String> stack = new BoundedStack<>(5);
        assertTrue(stack.isEmpty(), "testValidCreation: stack should be empty");
        assertEquals(0, stack.size(), "testValidCreation: Initial size must be 0");
        assertEquals(5, stack.capacity(), "testValidCreation: capacity should match");
    }

    private static void testInvalidCreationZero() {
        try {
            new BoundedStack<String>(0);
            System.out.println("[FAIL] testInvalidCreationZero: should throw IllegalArgumentException");
            failedCount++;
        } catch (IllegalArgumentException e) {
            assertTrue(true, "testInvalidCreationZero: caught expected exception");
        }
    }

    private static void testInvalidCreationNegative() {
        try {
            new BoundedStack<String>(-5);
            System.out.println("[FAIL] testInvalidCreationNegative: should throw IllegalArgumentException");
            failedCount++;
        } catch (IllegalArgumentException e) {
            assertTrue(true, "testInvalidCreationNegative: caught expected exception");
        }
    }

    // ==========================================
    // Partition 2: Mutator - push()
    // ==========================================

    private static void testPushSingleElement() {
        BoundedStack<Integer> stack = new BoundedStack<>(3);
        stack.push(10);
        assertEquals(1, stack.size(), "testPushSingleElement: size should be 1");
        assertEquals(Integer.valueOf(10), stack.peek(), "testPushSingleElement: top should be 10");
    }

    private static void testPushToFull() {
        BoundedStack<Integer> stack = new BoundedStack<>(2);
        stack.push(1);
        stack.push(2);
        assertTrue(stack.isFull(), "testPushToFull: stack should be full");
    }

    private static void testPushOverCapacityThrowsException() {
        BoundedStack<Integer> stack = new BoundedStack<>(1);
        stack.push(1);
        try {
            stack.push(2);
            System.out.println("[FAIL] testPushOverCapacity: should throw IllegalStateException");
            failedCount++;
        } catch (IllegalStateException e) {
            assertTrue(true, "testPushOverCapacity: caught expected exception");
        }
    }

    private static void testPushNullThrowsException() {
        BoundedStack<String> stack = new BoundedStack<>(3);
        try {
            stack.push(null);
            System.out.println("[FAIL] testPushNull: should throw IllegalArgumentException");
            failedCount++;
        } catch (IllegalArgumentException e) {
            assertTrue(true, "testPushNull: caught expected exception");
        }
    }

    // ==========================================
    // Partition 3: Mutator/Observer - pop()
    // ==========================================

    private static void testPopSingleElement() {
        BoundedStack<String> stack = new BoundedStack<>(3);
        stack.push("A");
        String val = stack.pop();
        assertEquals("A", val, "testPopSingleElement: returned value should be A");
        assertTrue(stack.isEmpty(), "testPopSingleElement: stack should be empty after pop");
    }

    private static void testPopToEmpty() {
        BoundedStack<String> stack = new BoundedStack<>(2);
        stack.push("A");
        stack.push("B");
        stack.pop();
        stack.pop();
        assertTrue(stack.isEmpty(), "testPopToEmpty: stack should be empty");
    }

    private static void testPopFromEmptyThrowsException() {
        BoundedStack<String> stack = new BoundedStack<>(2);
        try {
            stack.pop();
            System.out.println("[FAIL] testPopFromEmpty: should throw IllegalStateException");
            failedCount++;
        } catch (IllegalStateException e) {
            assertTrue(true, "testPopFromEmpty: caught expected exception");
        }
    }

    // ==========================================
    // Partition 4: Observer - peek()
    // ==========================================

    private static void testPeekDoesNotRemove() {
        BoundedStack<String> stack = new BoundedStack<>(2);
        stack.push("X");
        assertEquals("X", stack.peek(), "testPeekDoesNotRemove: first peek");
        assertEquals("X", stack.peek(), "testPeekDoesNotRemove: second peek");
        assertEquals(1, stack.size(), "testPeekDoesNotRemove: size should remain 1");
    }

    private static void testPeekEmptyThrowsException() {
        BoundedStack<String> stack = new BoundedStack<>(2);
        try {
            stack.peek();
            System.out.println("[FAIL] testPeekEmpty: should throw IllegalStateException");
            failedCount++;
        } catch (IllegalStateException e) {
            assertTrue(true, "testPeekEmpty: caught expected exception");
        }
    }
    // ==========================================
    // Partition 5: Producer - pushCopy()
    // ==========================================

    private static void testPushCopyReturnsNewInstanceAndPreservesOriginal() {
        BoundedStack<String> orig = new BoundedStack<>(3);
        orig.push("A");
        BoundedStack<String> copy = orig.pushCopy("B");

        assertEquals(1, orig.size(), "testPushCopy: original size remains 1");
        assertEquals(2, copy.size(), "testPushCopy: new stack size is 2");
        assertEquals("A", orig.peek(), "testPushCopy: original top is A");
        assertEquals("B", copy.peek(), "testPushCopy: new stack top is B");
    }

    private static void testPushCopyWhenFullThrowsException() {
        BoundedStack<String> stack = new BoundedStack<>(1);
        stack.push("A");
        try {
            stack.pushCopy("B");
            System.out.println("[FAIL] testPushCopyWhenFull: should throw IllegalStateException");
            failedCount++;
        } catch (IllegalStateException e) {
            assertTrue(true, "testPushCopyWhenFull: caught expected exception");
        }
    }

    // ==========================================
    // Partition 6: Clear & State Transitions
    // ==========================================
    
    private static void testClear() {
        BoundedStack<String> stack = new BoundedStack<>(3);
        stack.push("A");
        stack.push("B");
        stack.clear();
        assertTrue(stack.isEmpty(), "testClear: stack should be empty after clear");
        assertEquals(0, stack.size(), "testClear: size should be 0");
    }

    private static void testCapacityOne() {
        BoundedStack<Integer> stack = new BoundedStack<>(1);
        assertTrue(stack.isEmpty(), "testCapacityOne: initially empty");
        stack.push(99);
        assertTrue(stack.isFull(), "testCapacityOne: full after 1 push");
        assertEquals(Integer.valueOf(99), stack.pop(), "testCapacityOne: pop correctly");
        assertTrue(stack.isEmpty(), "testCapacityOne: empty again");
    }
}
