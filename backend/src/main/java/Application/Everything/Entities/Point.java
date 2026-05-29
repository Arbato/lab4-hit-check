package Application.Everything.Entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Time;

@Table("point")
public class Point {
    @Id
    private Long id;

    private Double xValue;
    private Double yValue;
    private Double rValue;

    private boolean hitResult;

    private Time requestTime;

    private Long executionTime;

    @MappedCollection(idColumn = "user_id")
    private Long user_id;

    public Point(){}

    public Long getId() {
        return id;
    }

    public Double getXValue() {
        return xValue;
    }

    public Double getYValue() {
        return yValue;
    }

    public Double getRValue() {
        return rValue;
    }

    public boolean isHitResult() {
        return hitResult;
    }

    public Time getRequestTime() {
        return requestTime;
    }

    public Long getExecutionTime() {
        return executionTime;
    }

    public Long getUser_id() {
        return user_id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setXValue(Double xValue) {
        this.xValue = xValue;
    }

    public void setYValue(Double yValue) {
        this.yValue = yValue;
    }

    public void setRValue(Double rValue) {
        this.rValue = rValue;
    }

    public void setHitResult(boolean hitResult) {
        this.hitResult = hitResult;
    }

    public void setRequestTime(Time requestTime) {
        this.requestTime = requestTime;
    }

    public void setExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
    }

    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }
}
