package com.example;

public class RobotStateFormatter {

    public String format(RobotState state) {
        String text = state.position().x() + " " + state.position().y() + " " + state.orientation();
        return state.lost() ? text + " LOST" : text;
    }
}
