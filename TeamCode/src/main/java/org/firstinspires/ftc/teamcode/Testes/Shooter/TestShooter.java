package org.firstinspires.ftc.teamcode.Testes.Shooter;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "testeShooter")
public class TestShooter extends OpMode {

    DcMotorEx motor,motor2;

    @Override
    public void init() {

        motor = hardwareMap.get(DcMotorEx.class,"mtShooter");
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor2 = hardwareMap.get(DcMotorEx.class,"mtShooter2");
        motor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        motor2.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

    }

    @Override
    public void loop() {

        if (gamepad2.x){
            motor.setPower(0.5);
            motor2.setPower(-0.5);
        } else if (gamepad2.a) {
            motor.setPower(-0.1);
            motor2.setPower(0.1);
        }else {
            motor.setPower(0);
            motor2.setPower(0);
        }

    }
}
