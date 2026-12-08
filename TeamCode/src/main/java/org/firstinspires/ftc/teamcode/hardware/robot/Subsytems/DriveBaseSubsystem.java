package org.firstinspires.ftc.teamcode.hardware.robot.Subsytems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.hardware.robot.RobotHardware;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;

public class DriveBaseSubsystem implements SubsystemBase {

    private RobotHardware Robot;

    public DriveBaseSubsystem(RobotHardware robot){

        this.Robot = Robot;
    }

    public void init(){

    }

    @Override
    public void periodic() {

    }

    public void driveControl(double leftStickY,double leftStickX, double rightStickX,boolean slowMode){

        double axial = -leftStickY * 0.9;
        double lateral = leftStickX * 0.9;
        double yaw = rightStickX * 0.7;

        double pMEF = axial + lateral + yaw;
        double pMDF = axial - lateral - yaw;
        double pMET = axial - lateral + yaw;
        double pMDT = axial + lateral - yaw;

        double max = Math.max(Math.abs(pMEF),Math.abs(pMDF));
        max = Math.max(max,Math.abs(pMET));
        max = Math.max(max,Math.abs(pMDT));

        if (max > 1.0){
            pMEF /= max;
            pMDF /= max;
            pMET /= max;
            pMDT /= max;
        }

        double multiplicador = slowMode ? 0.4 : 1.0;

        motorsPower(pMEF * multiplicador,pMDF * multiplicador,pMET * multiplicador,pMDT * multiplicador);
    }

    public void motorsPower(double pMEF,double pMDF,double pMET,double pMDT){
        Robot.MEF.setPower(pMEF);
        Robot.MDF.setPower(pMDF);
        Robot.MET.setPower(pMET);
        Robot.MDT.setPower(pMDT);
    }

}
