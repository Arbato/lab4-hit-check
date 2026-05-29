package Application.Everything.Forms;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PointForm {

    private String username;

    private String password;

    @JsonProperty("xValue")
    private double xValue;

    @JsonProperty("yValue")
    private double yValue;

    @JsonProperty("rValue")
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
