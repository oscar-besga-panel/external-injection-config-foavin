# External Injection Config Foavin - For Avaje Injection
## external-injection-config-foavin

This is a project to allow configuration injection in parameters with annotations with [Avaje Inject](https://avaje.io/inject/).  
It is a plugin and code processor for Avaje Inject.   
  
  
For example:  
```java

@Singleton
public class ExampleA {


    public ExampleA(@Config("SHELL") ConfigValue<String> shell) {
        System.out.println("ExampleA > SHELL > " + shell.get());
    }

}
```
  
There are 3 values a `@Config` element can get:  
* `value`: the property name. Required.  
* `defaultValue`: a default value. Optional, null by default  
* `errorIfNotFound`: if the resolution is null, an `` exception will be thrown. Optional, false by default   

```java


    public ExampleA(@Config("SHELL") ConfigValue<String> shell) {
    [...]

    public ExampleA(@Config(value = "SHELL", defaultValue="/bin/bash") ConfigValue<String> shell) {
    [...]

    public ExampleA(@Config(value = "SHELL", errorIfNotFound=true) ConfigValue<String> shell) {
    [...]

```

The parameter `ConfigValue` will return the current property value with the `get()` method.  
There is no reload of variables/configurations rigth now.  



| Component | Version |
| -------- | ------- |
| *This project* | 0.2 |
| Java | 11 |
| Avaje Inject | 12.8 |
| Junit | 5.10 |


There is a default configuration provider, but to provide one of your own you must implement the `external.injection.config.foavin.provider.ConfigProvider` implementation.
* The default configuration provider `DefaultSystemAndEnvConfigProvider`, looks to the system properties first and system environment variables second. 
* Other provider is `PropertyFileConfigProvider`, that uses a propeties object to provide values



The package is `external.injection.config.foavin` and yhe project name is `external-injection-config-foavin`


 Made with help of Google Gemini AI.  
