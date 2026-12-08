package org.firstinspires.ftc.teamcode.hardware.robot.Subsytems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.hardware.robot.RobotHardware;
import org.firstinspires.ftc.teamcode.hardware.robot.RobotTelemetry;
import org.firstinspires.ftc.teamcode.interfaces.SubsystemBase;

public class IntakeSubsytem implements SubsystemBase {

    private RobotHardware Robot;
    private RobotTelemetry robotTelemetry;

    public IntakeSubsytem(RobotHardware Robot){
        this.Robot = Robot;
    }

    public void init(){
        Robot.mtIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    @Override
    public void periodic() {
    }

    public void manualControl(boolean intakeButton,boolean outtakeButton){

        if (intakeButton){
            Robot.mtIntake.setPower(0.3);
        } else if (outtakeButton) {
            Robot.mtIntake.setPower(-0.3);
        }else {
            Robot.mtIntake.setPower(0);
        }

    }

}
