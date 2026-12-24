package external.injection.config.foavin.examples.webserver.mb.mapper;

import external.injection.config.foavin.examples.webserver.mb.model.Xkeyvalues;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.type.JdbcType;

import javax.annotation.processing.Generated;

/* Generated once */
public interface XkeyvaluesMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.633293066+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    @Delete({
        "delete from PUBLIC.XKEYVALUES",
        "where XKEYS = #{xkeys,jdbcType=CHAR}"
    })
    int deleteByPrimaryKey(String xkeys);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.637441286+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    @Insert({
        "insert into PUBLIC.XKEYVALUES (XKEYS, XVALUES)",
        "values (#{xkeys,jdbcType=CHAR}, #{xvalues,jdbcType=CHAR})"
    })
    int insert(Xkeyvalues row);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.639943049+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    @Select({
        "select",
        "XKEYS, XVALUES",
        "from PUBLIC.XKEYVALUES",
        "where XKEYS = #{xkeys,jdbcType=CHAR}"
    })
    @Results({
        @Result(column="XKEYS", property="xkeys", jdbcType=JdbcType.CHAR, id=true),
        @Result(column="XVALUES", property="xvalues", jdbcType=JdbcType.CHAR)
    })
    Xkeyvalues selectByPrimaryKey(String xkeys);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.645512788+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    @Select({
        "select",
        "XKEYS, XVALUES",
        "from PUBLIC.XKEYVALUES"
    })
    @Results({
        @Result(column="XKEYS", property="xkeys", jdbcType=JdbcType.CHAR, id=true),
        @Result(column="XVALUES", property="xvalues", jdbcType=JdbcType.CHAR)
    })
    List<Xkeyvalues> selectAll();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.646785554+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    @Update({
        "update PUBLIC.XKEYVALUES",
        "set XVALUES = #{xvalues,jdbcType=CHAR}",
        "where XKEYS = #{xkeys,jdbcType=CHAR}"
    })
    int updateByPrimaryKey(Xkeyvalues row);
}