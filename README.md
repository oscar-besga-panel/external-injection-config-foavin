# External Injection Config Foavin - For Avaje Injection
## external-injection-config-foavin

### Annotation @Config

This is a project to allow configuration injection in parameters/properties with annotations with [Avaje Inject](https://avaje.io/inject/).  
It is a plugin and code processor for Avaje Inject.   
  
  
For example:  
```java

@Singleton
public class ExampleA {


    public ExampleA(@Config("SHELL") ConfigValue<String> shell, @Config("USER") String user) {
        System.out.println("ExampleA > SHELL > " + shell.get());
        System.out.println("ExampleA > USER > " + user);
    }

}
```
  
There are 3 values a `@Config` element can get:  
* `value`: the property name. Required.  
* `defaultValue`: a default value. Optional, empty by default  
* `errorIfNotFound`: if the resolution is null or empty, a `ConfigNotFoundException` exception will be thrown. Optional, false by default   

Usually, having a default value imposed makes the errorIfNotFound not applicable, as the default value won't be null or empty and having that value is the programmer intent.  

```java


    public ExampleB1(@Config("SHELL") ConfigValue<String> shell) {
    [...]

    public ExampleB2(@Config(value = "SHELL", defaultValue="/bin/bash") ConfigValue<String> shell) {
    [...]

    public ExampleB3(@Config(value = "SHELL", errorIfNotFound=true) ConfigValue<String> shell) {
    [...]

```


A `@Config` annotation can be attached to:  
* Primitive values (boolean, int, etc), where the value is resolved and assigned directly  
* Wrapper classes (Boolean, Integer, etc.) and String where the value is resolved and assigned directly  
* `ConfigValue<T>`, where T is a String or wrapper class, where the value is resolved and returned when it is accessed (using `get` method). If the value changes on the provider, the new value is returned when called.  

```java
@Singleton
public class ExampleC {

    private final ConfigValue<String> shell;
    private final String user;
    
    public ExampleA(@Config("SHELL") ConfigValue<String> shell, @Config("USER") String user,
                    @Config("PID") int pid, @Config("PARENT_PID") Integer parentPid) {
[...]
        
```


The `@Config` annotation works in:  
* Constructor parameters on classes marked for injection (singletons, components, factories, lazy beans)
* A property of a class that is specifically injected

I rather use this
```java
@Singleton
public class ExampleD {

    private final ConfigValue<String> shell;
    private final String user;
    
    public ExampleD(@Config("SHELL") ConfigValue<String> shell, @Config("USER") String user) {
        this.shell = shell;
        this.user = user;
    }

}
```

But this also works
```java
@Singleton
public class ExampleE {

    @Inject @Config("SHELL") ConfigValue<String> shell;
    @Inject @Config("USER") String user;
    
    public ExampleE() { }

}
```

### Types supported

Current types supported:
* All primitive types: byte, short, int, long, float, double, char, boolean
* Al wrapper classes: Byte, Short, Integer, Long, Float, Double, Character, Boolean
* Strings
* (commig soon) String lists: as comma separated values, like `"one,two,3,others"`  
* (commig soon) String maps: as comma separated key-values with semicolons, like `"one:ONE,two:222,3:THREE,key:value"`  


### Configuration provider

The configuration provider is the class that provides the desired values given the properties.  
It's an interface with one required method to implement, `getRaw` method.  
You must have an implementation that meets your needs.

There is a default configuration provider, but to provide one of your own you must implement the `ConfigProvider` interface.  
* Implement the `getRaw` method, the others only if you know very well what are you doing.  
* The `getRaw` method receives the property name and returns the associated value, and can return null or empty
* If not provided in your project, there is a default configuration provider named `DefaultSystemAndEnvConfigProvider`. It looks to the system properties first and system environment variables second.  
* Other provider is `PropertyFileConfigProvider`, that uses a properties object to provide values.  


Also, the `onChange` method should be called when the underlying object detects or produces changes in the properties.    
But this is totally optional.    
You can use the class `OnChangeHelper` to add listeners and configure an asyn or sync calls to the listeners. You call on to alert the listener of possible changes.    
You can use it by extending this class and 'ConfigProvider' in one properties provider or by composition (or whatever you like).    
This combines well with the `ConfigValue<T>` objects, that will resolve again the property returning the current value.  


### Miscelanea

The package is `external.injection.config.foavin` and the project name is `external-injection-config-foavin`  






| Component | Version       |
| -------- |---------------|
| *This project* | 0.6           |
| Java | 11  or higher |
| Avaje Inject | 12.8          |
| Junit | 5.10          |
  
  
 Made with help of Google Gemini AI.  
