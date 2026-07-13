package by.container;

import by.container.annotation.*;
import org.reflections.Reflections;

import java.lang.reflect.*;
import java.util.*;


//constructor
//field
//setter

//java base
//annotation base
//xml

//read definition
//factory
//close

public class Container {

    public Class<?> configurationClass;

    public Map<String, Object> container = new HashMap<>();

    public Container(Class<?> configurationClass) {
        this.configurationClass = configurationClass;

        List<Method> methods = readBeanDefinitions();
        List<Constructor<?>> constructors = readBeanClasses();
        int maxParametersCount = getMaxParametersCount(methods, constructors);
        beanFactory(methods, constructors, maxParametersCount);
    }


    private List<Constructor<?>> readBeanClasses(){
        List<Constructor<?>> list = new ArrayList<>();
        String s = configurationClass.getDeclaredAnnotation(ComponentScan.class).basePackage();
        Reflections reflections = new Reflections(s);
        Set<Class<?>> typesAnnotatedWith = reflections.getTypesAnnotatedWith(Component.class);
        for (Class<?> aClass : typesAnnotatedWith) {
            Constructor<?>[] declaredConstructors = aClass.getDeclaredConstructors();
            list.add(declaredConstructors[0]);
        }
        list.sort(new ConstructorParameterCountComparator());

        return list;
    }

    private List<Method> readBeanDefinitions() {
        Method[] declaredMethods = configurationClass.getDeclaredMethods();
        List<Method> methods = new ArrayList<>();
        for (Method declaredMethod : declaredMethods) {
            if (declaredMethod.isAnnotationPresent(Bean.class)) {
                methods.add(declaredMethod);
            }
        }
        methods.sort(new MethodParameterCountComparator());
        return methods;
    }

    private Object[] searchDependencies(Parameter[] dep) {
        List<Object> objects = new ArrayList<>();
        for (Parameter parameter : dep) {
            if (parameter.isAnnotationPresent(Qualifier.class)) {
                String value1 = parameter.getDeclaredAnnotation(Qualifier.class).value();
                Object o = container.get(value1);
                objects.add(o);
            } else if (parameter.isAnnotationPresent(Value.class)) {
                String value = parameter.getDeclaredAnnotation(Value.class).value();
                objects.add(value);
            } else {
                Class<?> type = parameter.getType();
                for (Object value : container.values()) {
                    if (value.getClass().equals(type)) {
                        objects.add(value);
                        break;
                    }
                }
            }
        }
        return objects.toArray();
    }

    private int getMaxParametersCount(List<Method> methods, List<Constructor<?>> constructors){
        int methodsParametersCount = 0;
        int constructorsParameterCount = 0;
        for (Method method : methods) {
            if (method.getParameterCount() > methodsParametersCount) {
                methodsParametersCount = method.getParameterCount();
            }
        }
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() > constructorsParameterCount) {
                constructorsParameterCount = constructor.getParameterCount();
            }
        }
        return Integer.max(methodsParametersCount, constructorsParameterCount);
    }

    private void beanFactory(List<Method> methods , List<Constructor<?>> constructors, int max) {
        try {
            Object o = configurationClass.getDeclaredConstructors()[0].newInstance();
            for (int i = 0; i <= max; i++) {
                for (Method method : methods) {
                    if (method.getParameterCount() == i) {
                        String name = method.getName();
                        Object invoke = method.invoke(o, searchDependencies(method.getParameters()));
                        String[] strings = method.getDeclaredAnnotation(Bean.class).initMethods();
                        for (String string : strings) {
                            invoke.getClass().getDeclaredMethod(string).invoke(invoke);
                        }
                        container.put(name, invoke);
                    }
                }
                for (Constructor<?> constructor : constructors) {
                    if (constructor.getParameterCount() == i) {
                        Object o1 = constructor.newInstance(searchDependencies(constructor.getParameters()));
                        String s = o1.getClass().getSimpleName().toLowerCase();
                        for (Method declaredMethod : o1.getClass().getDeclaredMethods()) {
                            if (declaredMethod.isAnnotationPresent(Init.class)) {
                                declaredMethod.invoke(o1);
                            }
                        }
                        container.put(s, o1);
                    }
                }
            }
            setFields();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.printStackTrace();
        }

    }

    private void setFields(){
        for (Object value : container.values()) {
            Field[] declaredFieldsClass = value.getClass().getDeclaredFields();
            for (Field fieldsClass : declaredFieldsClass) {
                if (fieldsClass.isAnnotationPresent(Autowired.class)){
                    String type = fieldsClass.getType().getSimpleName().toLowerCase();
                    Object objectField = container.get(type);
                    fieldsClass.setAccessible(true);
                    try {
                        fieldsClass.set(value,objectField);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
                if (fieldsClass.isAnnotationPresent(Value.class)){
                    String value1 = fieldsClass.getDeclaredAnnotation(Value.class).value();
                    fieldsClass.setAccessible(true);
                    try {
                        fieldsClass.set(value, value1);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            }
            // setters
            Method[] declaredMethods = value.getClass().getDeclaredMethods();
            for (Method declaredMethod : declaredMethods) {
                if (declaredMethod.isAnnotationPresent(Autowired.class)){
                    for (Parameter parameter : declaredMethod.getParameters()) {
                        String s = parameter.getType().getSimpleName().toLowerCase();
                        Object o = container.get(s);
                        try {
                            declaredMethod.invoke(value, o );
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }

    public void close() {
        List<Method> methods = readBeanDefinitions();
        for (Method method : methods) {
            String[] strings = method.getDeclaredAnnotation(Bean.class).destroyMethods();
            for (String string : strings) {
                if (!string.isEmpty()) {
                    String name = method.getName();
                    Object o = container.get(name);
                    try {
                        o.getClass().getDeclaredMethod(string).invoke(o);
                    } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        Collection<Object> values = container.values();
        for (Object value : values) {
            Method[] declaredMethods = value.getClass().getDeclaredMethods();
            for (Method declaredMethod : declaredMethods) {
                if (declaredMethod.isAnnotationPresent(Destroy.class)){
                    try {
                        declaredMethod.invoke(value);
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    public List<Object> getBeans() {
        return new ArrayList<>(container.values());
    }

    public Object getBean(String name) {
        return container.get(name);
    }
}
