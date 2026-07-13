package by.container;

public class Dog {
    private String name;

    public Dog(String name) {
        this.name = name;
    }

    public void destroy(){
        System.out.println("Destroy Dog");
    }

    @Override
    public String toString() {
        return "Dog{" +
                "name='" + name + '\'' +
                '}';
    }
}
