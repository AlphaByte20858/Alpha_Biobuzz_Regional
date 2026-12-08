package org.firstinspires.ftc.teamcode.Testes.Intake;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Disabled
public class Intake {

    DcMotorEx mtIntake;

    public Intake(HardwareMap hardwareMap){
        mtIntake = hardwareMap.get(DcMotorEx.class,"mtIntake");
        mtIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

    }

    public void get(double power){
        mtIntake.setPower(power);
    }

    public void stop(){
        mtIntake.setPower(0);
    }
}
