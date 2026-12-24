package external.injection.config.foavin.examples.webserver.mb.model;


import javax.annotation.processing.Generated;

/* Generated once */
public class Xkeyvalues {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.625555227+01:00", comments="Source field: PUBLIC.XKEYVALUES.XKEYS")
    private String xkeys;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.629491469+01:00", comments="Source field: PUBLIC.XKEYVALUES.XVALUES")
    private String xvalues;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.628576196+01:00", comments="Source field: PUBLIC.XKEYVALUES.XKEYS")
    public String getXkeys() {
        return xkeys;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.629390145+01:00", comments="Source field: PUBLIC.XKEYVALUES.XKEYS")
    public void setXkeys(String xkeys) {
        this.xkeys = xkeys;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.629569482+01:00", comments="Source field: PUBLIC.XKEYVALUES.XVALUES")
    public String getXvalues() {
        return xvalues;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.62964781+01:00", comments="Source field: PUBLIC.XKEYVALUES.XVALUES")
    public void setXvalues(String xvalues) {
        this.xvalues = xvalues;
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.630019554+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        Xkeyvalues other = (Xkeyvalues) that;
        return (this.getXkeys() == null ? other.getXkeys() == null : this.getXkeys().equals(other.getXkeys()))
            && (this.getXvalues() == null ? other.getXvalues() == null : this.getXvalues().equals(other.getXvalues()));
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.630572842+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getXkeys() == null) ? 0 : getXkeys().hashCode());
        result = prime * result + ((getXvalues() == null) ? 0 : getXvalues().hashCode());
        return result;
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-20T21:22:56.630706538+01:00", comments="Source Table: PUBLIC.XKEYVALUES")
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", xkeys=").append(xkeys);
        sb.append(", xvalues=").append(xvalues);
        sb.append("]");
        return sb.toString();
    }
}