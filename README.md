# Design Document: `LIB.BoundedStack<E>`

## 1. ภาพรวมของคลาสและเหตุผลในการออกแบบ (Class Overview & Design Rationale)
`BoundedStack<E>` คือโครงสร้างข้อมูลประเภทสแตก (Stack) ที่มีการจำกัดขนาดความจุแน่นอน (Fixed-capacity) และทำงานด้วยลำดับแบบเข้าหลังออกก่อน (LIFO)

### เหตุผลในการออกแบบ 
1. **โครงสร้างเก็บข้อมูลภายใน (Internal Storage):** เลือกใช้อาร์เรย์พื้นฐาน (`Object[] data`) แทน `ArrayList` เพื่อบังคับขนาดความจุคงที่ ลดภาระการจัดการหน่วยความจำ (Memory Overhead) และรับประกันประสิทธิภาพการทำงานในทุกการทำงานหลัก
2. **กลยุทธ์การเปลี่ยนแปลงข้อมูล (Mutability Strategy):** ออกแบบเป็น Mutable ADT เพื่อประสิทธิภาพสูงสุด โดยมีเมธอดประเภท Producer (`pushCopy`) ช่วยในการสำเนาข้อมูลได้อย่างปลอดภัย
3. **กลยุทธ์การป้องกันข้อผิดพลาด (Defensive Strategy):** โยน Exception ที่ชัดเจน (`IllegalArgumentException`, `IllegalStateException`) สำหรับข้อผิดพลาดจากผู้ใช้งานภายนอก และใช้ Assertions ภายใน (`checkRep()`) เพื่อคุ้มครองความถูกต้องของ Rep Invariant (RI)

---

## 2. Abstraction Function & Representation Invariant

```text
Abstraction Function (AF):
  AF(data, size, cap) = สแตกที่บรรจุสมาชิกเรียงจากส่วนล่างสุด (data[0]) 
                        ไปจนถึงส่วนบนสุด (data[size - 1]) 
                        โดยมีความจุสูงสุดเท่ากับ cap

Representation Invariant (RI):
  - data != null                            : อาร์เรย์ที่ใช้เก็บข้อมูลต้องมีอยู่จริง
  - cap > 0                                 : ขนาดความจุสูงสุดต้องมากกว่า 0 เสมอ
  - data.length == cap                      : ขนาดจริงของอาร์เรย์ต้องเท่ากับค่าความจุพอดี
  - 0 <= size <= cap                        : จำนวนข้อมูลปัจจุบันต้องอยู่ระหว่าง 0 ถึง cap
  - data[i] != null (สำหรับ 0 <= i < size)   : ช่องที่เก็บข้อมูลจริงต้องไม่เป็น null
  - data[j] == null (สำหรับ size <= j < cap) : ช่องว่างที่เหลือต้องล้างค่าเป็น null เสมอ (ป้องกัน Memory Leak)
```

---

## 3. ข้อกำหนดของเมธอด (Specifications of Operations)

### 3.1 Creators (เมธอดสร้างวัตถุ)
```text
public BoundedStack(int cap)
  requires : cap > 0
  effects  : สร้างสแตกว่างเปล่าที่มีความจุสูงสุดเท่ากับ cap
  throws   : IllegalArgumentException หากค่า cap น้อยกว่าหรือเท่ากับ 0
```

### 3.2 Mutators & State Transitions (เมธอดปรับเปลี่ยนสถานะ)
```text
public void push(E item)
  requires : item != null, size < cap
  effects  : นำ item เพิ่มเข้าไปที่ส่วนบนสุด (Top) ของสแตก
  throws   : IllegalArgumentException ถ้า item == null
             IllegalStateException ถ้าสแตกเต็มความจุ (stack is full)

public E pop()
  requires : size > 0 (สแตกไม่ว่างเปล่า)
  effects  : ลบและคืนค่าไอเทมที่อยู่บนสุด (Top) พร้อมล้างอ้างอิงในตำแหน่งนั้นเป็น null
  throws   : IllegalStateException ถ้าสแตกว่างเปล่า (stack is empty)

public void clear()
  requires : ไม่มี (none)
  effects  : ลบไอเทมทั้งหมดออกจากสแตก และล้างค่าอ้างอิงในหน่วยความจำทั้งหมดให้เป็น null
```

### 3.3 Producer Methods (เมธอดสร้างวัตถุใหม่)
```text
public BoundedStack<E> pushCopy(E item)
  requires : item != null, size < cap
  effects  : คืนค่าอินสแตนซ์ BoundedStack ตัวใหม่ที่คัดลอกสมาชิกปัจจุบันทั้งหมด 
             พร้อมกับเพิ่ม item ใหม่เข้าไปที่ส่วนบนสุด (Top) 
             โดยสแตกเดิม (Current stack) จะไม่มีการเปลี่ยนแปลงใดๆ
  throws   : IllegalArgumentException ถ้า item == null
             IllegalStateException ถ้าสแตกปัจจุบันเต็มแล้ว (stack is full)
```

### 3.4 Observer Methods (เมธอดสำหรับอ่านข้อมูลและตรวจสอบสถานะ)
```text
public E peek()
  requires : size > 0 (สแตกไม่ว่างเปล่า)
  effects  : คืนค่าไอเทมที่อยู่บนสุด (Top) โดยไม่มีการลบออก
  throws   : IllegalStateException ถ้าสแตกว่างเปล่า (stack is empty)

public int size()
  requires : ไม่มี (none)
  effects  : คืนค่าจำนวนสมาชิกปัจจุบันในสแตก

public int capacity()
  requires : ไม่มี (none)
  effects  : คืนค่าความจุสูงสุดของสแตก (cap)

public boolean isEmpty()
  requires : ไม่มี (none)
  effects  : คืนค่า true ถ้าสแตกว่างเปล่า (size == 0) นอกเหนือจากนั้นคืนค่า false

public boolean isFull()
  requires : ไม่มี (none)
  effects  : คืนค่า true ถ้าสแตกเต็มความจุ (size == cap) นอกเหนือจากนั้นคืนค่า false
```

---

## 4. ทางเลือกที่ตัดทิ้งและข้อดีข้อเสีย

1. **ตัดทิ้ง: การใช้ Java Collections (`ArrayList<E>`)**
   * *เหตุผล:* แม้ `ArrayList` จะจัดการเรื่อง Dynamic Array ได้ง่าย แต่โจทย์ต้องการสแตกแบบ **Bounded Capacity (ความจุคงที่)** การใช้ `Object[]` ช่วยประหยัด Memory Overhead และทำให้การตรวจสอบ Memory รัั่วไหล (การล้าง Reference ช่องที่ว่างให้เป็น `null`) ชัดเจนกว่า
2. **ตัดทิ้ง: การทำเป็น Immutable ADT ทั้งหมด**
   * *เหตุผล:* การสร้าง Object ใหม่ทุกครั้งที่มีการ `push` หรือ `pop` จะสร้างภาระหนักให้ Garbage Collector ในด้าน Time และ Space การเลือกทำเป็น **Mutable ADT** ร่วมกับเมธอด Producer แยกต่างหากอย่าง `pushCopy` ช่วยให้ประสิทธิภาพการทำงานทั่วไปในขณะที่ยังยืดหยุ่นถ้าต้องการก็อปปี้ข้อมูล
