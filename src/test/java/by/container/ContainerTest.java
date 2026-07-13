package by.container;

import by.container.annotation.Component;
import org.junit.jupiter.api.Test;
import org.reflections.Reflections;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ContainerTest {


    @Test
    void run(){
        Container container = new Container(RootConfiguration.class);
        List<Object> beans = container.getBeans();
        System.out.println(beans);

        container.close();
    }
}