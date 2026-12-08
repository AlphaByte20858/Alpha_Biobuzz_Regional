package org.firstinspires.ftc.teamcode.hardware.robot.Subsytems;

import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class ServoConfig {

    //public static boolean BLOCK_REVERSED = true;
    public static boolean FLOWER_LT_REVERSED = true;
    //public static boolean FLOWER_RT_REVERSED = true;

    public static double BLOCK_OPEN = 0.8;
    public static double BLOCK_CLOSED = 0.3;
    public static double FLOWER_LT_OPEN = 0.2;
    public static double FLOWER_LT_CLOSED = 0.68;
    public static double FLOWER_RT_OPEN = 0.2;
    public static double FLOWER_RT_CLOSED = 0.68;

    public static boolean CALIBRATION_MODE = false;
    public static double BLOCK_TEST = -1;
    public static double FLOWER_LT_TEST = -1;
    public static double FLOWER_RT_TEST = -1;

    public static boolean MOVE_TO_CLOSED_ON_START = true;
}