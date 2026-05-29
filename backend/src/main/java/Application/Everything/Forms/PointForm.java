package Application.Everything.Forms;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public class PointForm {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @JsonProperty("xValue")
    @DecimalMin("-5.0")
    @DecimalMax("5.0")
    private double xValue;

    @JsonProperty("yValue")
    @DecimalMin("-3.0")
    @DecimalMax("5.0")
    private double yValue;

    @JsonProperty("rValue")
    @DecimalMin("-5.0")
    @DecimalMax("5.0")
    private double rValue;

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public double getXValue() {
        return xValue;
    }

    public double getYValue() {
        return yValue;
    }

    public double getRValue() {
        return rValue;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setXValue(double xValue) {
        this.xValue = xValue;
    }

    public void setYValue(double yValue) {
        this.yValue = yValue;
    }

    public void setRValue(double rValue) {
        this.rValue = rValue;
    }
}
