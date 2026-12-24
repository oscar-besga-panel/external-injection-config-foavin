package external.injection.config.foavin.examples.webserver;

import external.injection.config.foavin.Config;
import external.injection.config.foavin.examples.webserver.mb.mapper.XkeyvaluesMapper;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;


@Singleton
public class ExampleWebserverBBDD implements AutoCloseable {

    private static final List<Class<?>> MAPPERS = List.of(XkeyvaluesMapper.class);

    private final HikariDataSource hikariDataSource;
    private final SqlSessionFactory sqlSessionFactory;

    @Inject
    public ExampleWebserverBBDD(@Config("driver") String driver, @Config("jdbc") String jdbc,
                                @Config("user") String user, @Config("pass") String pass)  {
        HikariConfig config = new HikariConfig();
        config.setUsername(user);
        config.setPassword(pass);
        config.setDriverClassName(driver);
        config.setJdbcUrl(jdbc);
        config.addDataSourceProperty( "cachePrepStmts" , "true" );
        config.addDataSourceProperty( "prepStmtCacheSize" , "250" );
        config.addDataSourceProperty( "prepStmtCacheSqlLimit" , "2048" );
        hikariDataSource = new HikariDataSource(config);
        TransactionFactory transactionFactory = new JdbcTransactionFactory();
        Environment environment = new Environment("conduit", transactionFactory, hikariDataSource);
        Configuration configuration = new Configuration(environment);
        MAPPERS.forEach(configuration::addMapper);
        sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
        System.out.println("Database provided");
    }

    public SqlSessionFactory getSqlSessionFactory() {
        return sqlSessionFactory;
    }

    public void withSession(Consumer<SqlSession> taskToDo) {
        try(SqlSession session = sqlSessionFactory.openSession(true)) {
            taskToDo.accept(session);
        }
    }

    public <M> void withMapper(Class<M> mapperClass, Consumer<M> taskToDo) {
        try(SqlSession session = sqlSessionFactory.openSession(true)) {
            taskToDo.accept(session.getMapper(mapperClass));
        }
    }

    public <T> T withSessionGet(Function<SqlSession, T> taskToDo) {
        T result;
        try(SqlSession session = sqlSessionFactory.openSession(true)) {
            result = taskToDo.apply(session);
        }
        return  result;
    }

    public <M, T> T withMapperGet(Class<M> mapperClass, Function<M, T> taskToDo) {
        T result;
        try(SqlSession session = sqlSessionFactory.openSession(true)) {
            result = taskToDo.apply(session.getMapper(mapperClass));
        }
        return  result;
    }

    @Override
    public synchronized void close() {
        if (!hikariDataSource.isClosed()) {
            System.out.println("Closing database");
            hikariDataSource.close();
        }
    }

}