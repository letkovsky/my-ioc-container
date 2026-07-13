package by.container;

import by.container.annotation.*;

@Configuration
@ComponentScan(basePackage = "by.container")
public class RootConfiguration {

//    @Bean(initMethods = {"init", "init2"})
//    public Cat cat(@Value("Test Cat") String name){
//        return new Cat(name);
//    }
//
//    @Bean(destroyMethods = {"destroy"})
//    public Cat cat2(@Value("Test Cat2") String name){
//        return new Cat(name);
//    }

    @Bean(destroyMethods = "destroy")
    public Dog dog(@Value("Test Dog") String name){
        return new Dog(name);
    }

//    @Bean
//    public User user(@Value("Test User") String name, @Qualifier("cat") Cat cat, Dog dog){
//        return new User(name, cat, dog);
//    }
}
