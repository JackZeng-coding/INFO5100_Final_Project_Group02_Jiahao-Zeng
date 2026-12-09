/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.person;

import java.util.ArrayList;

/**
 *
 * @author jiahao zeng 
 * Holds and manages the people who belong to one organization.
 */
public class PersonDirectory {

    private final ArrayList<Person> personList;

    public PersonDirectory() {
        personList = new ArrayList<>();
    }

    public ArrayList<Person> getPersonList() {
        return personList;
    }

    public Person createPerson(String firstName, String lastName, String email, int age) {
        Person person = new Person(firstName, lastName, email, age);
        personList.add(person);
        return person;
    }

    /**
     * Finds a person by ID. Returns null if not found.
     */
    public Person findById(String personId) {
        if (personId == null) {
            return null;
        }
        for (Person person : personList) {
            if (person.getPersonId().equals(personId)) {
                return person;
            }
        }
        return null;
    }

    public boolean removePerson(Person person) {
        return personList.remove(person);
    }
}
