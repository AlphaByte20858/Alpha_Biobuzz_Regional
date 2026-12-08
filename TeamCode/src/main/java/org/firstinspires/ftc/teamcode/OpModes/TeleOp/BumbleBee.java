package org.firstinspires.ftc.teamcode.OpModes.TeleOp;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.hardware.robot.Subsytems.ServosSubsystem;
import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterConfig;
import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterSubsystem;

/**
 * gamepad1: drive (stick esquerdo = translação, direito = giro, right_bumper = modo lento)
 * gamepad2:
 *   triggers     -> intake (right = -0.5, left = +0.5)
 *   bumpers      -> transmi (right = +0.8, left = -0.8)
 *   x            -> liga/desliga o shooter (PIDF custom; o contra-rolete liga/desliga junto)
 *   a (segurar)  -> shooter ao contrário a 50% (desentalar)
 *   y            -> SRV BLOCK abre/fecha (segurar)
 *   dpad up      -> FLOWER (LT + RT) abre
 *   dpad down    -> FLOWER (LT + RT) fecha
 * O RPM alvo agora só é alterado pelo Panels (ShooterConfig.TARGET_RPM).
 */

@TeleOp(name = "BumbleBee", group = "TeleOp")
public class BumbleBee extends LinearOpMode {

    private DcMotorEx mtIntake, mtTransmi;
    private DcMotor MEF, MDF, MET, MDT;
    private Teste_ShooterSubsystem shooter;
    private ServosSubsystem servos;
    private TelemetryManager telemetryM;

    private boolean shooterOn = false;
    private boolean lastX = false, lastY = false, lastUp = false, lastDown = false;
    private boolean blockOpened = false;

    @Override
    public void runOpMode() {

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();

        MEF = hardwareMap.get(DcMotor.class, "MEF");
        MDF = hardwareMap.get(DcMotor.class, "MDF");
        MET = hardwareMap.get(DcMotor.class, "MET");
        MDT = hardwareMap.get(DcMotor.class, "MDT");

        mtIntake = hardwareMap.get(DcMotorEx.class, "mtIntake");
        mtTransmi = hardwareMap.get(DcMotorEx.class, "mtTransmi");

        mtIntake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        mtTransmi.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        mtIntake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        mtIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        //mtTransmi.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        //mtTransmi.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        MEF.setDirection(DcMotorSimple.Direction.REVERSE);
        MET.setDirection(DcMotorSimple.Direction.REVERSE);
        MDF.setDirection(DcMotorSimple.Direction.FORWARD);
        MDT.setDirection(DcMotorSimple.Direction.FORWARD);

        shooter = new Teste_ShooterSubsystem(hardwareMap, "mtShooter", "mtRolete");

        // Só configura a direção dos servos; nenhuma posição é comandada aqui
        servos = new ServosSubsystem(hardwareMap);



        waitForStart();

        // Se MOVE_TO_CLOSED_ON_START estiver ligado (e os servos calibrados), vão pra "fechado"
        //servos.applyStartPosition();

        while (opModeIsActive()) {

            // -- Drive --
            double axial   = -gamepad1.left_stick_y * 0.9;
            double lateral =  gamepad1.left_stick_x * 0.9;
            double yaw     =  gamepad1.right_stick_x * 0.9;

            double pMEF = axial + lateral + yaw;
            double pMDF = axial - lateral - yaw;
            double pMET = axial - lateral + yaw;
            double pMDT = axial + lateral - yaw;

            double max = Math.max(Math.abs(pMEF), Math.abs(pMDF));
            max = Math.max(max, Math.abs(pMET));
            max = Math.max(max, Math.abs(pMDT));

            if (max > 1.0) {
                pMEF /= max;
                pMDF /= max;
                pMET /= max;
                pMDT /= max;
            }

            double multiplicador = gamepad1.right_bumper ? 0.4 : 1.0;
            MotorsPower(pMEF * multiplicador, pMDF * multiplicador,
                    pMET * multiplicador, pMDT * multiplicador);


            shooter();
            blockAuto();
            intake();
            transmi();
            servos();

            shooter.sendTelemetry(telemetry);
            servos.sendTelemetry(telemetry);
            telemetryM.debug("RPM atual", shooter.getCurrentRPM());
            telemetryM.debug("RPM alvo", Teste_ShooterConfig.TARGET_RPM);
            telemetryM.debug("Bateria V", shooter.getBatteryVoltage());
            telemetryM.update(telemetry);
        }

        shooter.stop();
    }

    public void MotorsPower(double p1, double p2, double p3, double p4) {
        MEF.setPower(p1);
        MDF.setPower(p2);
        MET.setPower(p3);
        MDT.setPower(p4);
    }

    public void intake() {
        if (gamepad2.right_trigger > 0.2) {
            mtIntake.setPower(-0.2);
        } else if (gamepad2.left_trigger > 0.2) {
            mtIntake.setPower(0.2);
        } else {
            mtIntake.setPower(0);
        }
    }

    public void transmi() {


        if (gamepad2.right_bumper ) {
            mtTransmi.setPower(-0.6);
        } else if (gamepad2.left_bumper) {
            mtTransmi.setPower(0.6);
        } else {
            mtTransmi.setPower(0);
        }
        telemetry.addData("transmi: " , mtTransmi.getPower());
    }

    public void shooter() {

        // x: liga/desliga (toggle)
        if (gamepad2.x && !lastX) {
            shooterOn = !shooterOn;
            shooter.setEnabled(shooterOn);

        }
        lastX = gamepad2.x;

        // a: reverso (desentalar). Sobrepõe o PIDF enquanto segurado.
        if (gamepad2.a) {
            shooterOn = false;
            shooter.runOpenLoop(-0.5);
        } else {
            shooter.update();
        }
    }

    public void servos() {
        // y: SRV BLOCK abre/fecha

        // dpad: FLOWER LT + RT
        if (gamepad2.dpad_up && !lastUp) servos.flowerOpen();
        lastUp = gamepad2.dpad_up;

        if (gamepad2.dpad_down && !lastDown) servos.flowerClose();
        lastDown = gamepad2.dpad_down;

        // aplica as posições de teste (só tem efeito com CALIBRATION_MODE ligado no Panels)
        servos.update();

    }
    ElapsedTime servoBlockerTimer = new ElapsedTime(); //criação do temporizador do servo Blocker
    public void blockAuto(){
        double rpm = shooter.getCurrentRPM();
        double target = Teste_ShooterConfig.TARGET_RPM;
        if (!shooterOn){
            blockOpened = false;
            servoBlockerTimer.reset(); // reset do temporizador
        } else if (!blockOpened && rpm >= target - Teste_ShooterConfig.BLOCK_OPEN_MARGIN_RPM) {
            blockOpened = true;
        } else if (blockOpened && rpm < target - Teste_ShooterConfig.BLOCK_CLOSE_DROP_RPM) {
            blockOpened = false;
        }
        if (blockOpened || gamepad2.y)servos.blockOpen();
        else servos.blockClose();
    }
}