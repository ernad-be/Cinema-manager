package org.ppis.models;

public class ScreeningCBoxItem {
    private Screening screening;
    private String name;

    public ScreeningCBoxItem(Screening s, String name) { this.screening = s; this.name = name; }

    public Screening getScreening() { return screening; }

    @Override
    public String toString() {
        return name;
    }

}
