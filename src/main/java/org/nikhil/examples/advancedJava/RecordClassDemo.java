package org.nikhil.examples.advancedJava;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

record Employee(String name, int age, String department) {
    // You can add methods if needed
    public String getDetails() {
        return "Employee{name='" + name + "', age=" + age + ", department='" + department + "'}";
    }
}

public class RecordClassDemo {

    public static void main(String[] args) {
        Employee emp1 = new Employee("John Doe", 30, "Engineering");
        System.out.println(emp1.getDetails());

    }
}

// Is Employee class immutable?
// Yes, record classes are immutable by default. Once an instance of a record is created, its fields cannot be changed.

// Is it shallow immutability or deep immutability?
// Record classes provide shallow immutability. The fields themselves cannot be changed, but if a field is a mutable object (like a List or Map),
// the contents of that object can still be modified. For deep immutability, you would need to ensure that all fields are also immutable or provide
// defensive copies of mutable objects.
// like how can it be changed if it is immutable? show me sample code of changing the value of a field in a record class.
// In a record class, you cannot change the value of its fields directly because they are final. However, if a field is a mutable object (like a List or Map),
// you can modify the contents of that object. Here's an example:
// Example of a record class with a mutable field

record EmployeeWithMutableField(String name, List<String> skills) {
    // You can add methods if needed
    public String getDetails() {
        return "Employee{name='" + name + "', skills=" + skills + "}";
    }
}

// How to make it deep immutable? show me sample code of making the record class deep immutable.
// To make a record class deep immutable, you should ensure that all fields are immutable. For example, instead of using a mutable List, you can use an immutable List from the `java.util.Collections` class or return a copy of the List. Here's an example:

record EmployeeDeepImmutable(String name, List<String> skills) {
    // You can add methods if needed
    public String getDetails() {
        return "Employee{name='" + name + "', skills=" + skills + "}";
    }
}

// Usage:
// Create an immutable list of skills
// List<String> skills = Collections.unmodifiableList(Arrays.asList("Java", "Python", "C++"));
// EmployeeDeepImmutable emp = new EmployeeDeepImmutable("Jane Doe", skills);
// Now, if you try to modify the skills list, it will throw an UnsupportedOperationException
// ok so while creating the record class, we can make it deep immutable by using unmodifiableList or unmodifiableMap for mutable fields. This way,
// even if the field is a collection, it cannot be modified after the record instance is created.
// Yes, that's correct. By using `Collections.unmodifiableList()` or `Collections.unmodifiableMap()` for mutable fields in a record class,
// you can ensure that the contents of those collections cannot be modified after the record instance is created. This approach helps achieve deep
// immutability for the record class.

// How does it internally work? How does it make the record class immutable? show me the sample code of the generated code of the record class.
// Internally, when you define a record class in Java, the compiler generates a final class with private final fields for each component of the record. It also generates a constructor, accessor methods (getters), and implementations of `equals()`, `hashCode()`, and `toString()`. Here's an example of what the generated code might look like for the `Employee` record class:
// Generated code for the Employee record class
/*
final class Employee {
    private final String name;
    private final int age;
    private final String department;

    public Employee(String name, int age, String department) {
        this.name = name;
        this.age = age;
        this.department = department;
    }

    public String name() {
        return name;
    }

    public int age() {
        return age;
    }

    public String department() {
        return department;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        Employee employee = (Employee) o;
        return age == employee.age && name.equals(employee.name) && department.equals(employee.department);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age, department);
    }

    @Override
    public String toString() {
        return "Employee{name='" + name + "', age=" + age + ", department='" + department + "'}";
    }
}
*/
