public class Person {
    String name;
    int age;
    String address;

    public Person(String name, int age, String address) {
        System.out.println("Person constructor");
        this.name = name;
        this.age = age;
        this.address = address;
    }

    public void displayInfo() {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Address: " + address);
    }
}

interface SpecialFunctionality {
    void fire();
}

class Worker extends Person implements SpecialFunctionality {
    String workerID;

    public Worker(String name, int age, String address, String workerID) {
        super(name, age, address);
        this.workerID = workerID;
    }

    public void updateWorkerInfo(String address) {
        this.address = address;
    }

    public void updateWorkerInfo(int age) {
        this.age = age;
    }

    @Override
    public void fire() {
        this.address = "Fired";
        System.out.println("Worker " + workerID + " has been fired!");
    }
}