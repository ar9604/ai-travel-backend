package com.example.traveljava.vo;

import lombok.Data;

import java.util.List;

@Data
public class TravelRecommendVO {

    private Boolean success;
    private String city;
    private Integer days;
    private Double totalBudget;
    private List<DailyItinerary> dailyItinerary;
    private BudgetBreakdown budgetBreakdown;
    private List<String> tips;
    private List<String> warnings;
    private String error;
    private String errorMessage;

    @Data
    public static class DailyItinerary {
        private Integer day;
        private String date;
        private Timespot morning;
        private Timespot afternoon;
        private Timespot evening;
    }
    @Data
    public static class Timespot {
        private String spot;
        private String duration;
        private String ticket;
        private String transportation;
        private String description;
    }

    @Data
    public static class BudgetBreakdown {
        private Double accommodation;
        private Double food;
        private Double transportation;
        private Double tickets;
        private Double other;
    }


}