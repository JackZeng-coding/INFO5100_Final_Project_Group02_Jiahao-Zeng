/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.person;

/**
 * @author jiahao zeng 
 * A real person in the ecosystem (e.g. a salesperson, a
 * warehouse staff member). Holds personal info only; login and permissions live
 * in UserAccount and Role.
 */
public class Person {

    // Shared by ALL Person objects: used to generate unique IDs
    private static int counter = 1;

    // final = assigned once in the constructor, never changed afterwards
    private final String personId;
    private String firstName;
    private String lastName;
    private String email;
    private int age;

    public Person(String firstName, String lastName, String email, int age) {
        this.personId = String.format("P%04d", counter++);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.age = age;
    }

    // ----- Getters -----
    public String getPersonId() {
        return personId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    // ----- Setters (no setter for personId: the ID dont change) -----
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAge(int age) {
        this.age = age;
    }

    // Shown automatically when a Person is put into a JComboBox or JTable
    @Override
    public String toString() {
        return getFullName();
    }
}
