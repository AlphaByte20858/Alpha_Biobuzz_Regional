package org.firstinspires.ftc.teamcode.Testes.Servo;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TesteServo")
public class ServoTeste extends OpMode{

    private Servo SRV_BLOCK,FLOWER_RT,FLOWER_LT;

    @Override
    public void init(){
        SRV_BLOCK = hardwareMap.get(Servo.class,"SRV BLOCK");
        FLOWER_RT= hardwareMap.get(Servo.class,"FLOWER RT");
        FLOWER_LT = hardwareMap.get(Servo.class,"FLOWER LT");
        FLOWER_LT.setDirection(Servo.Direction.REVERSE);


    }

    private void setFlower(double valor){

    }

    public void loop(){
        if (gamepad2.a){
            SRV_BLOCK.setPosition(0.8);

        } else if (gamepad2.x) {
            SRV_BLOCK.setPosition(0.3);

        } else if (gamepad2.y) {
            FLOWER_LT.setPosition(0.8);
            FLOWER_RT.setPosition(0.8);
        } else if (gamepad2.b) {
            FLOWER_LT.setPosition(0);
            FLOWER_RT.setPosition(0);
        }
    }



        }




