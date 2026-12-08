package org.firstinspires.ftc.teamcode.Testes.Intake;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "itake")
public class IntakeTeste extends OpMode{

    DcMotorEx mtIntakeTeste;

    public void init(){
        mtIntakeTeste = hardwareMap.get(DcMotorEx.class, "mtIntake");
        mtIntakeTeste.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void loop(){

        if(gamepad1.right_trigger >0.5){
            mtIntakeTeste.setPower(0.5);


        } else if (gamepad1.left_trigger >0.5){
            mtIntakeTeste.setPower(-0.5);

        } else{mtIntakeTeste.setPower(0);}


}}