package com.example.io;

import com.example.domain.RobotState;

public class RobotStateFormatter {

    public String format(RobotState state) {
        String text = state.position().x() + " " + state.position().y() + " " + state.orientation();
        return state.lost() ? text + " LOST" : text;
    }
}
