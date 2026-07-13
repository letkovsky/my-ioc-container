package by.container;

import by.container.annotation.Autowired;
import by.container.annotation.Component;
import by.container.annotation.Value;

@Component
public class User {

    @Autowired
    private Cat cat;

    @Autowired
    private Dog dog;

    @Value("Test User")
    private String name;

//    public User(@Value("Test User") String name, Cat cat, Dog dog) {
//        this.cat = cat;
//        this.dog = dog;
//        this.name = name;
//    }

    @Override
    public String toString() {
        return "User{" +
                "cat=" + cat +
                ", dog=" + dog +
                ", name='" + name + '\'' +
                '}';
    }

//    @Autowired
    public void setCat(Cat cat) {
        this.cat = cat;
    }

//    @Autowired
    public void setDog(Dog dog) {
        this.dog = dog;
    }
}
