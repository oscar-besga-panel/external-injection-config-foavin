This project is a little particular itself  
It uses Java21  
and there are database generated classes in 'examples/examplesWebserver/src/main/java/external/injection/config/foavin/examples/webserver/mb'.

Also, it is made with 
- avaje-http-generator (to inject `@Get` controllers)
- avaje-jex to use internal jdk server
- avaje-jsonb to bind json responses to model
- mybatis to access database and generate mappers and models
- hiraki-cp to pool connections
- h2 database to use a database file to store data (ok, only one table with one row)
- and avaje-inject and my 'external.injection.config.foavin' plugin
  

But it works, even if simple and needs more work, showing that a webserver with `@Config` is possible.  
  
To test it, use  
http://localhost:8080/one

It will return  
```json
{"xkeys":"one                                                                                                                                                                                                                                                            ",
 "xvalues":"111                                                                                                                                                                                                                                                            "}
```
  
Or use
curl -X GET http://localhost:8088/one  
  

To close the server gracefully  
curl -X POST http://localhost:8080/close  


If database is empty, execute
```sql
CREATE TABLE PUBLIC.XKEYVALUES (
	XKEYS CHARACTER VARYING NOT NULL,
	XVALUES CHARACTER VARYING NOT NULL,
	CONSTRAINT XKEYVALUES_PK PRIMARY KEY (XKEYS)
);
INSERT INTO PUBLIC.XKEYVALUES (XKEYS,XVALUES) VALUES ('one','1');


```