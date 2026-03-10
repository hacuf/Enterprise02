package com.example.enterprise02;

public class BudgetCategory {
    private final String name;
    private final double spent;
    private final double percent;

    public BudgetCategory(String name, double spent, double percent) {
        this.name = name;
        this.spent = spent;
        this.percent = percent;
    }

    // Геттеры
    public String getName() { return name; }
    public double getSpent() { return spent; }
    public double getPercent() { return percent; }
}