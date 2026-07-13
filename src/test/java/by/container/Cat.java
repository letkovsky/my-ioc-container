package by.container;

import by.container.annotation.Component;
import by.container.annotation.Destroy;
import by.container.annotation.Init;
import by.container.annotation.Value;

@Component
public class Cat {
    private String name;

    public Cat(@Value("Test Cat") String name) {
        this.name = name;
    }

    @Init
    public void init(){
        System.out.println("Cat Init");
    }

    @Init
    public void init2() {
        System.out.println("Cat Init 2");
    }

    @Destroy
    public void destroy(){
        System.out.println("Destroy Cat ");
    }


    @Override
    public String toString() {
        return "Cat{" +
                "name='" + name + '\'' +
                '}';
    }
}
