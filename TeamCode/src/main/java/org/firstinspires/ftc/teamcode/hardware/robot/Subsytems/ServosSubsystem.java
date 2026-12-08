package org.firstinspires.ftc.teamcode.hardware.robot.Subsytems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class ServosSubsystem {

    private static final String BLOCK_NAME = "SRV BLOCK";
    private static final String FLOWER_LT_NAME = "FLOWER LT";
    private static final String FLOWER_RT_NAME = "FLOWER RT";

    private final Servo block, flowerLt, flowerRt;

    private double blockCmd = Double.NaN, ltCmd = Double.NaN, rtCmd = Double.NaN;
    private boolean blockIsOpen = false;

    public ServosSubsystem(HardwareMap hw) {
        block = hw.get(Servo.class, BLOCK_NAME);
        flowerLt = hw.get(Servo.class, FLOWER_LT_NAME);
        flowerRt = hw.get(Servo.class, FLOWER_RT_NAME);

       // block.setDirection(ServoConfig.BLOCK_REVERSED ? Servo.Direction.REVERSE : Servo.Direction.FORWARD);
        flowerLt.setDirection(ServoConfig.FLOWER_LT_REVERSED ? Servo.Direction.REVERSE : Servo.Direction.FORWARD);
       // flowerRt.setDirection(ServoConfig.FLOWER_RT_REVERSED ? Servo.Direction.REVERSE : Servo.Direction.FORWARD);
    }


    public void blockOpen() {
        if (ServoConfig.CALIBRATION_MODE) return;
        if (setBlock(ServoConfig.BLOCK_OPEN)) blockIsOpen = true;
    }

    public void blockClose() {
        if (ServoConfig.CALIBRATION_MODE) return;
        if (setBlock(ServoConfig.BLOCK_CLOSED)) blockIsOpen = false;
    }

    public void blockToggle() {
        if (blockIsOpen) blockClose(); else blockOpen();
    }


    public void flowerOpen() {
        if (ServoConfig.CALIBRATION_MODE) return;
        setLt(ServoConfig.FLOWER_LT_OPEN);
        setRt(ServoConfig.FLOWER_RT_OPEN);
    }

    public void flowerClose() {
        if (ServoConfig.CALIBRATION_MODE) return;
        setLt(ServoConfig.FLOWER_LT_CLOSED);
        setRt(ServoConfig.FLOWER_RT_CLOSED);
    }


    public void applyStartPosition() {
        if (!ServoConfig.MOVE_TO_CLOSED_ON_START) return;
        blockClose();
        flowerClose();
    }


    public void update() {
        if (!ServoConfig.CALIBRATION_MODE) return;
        setBlock(ServoConfig.BLOCK_TEST);
        setLt(ServoConfig.FLOWER_LT_TEST);
        setRt(ServoConfig.FLOWER_RT_TEST);
    }


    private static boolean valid(double p) { return p >= 0.0 && p <= 1.0; } // NaN também dá false

    private boolean setBlock(double p) {
        if (!valid(p)) return false;
        if (p != blockCmd) { block.setPosition(p); blockCmd = p; }
        return true;
    }

    private boolean setLt(double p) {
        if (!valid(p)) return false;
        if (p != ltCmd) { flowerLt.setPosition(p); ltCmd = p; }
        return true;
    }

    private boolean setRt(double p) {
        if (!valid(p)) return false;
        if (p != rtCmd) { flowerRt.setPosition(p); rtCmd = p; }
        return true;
    }

    private static String fmt(double v) { return Double.isNaN(v) ? "-" : String.format("%.3f", v); }

    public void sendTelemetry(Telemetry telemetry) {
        boolean calibrated = valid(ServoConfig.BLOCK_OPEN) && valid(ServoConfig.BLOCK_CLOSED)
                && valid(ServoConfig.FLOWER_LT_OPEN) && valid(ServoConfig.FLOWER_LT_CLOSED)
                && valid(ServoConfig.FLOWER_RT_OPEN) && valid(ServoConfig.FLOWER_RT_CLOSED);
        telemetry.addData("Servos calibrados", calibrated);
        if (ServoConfig.CALIBRATION_MODE) telemetry.addLine("MODO CALIBRACAO ligado (botoes dos servos desativados)");
        telemetry.addData("Block / LT / RT (comandado)", "%s / %s / %s", fmt(blockCmd), fmt(ltCmd), fmt(rtCmd));
    }
}