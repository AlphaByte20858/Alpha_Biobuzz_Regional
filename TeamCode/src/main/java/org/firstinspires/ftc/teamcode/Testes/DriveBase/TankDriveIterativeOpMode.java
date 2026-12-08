package org.firstinspires.ftc.teamcode.Testes.DriveBase;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "TankDrive")
public class TankDriveIterativeOpMode extends OpMode {

    private DcMotor motorEsquerdo;
    private DcMotor motorDireito;
    private DcMotor intake;
    private DcMotor shooter;
    private CRServo servo;
    private final double limitador_velocidade = 0.4;
   // private CRServo servoBraco;

    @Override
    public void init() {
        motorEsquerdo = hardwareMap.get(DcMotor.class, "motorEsquerdo");
        motorDireito  = hardwareMap.get(DcMotor.class, "motorDireito");
        intake  = hardwareMap.get(DcMotor.class, "intake");
        shooter =  hardwareMap.get(DcMotorEx.class,"shooter");
        servo = hardwareMap.get(CRServo.class,"servo");
     //   servoBraco = hardwareMap.get(CRServo.class, "servoBraco");

        motorEsquerdo.setDirection(DcMotor.Direction.REVERSE);
        motorDireito.setDirection(DcMotor.Direction.FORWARD);

        motorEsquerdo.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorDireito.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Inicializado");
        telemetry.update();
    }


    @Override
    public void loop() {
        double avanco = gamepad1.left_stick_y;
        double giro   =  gamepad1.right_stick_x;


        double potenciaEsquerda = avanco + giro;
        double potenciaDireita  = avanco - giro;


        double maior = Math.max(Math.abs(potenciaEsquerda), Math.abs(potenciaDireita));
        if (maior > 1.0) {
            potenciaEsquerda /= maior;
            potenciaDireita  /= maior;
        }

        motorEsquerdo.setPower(potenciaEsquerda * limitador_velocidade);
        motorDireito.setPower(potenciaDireita * limitador_velocidade);

        if (gamepad1.right_bumper){
            intake.setPower(-0.9);
        } else if (gamepad1.left_bumper) {
            intake.setPower(0.9);
        }else{
            intake.setPower(0);
        }

        if (gamepad1.right_trigger > 0.1){
            shooter.setPower(0.7);
        } else if (gamepad1.left_trigger >0.1 ) {
            shooter.setPower(-0.7);
        }else {
            shooter.setPower(0);
        }

        if (gamepad1.dpad_right){
            servo.setPower(0.9);
        } else if (gamepad1.dpad_left) {
            servo.setPower(-0.9);
        }else{
            servo.setPower(0);
        }




        telemetry.addData("Avanço", avanco);
        telemetry.addData("Giro", giro);
        telemetry.addData("Pot. Esquerda", potenciaEsquerda);
        telemetry.addData("Pot. Direita", potenciaDireita);
       // telemetry.addData("Garra:", servoBraco.getPower());
        telemetry.addData("Transmissão: ", servo.getPower());
        telemetry.update();
    }

    @Override
    public void stop() {
        motorEsquerdo.setPower(0);
        motorDireito.setPower(0);
    }
}