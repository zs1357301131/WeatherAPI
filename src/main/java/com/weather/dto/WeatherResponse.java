package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherResponse {

    private double latitude;

    private double longitude;

    private String address;

    private String timezone;

    private int tzoffset;

    private List<Day> days;

    private CurDay currentConditions;

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public int getTzoffset() {
        return tzoffset;
    }

    public void setTzoffset(int tzoffset) {
        this.tzoffset = tzoffset;
    }

    public List<Day> getDays() {
        return days;
    }

    public void setDays(List<Day> days) {
        this.days = days;
    }

    public CurDay getCurrentConditions() {
        return currentConditions;
    }

    public void setCurrentConditions(CurDay currentConditions) {
        this.currentConditions = currentConditions;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Day{
        LocalDate datetime;
        double temp;
        double precipprob;
        String conditions;
        String icon;
        String[] stations;
        List<Hour> hours;

        public LocalDate getDatetime() {
            return datetime;
        }

        public void setDatetime(LocalDate datetime) {
            this.datetime = datetime;
        }

        public double getTemp() {
            return temp;
        }

        public void setTemp(double temp) {
            this.temp = temp;
        }

        public double getPrecipprob() {
            return precipprob;
        }

        public void setPrecipprob(double precipprob) {
            this.precipprob = precipprob;
        }

        public String getConditions() {
            return conditions;
        }

        public void setConditions(String conditions) {
            this.conditions = conditions;
        }

        public String getIcon() {
            return icon;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }

        public String[] getStations() {
            return stations;
        }

        public void setStations(String[] stations) {
            this.stations = stations;
        }

        public List<Hour> getHours() {
            return hours;
        }

        public void setHours(List<Hour> hours) {
            this.hours = hours;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        static class Hour{
            LocalTime datetime;
            double temp;
            String conditions;

            public LocalTime getDatetime() {
                return datetime;
            }

            public void setDatetime(LocalTime datetime) {
                this.datetime = datetime;
            }

            public double getTemp() {
                return temp;
            }

            public void setTemp(double temp) {
                this.temp = temp;
            }

            public String getConditions() {
                return conditions;
            }

            public void setConditions(String conditions) {
                this.conditions = conditions;
            }
        }
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class CurDay{
        LocalTime datetime;
        double temp;
        String conditions;
        LocalTime sunrise;
        LocalTime sunset;

        public LocalTime getDatetime() {
            return datetime;
        }

        public void setDatetime(LocalTime datetime) {
            this.datetime = datetime;
        }

        public double getTemp() {
            return temp;
        }

        public void setTemp(double temp) {
            this.temp = temp;
        }

        public String getConditions() {
            return conditions;
        }

        public void setConditions(String conditions) {
            this.conditions = conditions;
        }

        public LocalTime getSunrise() {
            return sunrise;
        }

        public void setSunrise(LocalTime sunrise) {
            this.sunrise = sunrise;
        }

        public LocalTime getSunset() {
            return sunset;
        }

        public void setSunset(LocalTime sunset) {
            this.sunset = sunset;
        }
    }
}
