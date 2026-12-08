package org.firstinspires.ftc.teamcode.Testes.Shooter;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "shooterATIRALOGO")
public class OneShooter extends OpMode {

    DcMotorEx shooter;

    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class,"shooter");
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void loop() {
        if (gamepad1.right_trigger > 0.1){
            shooter.setPower(0.8);
        } else if (gamepad1.left_trigger > 0.1) {
            shooter.setPower(-0.8);
        }else {
            shooter.setPower(0);
        }
    }
}
