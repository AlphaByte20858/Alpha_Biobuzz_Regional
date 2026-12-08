package org.firstinspires.ftc.teamcode.Testes.Exercícios;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

public class MotorTest extends OpMode {

    DcMotorEx motor;
    ElapsedTime timer;

    public void init(){
        motor = hardwareMap.get(DcMotorEx.class,"motor");
        timer = new ElapsedTime();
    }

    public void start(){
        timer.reset();
    }

    public void loop(){

        if (timer.seconds() < 11){
            motor.setPower(-0.6);
        }else {
            motor.setPower(0);
        }

        telemetry.addData("Tempo ", timer.seconds());
    }
}
