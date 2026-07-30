package LIB;                                                                                                            //สุนิธิ วราศรัย 6821601577

import java.util.Arrays;

/**
 * สแตก (Stack) แบบกำหนดขนาดความจุสูงสุดได้ 
 * เก็บข้อมูลแบบ (เข้าทีหลัง ได้ออกก่อน)
 * ข้อมูลข้างในสามารถแก้ไข เพิ่ม หรือลบได้
 * 
 * @param <E> ชนิดข้อมูลที่จะนำมาเก็บในสแตกนี้
 */
public class BoundedStack<E> {
    // Abstraction Function (AF):
    //   AF(data, size, cap) = เก็บข้อมูลตัวแรกสุดไว้ที่ตำแหน่งล่างสุด data[0] 
    // และเก็บข้อมูลตัวล่าสุดไว้ที่ตำแหน่งบนสุด data[size - 1] โดยสามารถรองรับข้อมูลได้สูงสุดไม่เกิน cap
    //
    // Representation Invariant (RI):
    //   - data != null
    //   - cap > 0
    //   - data.length == cap
    //   - 0 <= size <= cap
    //   - data[i] != null for all 0 <= i < size
    //   - data[j] == null for all size <= j < cap

    private final Object[] data;
    private final int cap;
    private int size;

    private void checkRep() {
        assert data != null : "Array must not be null";
        assert cap > 0 : "Cap must be positive";
        assert data.length == cap : "Array length must match cap";
        assert size >= 0 && size <= cap : "Size out of bounds";

        for (int i = 0; i < size; i++) {
            assert data[i] != null : "Item inside stack must not be null";
        }
        for (int i = size; i < cap; i++) {
            assert data[i] == null : "Item outside size must be null";
        }
    }

        /**
        * สร้าง BoundedStack ใหม่ที่ว่างตามขนาดความจุที่กำหนด
        * 
        * @param cap ขนาดความจุสูงสุดของสแตก
        * @throws IllegalArgumentException ถ้า cap มีค่าน้อยกว่าหรือเท่ากับ 0 (cap <= 0)
        */
    public BoundedStack(int cap) {
        if (cap <= 0) {
            throw new IllegalArgumentException("Cap must be positive: " + cap);
        }
        this.cap = cap;
        this.data = new Object[cap];
        this.size = 0;
        checkRep();
    }

        /**
         * ใส่ข้อมูลลงไปที่ด้านบนสุดของสแตก
         * 
         * @param item ข้อมูลที่จะใส่เพิ่มเข้าไป
         * @throws IllegalArgumentException ถ้าข้อมูลที่ส่งเข้ามาเป็น null
         * @throws IllegalStateException ถ้าสแตกเต็มแล้ว (ใส่เพิ่มไม่ได้)
         */
    public void push(E item) {
        checkRep();
        if (item == null) {
            throw new IllegalArgumentException("Cannot push null item");
        }
        if (isFull()) {
            throw new IllegalStateException("Stack is full. Cap: " + cap);
        }

        data[size] = item;
        size++;
        checkRep();
    }

        /**
         * ดึงข้อมูลที่อยู่บนสุดออกจากสแตก แล้วส่งค่านั้นคืนกลับมา
         * 
         * @return ข้อมูลตัวบนสุดที่ถูกดึงออกไป
         * @throws IllegalStateException ถ้าสแตกว่างเปล่า (ไม่มีข้อมูลให้ดึงออก)
         */
    public E pop() {
        checkRep();
        if (isEmpty()) {
            throw new IllegalStateException("Cannot pop empty stack");
        }

        int top = size - 1;
        E item = (E) data[top];
        data[top] = null; // ป้องกัน Memory Leak
        size--;

        checkRep();
        return item;
    }

        /**
         * สร้าง BoundedStack ใบใหม่ขึ้นมา โดยคัดลอกข้อมูลทั้งหมดจากสแตกเดิม แล้วใส่ข้อมูลใหม่เพิ่มเข้าไปข้างบนสุด
         * 
         * @param item ข้อมูลที่จะเพิ่มเข้าไปในสแตกใบใหม่
         * @return วัตถุ BoundedStack ใบใหม่ที่มีข้อมูลเพิ่มขึ้นมา
         * @throws IllegalArgumentException ถ้าข้อมูลที่ส่งเข้ามาเป็น null
         * @throws IllegalStateException ถ้าสแตกเดิมเต็มแล้ว (ไม่สามารถคัดลอกและเพิ่มข้อมูลได้)
         */
    public BoundedStack<E> pushCopy(E item) {
        checkRep();
        if (item == null) {
            throw new IllegalArgumentException("Cannot push null item");
        }
        if (isFull()) {
            throw new IllegalStateException("Stack is full. Cap: " + cap);
        }

        BoundedStack<E> copy = new BoundedStack<>(this.cap);
        System.arraycopy(this.data, 0, copy.data, 0, this.size);
        copy.data[this.size] = item;
        copy.size = this.size + 1;

        copy.checkRep();
        checkRep();
        return copy;
    }


        /**
         * แอบดูข้อมูลที่อยู่บนสุดของสแตก โดยไม่ได้ดึงข้อมูลนั้นออก
         * 
         * @return ข้อมูลตัวบนสุด
         * @throws IllegalStateException ถ้าสแตกว่างเปล่า 
         */
    public E peek() {
        checkRep();
        if (isEmpty()) {
            throw new IllegalStateException("Cannot peek empty stack");
        }
        return (E) data[size - 1];
    }
        /**
         * คืนค่าจำนวนข้อมูลที่มีอยู่ในสแตกตอนนี้
         * 
         * @return จำนวนข้อมูลปัจจุบัน
         */
    public int size() {
        checkRep();
        return size;
    }
        /**
         * คืนค่าความจุสูงสุดที่สแตกนี้สามารถรองรับได้
         * 
         * @return ขนาดความจุสูงสุด
         */
    public int capacity() {
        checkRep();
        return cap;
    }
        /**
         * ตรวจสอบว่าสแตกว่างเปล่าหรือไม่
         * 
         * @return คืนค่า true ถ้าสแตกว่างเปล่า และคืนค่า false ถ้ามีข้อมูลอยู่
         */
    public boolean isEmpty() {
        checkRep();
        return size == 0;
    }
        /**
         * ตรวจสอบว่าสแตกเต็มความจุแล้วหรือไม่
         * 
         * @return คืนค่า true ถ้าสแตกเต็มแล้ว และคืนค่า false ถ้ายังใส่ข้อมูลเพิ่มได้อีก
         */
    public boolean isFull() {
        checkRep();
        return size == cap;
    }
        /**
         * ล้างข้อมูลทั้งหมดออกจากสแตก และคืนคืนพื้นที่หน่วยความจำ
         */
    public void clear() {
        checkRep();
        Arrays.fill(data, 0, size, null);
        size = 0;
        checkRep();
    }
}
