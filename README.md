[![Open Source Love](https://badges.frapsoft.com/os/v3/open-source.svg?v=103)](https://github.com/ellerbrock/open-source-badges/)
![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Supported JVM Versions](https://img.shields.io/badge/JVM-11+-brightgreen.svg?&logo=openjdk)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://github.com/oscar-besga-panel/external-injection-config-foavin/blob/main/LICENSE)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/d3cabcf7fc094bd881baca29f4c07922)](https://app.codacy.com/gh/oscar-besga-panel/external-injection-config-foavin/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)
[![Maven Central Version](https://img.shields.io/maven-central/v/io.github.oscar-besga-panel/external-injection-config-foavin)](https://central.sonatype.com/artifact/io.github.oscar-besga-panel/external-injection-config-foavin)

# External Injection Config Foavin - For Avaje Injection
```
group=io.github.oscar-besga-panel
artifactId=external-injection-config-foavin
```

## Annotation @Config


### Basics

This is a project to allow configuration injection in parameters/properties with annotations with [Avaje Inject](https://avaje.io/inject/).  
It is a plugin and code processor for Avaje Inject.   

It can be used with Java11 or later.  
 
With more than 40 tests, examples and documented code, this project is totally usable.  
  
For example:  
```java

@Singleton
public class ExampleA {


    public ExampleA(@Config("SHELL") ConfigValue<String> shell, @Config("USER") String user, @Config("PORT") int port) {
        System.out.println("ExampleA > SHELL > " + shell.get());
        System.out.println("ExampleA > USER > " + user);
        System.out.println("ExampleA > PORT > " + port);
    }

}
```
  
There are 3 values a `@Config` element can get:  
* `value`: the property name. Required.  
* `defaultValue`: a default value. Optional, empty by default  
* `errorIfNotFound`: if the resolution is null, a `ConfigNotFoundException` exception will be thrown. Optional, false by default   

Usually, having a default value imposed makes the errorIfNotFound not applicable, as the default value won't be null or empty and having that value is the programmer intent.  

```java


    public ExampleB1(@Config("SHELL") ConfigValue<String> shell) {
    [...]

    public ExampleB2(@Config(value = "SHELL", defaultValue="/bin/bash") ConfigValue<String> shell) {
    [...]

    public ExampleB3(@Config(value = "SHELL", errorIfNotFound=true) ConfigValue<String> shell) {
    [...]

```

You must provide a `ConfigurationProvider` class that will resolve the `@Config` value - the properties / keys / configurations.  
There are many types and ways; more on that later.  
  
  
A `@Config` annotation can be attached to:  
* Primitive values (boolean, int, etc), where the value is resolved and assigned directly  
* Wrapper classes (Boolean, Integer, etc.) and String where the value is resolved and assigned directly
* Durations
* Lists and Maps (of String)
* `ConfigValue<T>`, where T is a String or wrapper class, where the value is resolved and returned when it is accessed (using `get` method).  
It can be used with all the types above.  
If the value changes on the provider, the new value is returned when called.  

### Null values

Take in account that primitives, wrappers, durations, lists and maps *can't be null*, if not found and no default value, they will have a base default value.
|Type|Base value when null| Notes |
|----|--------------------|-------|
|String|	""||
|Boolean / boolean|	false||
|Character / char|	'\u0000'||
|Byte / byte|	(byte) 0||
|Short / short|	(short) 0||
|Integer / int|	0||
|Long / long|	0L||
|Float / float|	0.0f||
|Double / double|	0.0d||
|Duration|	Duration.ZERO||
|List<String>|	Collections.emptyList()| Empty or with values, the list is unmodificable|
|Map<String, String>|	Collections.emptyMap()|Empty or with values, the map is unmodificable|


On the other hand, `ConfigValue<T>` won't be null itself, but *can return null* (or throw error, or return a value). 


### Error if not found


If you use the `errorIfNotFound` tag, take in account where the exception could be thrown:    
* If you use a native or wrapper or String, it will be resolved at registration time, so the exception is launched inmediatly (in Bean build)
* If you use a `ConfigValue<T>` property, it will be resolved when accessed. So if an exception is going to be launched, this will be the moment.  


```java
@Singleton
public class ExampleC {

    private final ConfigValue<String> shell;
    private final String user;
    
    public ExampleC(@Config(value = "SHELL", errorIfNotFound = true) ConfigValue<String> shell,
                    @Config(value = "USER", errorIfNotFound = true) String user,
                    @Config("PID") int pid, @Config("PARENT_PID") Integer parentPid) {
[...]
        
```

If `SHELL` is not found, the error will be thrown when accesing by `ConfigValue<>.get()`, whenever it is called.  
If `USER` is not found, the error will be thrown when creating `ExampleC` in the creation time (usually inside the scope builder).  


### Where it works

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
* String lists: as comma separated values, like `one,two,3,others`  
* String maps: as comma separated key-values with semicolons, like `one=ONE,two=222,3=THREE,key=value`
* Duration: with java.time.Duration, format `PnDTnHnMn.nS`, similar to ISO-8601 standard (also with sings)
  
This conversion behaviour can be altered by the ConfigProvider, this is the default.  

## Configuration provider

### Basics for providers  

The configuration provider is the class that provides the desired values given the properties.  
It's an interface with one required method to implement, `getRaw` method.  
You must have an implementation that meets your needs.

There is a default configuration provider, but to provide one of your own you must implement the `ConfigProvider` interface.  
* Implement the `getRaw` method, the others only if you know very well what are you doing.  
* The `getRaw` method receives the property name and returns the associated value, and can return null or empty
* If not provided in your project, there is a default configuration provider named `DefaultSystemAndEnvConfigProvider` that will be used.

On the other hand, you can provide a simpler anonymous provider just in the bean building:
```java
        final Map<String, String> properties = new HashMap<>();
        BeanScope scope = BeanScope.builder().
                bean(ConfigProvider.class, key -> properties.get(key)).
                build();
```

### Existing providers
There are 5 existing providers in the code, these are:  

* `DefaultSystemAndEnvConfigProvider`: It looks to the system properties first and system environment variables second.  
   If no other is injected, this is used by default.  
* `PropertyFileConfigProvider`: uses a properties object to provide values.    
* `MemoryConfigProvider`, which uses a internal map to store values in-memory.      
   It has built-in onChange and extends OnChangeHelper to propagate events when values are added.  
* `AvajeConfigAsConfigProvider`: uses Avaje Config as config provider, with a customized ConfigProvider implementation.
  *CAUTION:* you must provide avaje-config library in your project to use it, won't work otherwise
* `CommonsConfigurationAsConfigProvider`: uses Common Config2 as config provider _(This needs more work)_  
   *CAUTION:* you must provide commonsConfig2 library in your project to use it, won't work otherwise  
  
These providers are not used in the bean injector by default, so you must inject the one you wish to use.    
There are many ways to do it, two of them are:  
1. Instanciate and assing manually:  
```java
    Properties properties = // whatever
    PropertiesConfigProvider propertiesConfigProvider = new PropertiesConfigProvider();
    BeanScope scope  = BeanScope.builder().
                bean(ConfigProvider.class, propertiesConfigProvider).
                build();
```
2. Use @Inject into a subclass:  
```java
    @Inject 
    class MemoryConfigProvider extends MemoryConfigProvider {
        // whatever
    }
```


### Getting properties dynamically

If you want to access the properties dynamically, you can use the config provider methods.  
This doesn't need to have a `@Config` annotation in your code.

```java
ConfigProvider provider = scope.get(ConfigProvider.class);
String host = provider.resolveString("host");
String port = provider.resolveInteger("port", true); // for errorIfNotFound
ConfigValue<String> user = provider.resolveStringConfigValue("user", "anonymous"); // default value
```

### Change events

Also, the `onChange` method should be called when the underlying object detects or produces changes in the properties.      
But this is totally optional.      
You can use the class `OnChangeHelper` to add listeners and configure an asyn or sync calls to the listeners. You call on to alert the listener of possible changes.  
You can use it by extending this class and 'ConfigProvider' in one properties provider or by composition (or whatever you like).      
This combines well with the `ConfigValue<T>` objects, that will resolve again the property returning the current value.


## Subprojects

### Examples

*Examples* are projects that you can see `@Config` in action and look how it works
- examplesRandom: random examples that I used during development
- examplesBasic: basic usages and types, you can see how it is used
- examplesWebserver: a webserver run with avaje-inject, avaje-http with jex, mybatis with a local dbase


## Miscelanea

The package is `external.injection.config.foavin` and the project name is `external-injection-config-foavin`  


**Compatibility matrix**:
| Component | Release 1.X       |
| -------- |---------------|
| *This project* | 1.6           |
| Java | 11  or higher |
| Avaje Inject | 12.8          |
| Junit | 5.10          |


On maven central: https://central.sonatype.com/artifact/io.github.oscar-besga-panel/external.injection.config.foavin/overview
  

Made with help of [Google Gemini AI](https://gemini.google.com/app).    

Also thanks for the people of Avaje discord for their help.
